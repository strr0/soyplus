package com.soy.common.push.resource

import cn.dev33.satoken.annotation.SaCheckLogin
import cn.dev33.satoken.annotation.SaIgnore
import cn.dev33.satoken.stp.StpUtil
import com.soy.common.core.domain.R
import com.soy.common.push.config.MessageProperties
import com.soy.common.push.constant.MessageConstants
import com.soy.common.push.core.PushDispatcher
import com.soy.common.push.core.SseSessionManager
import com.soy.common.push.enums.MessageTransportEnum
import com.soy.common.satoken.context.SaResponseForQuarkus
import com.soy.common.satoken.utils.LoginHelper
import io.smallrye.mutiny.Multi
import jakarta.ws.rs.GET
import jakarta.ws.rs.NotFoundException
import jakarta.ws.rs.NotAuthorizedException
import jakarta.ws.rs.Path
import jakarta.ws.rs.Produces
import jakarta.ws.rs.core.Context
import jakarta.ws.rs.core.MediaType
import jakarta.ws.rs.core.Response
import jakarta.ws.rs.sse.OutboundSseEvent
import jakarta.ws.rs.sse.Sse

/**
 * SSE 消息连接
 */
@Path(MessageConstants.MESSAGE_PATH)
@Produces(MediaType.SERVER_SENT_EVENTS)
class MessageSseResource(
    private val properties: MessageProperties,
    private val dispatcher: PushDispatcher,
) {

    @GET
    @Produces(MediaType.SERVER_SENT_EVENTS)
    @SaCheckLogin
    fun connect(
        @Context sse: Sse,
    ): Multi<OutboundSseEvent> {
        val response = SaResponseForQuarkus()
        response.setHeader("Content-Type", "${MediaType.SERVER_SENT_EVENTS};charset=UTF-8")
        response.setHeader("Cache-Control", "no-cache")
        response.setHeader("X-Accel-Buffering", "no")
        val userId = LoginHelper.getUserId() ?: throw NotAuthorizedException(Response.status(Response.Status.UNAUTHORIZED).build())
        val token = StpUtil.getTokenValue()
        return sseManager().connect(userId, token, sse)
    }

    @GET
    @Path("/close")
    @SaIgnore
    @Produces(MediaType.APPLICATION_JSON)
    fun close(): R<Void> {
        if (properties.enabled && properties.transportEnum == MessageTransportEnum.SSE) {
            val userId = LoginHelper.getUserId()
            val token = runCatching { StpUtil.getTokenValue() }.getOrNull()
            if (userId != null && token != null) {
                sseManager().disconnect(userId, token)
            }
        }
        return R.ok()
    }

    private fun sseManager(): SseSessionManager {
        if (!properties.enabled || properties.transportEnum != MessageTransportEnum.SSE) {
            throw NotFoundException()
        }
        return dispatcher.sseSessionManager() ?: throw NotFoundException()
    }
}
