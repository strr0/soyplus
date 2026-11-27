package com.soy.common.push.core

import com.fasterxml.jackson.databind.ObjectMapper
import com.soy.common.push.config.MessageProperties
import com.soy.common.push.constant.MessageConstants
import com.soy.common.push.dto.PushDTO
import com.soy.system.api.domain.PushPayloadDTO
import jakarta.annotation.PreDestroy
import jakarta.websocket.CloseReason
import jakarta.websocket.Session
import java.io.Closeable
import java.io.IOException
import java.util.concurrent.Executors
import java.util.concurrent.TimeUnit

/**
 * WebSocket 会话管理器
 */
class WebSocketSessionManager(
    private val properties: MessageProperties,
    private val objectMapper: ObjectMapper,
) : PushSessionManager, Closeable {

    private val registry = PushConnectionRegistry<WebSocketConnection>()
    private val scheduler = Executors.newSingleThreadScheduledExecutor { runnable ->
        Thread(runnable, "soy-message-websocket").apply { isDaemon = true }
    }
    private var monitorStarted = false

    @Synchronized
    private fun startMonitor() {
        if (monitorStarted) {
            return
        }
        scheduler.scheduleWithFixedDelay(
            { monitor() },
            properties.heartbeatInterval.coerceAtLeast(1),
            properties.heartbeatInterval.coerceAtLeast(1),
            TimeUnit.SECONDS,
        )
        monitorStarted = true
    }

    fun connect(userId: Long, token: String, session: Session) {
        startMonitor()
        session.asyncRemote.sendTimeout = properties.webSocketSendTimeLimit
        session.maxTextMessageBufferSize = properties.webSocketBufferSizeLimit
        session.maxBinaryMessageBufferSize = properties.webSocketBufferSizeLimit
        val connection = WebSocketConnection(session, properties.webSocketSendTimeLimit)
        val previous = registry.replace(userId, token, connection)
        previous?.let {
            it.send(MessageConstants.KICKED)
            it.close(CloseReason.CloseCodes.NORMAL_CLOSURE, "replaced")
        }
    }

    fun disconnect(userId: Long, token: String) {
        val connection = registry.remove(userId, token) ?: return
        connection.close(CloseReason.CloseCodes.NORMAL_CLOSURE, "disconnected")
    }

    fun onClose(userId: Long, token: String, session: Session) {
        registry.remove(userId, token, WebSocketConnection(session, properties.webSocketSendTimeLimit))
    }

    override fun sendMessage(userId: Long, payload: PushPayloadDTO) {
        val json = objectMapper.writeValueAsString(payload)
        registry.entries().filter { it.userId == userId }.forEach { entry ->
            if (!entry.connection.send(json)) {
                removeAndClose(entry)
            }
        }
    }

    override fun sendMessage(payload: PushPayloadDTO) {
        val json = objectMapper.writeValueAsString(payload)
        registry.entries().forEach { entry ->
            if (!entry.connection.send(json)) {
                removeAndClose(entry)
            }
        }
    }

    fun sendText(session: Session, text: String): Boolean =
        WebSocketConnection(session, properties.webSocketSendTimeLimit).send(text)

    override fun publishMessage(pushDTO: PushDTO) = publishPush(pushDTO)

    override fun publishAll(payload: PushPayloadDTO) = publishMessage(PushDTO.broadcast(payload))

    private fun monitor() {
        registry.entries().forEach { entry ->
            if (!entry.connection.session.isOpen) {
                removeAndClose(entry)
            }
        }
    }

    private fun removeAndClose(entry: PushConnectionEntry<WebSocketConnection>) {
        registry.remove(entry.userId, entry.token, entry.connection)
        entry.connection.close(CloseReason.CloseCodes.NORMAL_CLOSURE, "closed")
    }

    @PreDestroy
    override fun close() {
        scheduler.shutdownNow()
        registry.clear().forEach { it.close(CloseReason.CloseCodes.NORMAL_CLOSURE, "shutdown") }
    }

    private class WebSocketConnection(
        val session: Session,
        private val sendTimeoutMillis: Long,
    ) {
        override fun equals(other: Any?): Boolean = other is WebSocketConnection && other.session === session

        override fun hashCode(): Int = System.identityHashCode(session)

        @Synchronized
        fun send(text: String?): Boolean {
            if (!session.isOpen) {
                return false
            }
            return try {
                session.asyncRemote.sendText(text).get(sendTimeoutMillis, TimeUnit.MILLISECONDS)
                true
            } catch (_: Exception) {
                false
            }
        }

        @Synchronized
        fun close(code: CloseReason.CloseCode, reason: String) {
            if (session.isOpen) {
                try {
                    session.close(CloseReason(code, reason))
                } catch (_: IOException) {
                } catch (_: IllegalStateException) {
                }
            }
        }
    }
}
