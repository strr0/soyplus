package com.soy.common.push.websocket

import com.soy.common.push.config.MessageProperties
import io.quarkus.arc.Arc
import jakarta.websocket.server.ServerEndpointConfig

/**
 * WebSocket 来源校验
 */
class MessageWebSocketConfigurator : ServerEndpointConfig.Configurator() {
    override fun checkOrigin(origin: String?): Boolean {
        val properties = Arc.container().instance(MessageProperties::class.java).get()
        return properties.allowedOrigins.any {
            it == "*" || (origin != null && it.equals(origin, ignoreCase = true))
        }
    }
}
