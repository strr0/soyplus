package com.soy.common.push.websocket

import cn.dev33.satoken.SaManager
import cn.dev33.satoken.stp.StpUtil
import com.soy.common.core.enums.PushSourceEnum
import com.soy.common.core.enums.PushTypeEnum
import com.soy.common.push.config.MessageProperties
import com.soy.common.push.constant.MessageConstants
import com.soy.common.push.core.PushDispatcher
import com.soy.common.push.dto.PushDTO
import com.soy.common.push.enums.MessageTransportEnum
import com.soy.common.satoken.utils.LoginHelper
import com.soy.system.api.model.LoginUser
import com.soy.system.api.domain.PushPayloadDTO
import jakarta.enterprise.context.ApplicationScoped
import jakarta.websocket.CloseReason
import jakarta.websocket.OnClose
import jakarta.websocket.OnError
import jakarta.websocket.OnMessage
import jakarta.websocket.OnOpen
import jakarta.websocket.Session
import jakarta.websocket.server.ServerEndpoint

/**
 * WebSocket 消息连接
 */
@ApplicationScoped
@ServerEndpoint(value = MessageConstants.MESSAGE_PATH, configurator = MessageWebSocketConfigurator::class)
open class MessageWebSocketEndpoint(
    private val properties: MessageProperties,
    private val dispatcher: PushDispatcher,
) {

    @OnOpen
    fun onOpen(session: Session) {
        if (!properties.enabled || properties.transportEnum != MessageTransportEnum.WEBSOCKET) {
            close(session, CloseReason.CloseCodes.NORMAL_CLOSURE, "disabled")
            return
        }
        val token = extractToken(session) ?: run {
            close(session, CloseReason.CloseCodes.VIOLATED_POLICY, "missing token")
            return
        }
        val userId = runCatching { LoginHelper.getLoginUser<LoginUser>(token)?.userId }.getOrNull()
        if (userId == null) {
            close(session, CloseReason.CloseCodes.VIOLATED_POLICY, "invalid token")
            return
        }
        session.userProperties[MessageConstants.LOGIN_USER_KEY] = userId
        session.userProperties[MessageConstants.LOGIN_TOKEN_KEY] = token
        dispatcher.webSocketSessionManager()?.connect(userId, token, session)
    }

    @OnMessage
    fun onMessage(session: Session, message: String) {
        val userId = session.userProperties[MessageConstants.LOGIN_USER_KEY] as? Long ?: return
        val manager = dispatcher.webSocketSessionManager() ?: return
        if (message.equals(MessageConstants.PING, ignoreCase = true)) {
            manager.sendText(session, MessageConstants.PONG)
            return
        }
        val payload = PushPayloadDTO.of(PushTypeEnum.CUSTOM, PushSourceEnum.CLIENT, message, null)
        dispatcher.publishMessage(PushDTO.of(listOf(userId), payload))
    }

    @OnClose
    fun onClose(session: Session) {
        val userId = session.userProperties[MessageConstants.LOGIN_USER_KEY] as? Long ?: return
        val token = session.userProperties[MessageConstants.LOGIN_TOKEN_KEY] as? String ?: return
        dispatcher.webSocketSessionManager()?.onClose(userId, token, session)
    }

    @OnError
    fun onError(session: Session, error: Throwable) {
        onClose(session)
        close(session, CloseReason.CloseCodes.UNEXPECTED_CONDITION, "error")
    }

    private fun extractToken(session: Session): String? {
        val raw = listOf("token", StpUtil.getTokenName())
            .firstNotNullOfOrNull { session.requestParameterMap[it]?.firstOrNull() }
            ?: return null
        val prefix = SaManager.getConfig().tokenPrefix
        val value = raw.trim()
        return if (!prefix.isNullOrBlank() && value.startsWith(prefix, ignoreCase = true)) {
            value.substring(prefix.length).trim().takeIf { it.isNotEmpty() }
        } else {
            value.takeIf { it.isNotEmpty() }
        }
    }

    private fun close(session: Session, code: CloseReason.CloseCode, reason: String) {
        if (session.isOpen) {
            runCatching { session.close(CloseReason(code, reason)) }
        }
    }
}
