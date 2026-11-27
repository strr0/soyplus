package com.soy.common.push.core

import com.fasterxml.jackson.databind.ObjectMapper
import com.soy.common.push.config.MessageProperties
import com.soy.common.push.dto.PushDTO
import com.soy.common.push.enums.MessageTransportEnum
import com.soy.system.api.domain.PushPayloadDTO
import jakarta.annotation.PreDestroy
import jakarta.enterprise.context.ApplicationScoped

/**
 * 统一消息推送分发器
 */
@ApplicationScoped
open class PushDispatcher(
    private val properties: MessageProperties,
    objectMapper: ObjectMapper,
) : PushSessionManager {

    private val sessionManager: PushSessionManager = when (properties.transportEnum) {
        MessageTransportEnum.SSE -> SseSessionManager(properties, objectMapper)
        MessageTransportEnum.WEBSOCKET -> WebSocketSessionManager(properties, objectMapper)
    }

    fun sseSessionManager(): SseSessionManager? = sessionManager as? SseSessionManager

    fun webSocketSessionManager(): WebSocketSessionManager? = sessionManager as? WebSocketSessionManager

    override fun sendMessage(userId: Long, payload: PushPayloadDTO) {
        if (properties.enabled) {
            sessionManager.sendMessage(userId, payload)
        }
    }

    override fun sendMessage(payload: PushPayloadDTO) {
        if (properties.enabled) {
            sessionManager.sendMessage(payload)
        }
    }

    fun deliver(pushDTO: PushDTO) {
        if (!properties.enabled) {
            return
        }
        val payload = pushDTO.payload ?: return
        val userIds = pushDTO.userIds
        if (userIds.isNullOrEmpty()) {
            sessionManager.sendMessage(payload)
        } else {
            userIds.distinct().forEach { sessionManager.sendMessage(it, payload) }
        }
    }

    override fun publishMessage(pushDTO: PushDTO) {
        if (properties.enabled) {
            sessionManager.publishMessage(pushDTO)
        }
    }

    override fun publishAll(payload: PushPayloadDTO) {
        if (properties.enabled) {
            sessionManager.publishAll(payload)
        }
    }

    @PreDestroy
    fun close() {
        (sessionManager as? AutoCloseable)?.close()
    }
}
