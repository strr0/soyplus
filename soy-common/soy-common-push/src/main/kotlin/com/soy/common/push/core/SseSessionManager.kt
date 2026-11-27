package com.soy.common.push.core

import com.fasterxml.jackson.databind.ObjectMapper
import com.soy.common.push.config.MessageProperties
import com.soy.common.push.constant.MessageConstants
import com.soy.common.push.dto.PushDTO
import com.soy.system.api.domain.PushPayloadDTO
import io.smallrye.mutiny.Multi
import io.smallrye.mutiny.subscription.MultiEmitter
import jakarta.annotation.PreDestroy
import jakarta.ws.rs.sse.OutboundSseEvent
import jakarta.ws.rs.sse.Sse
import java.io.Closeable
import java.util.concurrent.Executors
import java.util.concurrent.ScheduledFuture
import java.util.concurrent.TimeUnit
import java.util.concurrent.atomic.AtomicReference

/**
 * SSE 会话管理器
 */
class SseSessionManager(
    private val properties: MessageProperties,
    private val objectMapper: ObjectMapper,
) : PushSessionManager, Closeable {

    private val registry = PushConnectionRegistry<SseConnection>()
    private val scheduler = Executors.newSingleThreadScheduledExecutor { runnable ->
        Thread(runnable, "soy-message-sse").apply { isDaemon = true }
    }
    private var monitorStarted = false

    @Synchronized
    private fun startMonitor() {
        if (monitorStarted) {
            return
        }
        scheduler.scheduleWithFixedDelay(
            { heartbeat() },
            properties.heartbeatInterval.coerceAtLeast(1),
            properties.heartbeatInterval.coerceAtLeast(1),
            TimeUnit.SECONDS,
        )
        monitorStarted = true
    }

    fun connect(userId: Long, token: String, sse: Sse): Multi<OutboundSseEvent> {
        startMonitor()
        val reference = AtomicReference<SseConnection>()
        val stream = Multi.createFrom().emitter<OutboundSseEvent>(
            { emitter ->
                val connection = SseConnection(emitter, sse)
                reference.set(connection)
                val previous = registry.replace(userId, token, connection)
                previous?.let {
                    it.send(messageEvent(it.sse, MessageConstants.KICKED))
                    it.complete()
                }
                connection.send(connection.sse.newEventBuilder().comment("connected").build())
                if (properties.sseTimeout > 0) {
                    connection.timeout = scheduler.schedule(
                        {
                            if (registry.remove(userId, token, connection)) {
                                connection.send(connection.sse.newEventBuilder().comment("disconnected").build())
                                connection.complete()
                            }
                        },
                        properties.sseTimeout,
                        TimeUnit.MILLISECONDS,
                    )
                }
            },
            256,
        )
        return stream.onTermination().invoke {
            reference.get()?.let { connection ->
                connection.timeout?.cancel(false)
                registry.remove(userId, token, connection)
            }
        }
    }

    fun disconnect(userId: Long, token: String) {
        val connection = registry.remove(userId, token) ?: return
        connection.send(connection.sse.newEventBuilder().comment("disconnected").build())
        connection.complete()
    }

    override fun sendMessage(userId: Long, payload: PushPayloadDTO) {
        val json = objectMapper.writeValueAsString(payload)
        registry.entries().filter { it.userId == userId }.forEach { entry ->
            if (!entry.connection.send(messageEvent(entry.connection.sse, json))) {
                registry.remove(entry.userId, entry.token, entry.connection)
                entry.connection.complete()
            }
        }
    }

    override fun sendMessage(payload: PushPayloadDTO) {
        val json = objectMapper.writeValueAsString(payload)
        registry.entries().forEach { entry ->
            if (!entry.connection.send(messageEvent(entry.connection.sse, json))) {
                registry.remove(entry.userId, entry.token, entry.connection)
                entry.connection.complete()
            }
        }
    }

    override fun publishMessage(pushDTO: PushDTO) = publishPush(pushDTO)

    override fun publishAll(payload: PushPayloadDTO) = publishMessage(PushDTO.broadcast(payload))

    private fun heartbeat() {
        registry.entries().forEach { entry ->
            val event = entry.connection.sse.newEventBuilder().comment("heartbeat").build()
            val sent = entry.connection.send(event)
            if (!sent) {
                registry.remove(entry.userId, entry.token, entry.connection)
                entry.connection.complete()
            }
        }
    }

    @PreDestroy
    override fun close() {
        scheduler.shutdownNow()
        registry.clear().forEach { it.complete() }
    }

    private fun messageEvent(sse: Sse, json: String?): OutboundSseEvent =
        sse.newEventBuilder().name("message").data(json).build()

    private class SseConnection(
        private val emitter: MultiEmitter<in OutboundSseEvent>,
        val sse: Sse,
    ) {
        @Volatile
        var timeout: ScheduledFuture<*>? = null

        @Synchronized
        fun send(event: OutboundSseEvent): Boolean {
            if (emitter.isCancelled) {
                return false
            }
            return try {
                emitter.emit(event)
                true
            } catch (_: Exception) {
                false
            }
        }

        @Synchronized
        fun complete() {
            if (!emitter.isCancelled) {
                emitter.complete()
            }
        }
    }
}
