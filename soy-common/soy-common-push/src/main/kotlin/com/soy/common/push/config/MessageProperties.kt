package com.soy.common.push.config

import com.soy.common.push.constant.MessageConstants
import com.soy.common.push.enums.MessageTransportEnum
import jakarta.enterprise.context.ApplicationScoped
import org.eclipse.microprofile.config.inject.ConfigProperty

/**
 * 消息推送配置
 */
@ApplicationScoped
open class MessageProperties(
    @ConfigProperty(name = "message.enabled", defaultValue = "true")
    val enabled: Boolean,
    @ConfigProperty(name = "message.transport", defaultValue = "sse")
    val transport: String,
    @ConfigProperty(name = "message.path", defaultValue = MessageConstants.MESSAGE_PATH)
    val path: String,
    @ConfigProperty(name = "message.allowed-origins", defaultValue = "*")
    val allowedOrigins: List<String>,
    @ConfigProperty(name = "message.sse-timeout", defaultValue = "86400000")
    val sseTimeout: Long,
    @ConfigProperty(name = "message.heartbeat-interval", defaultValue = "60")
    val heartbeatInterval: Long,
    @ConfigProperty(name = "message.websocket-send-time-limit", defaultValue = "10000")
    val webSocketSendTimeLimit: Long,
    @ConfigProperty(name = "message.websocket-buffer-size-limit", defaultValue = "64000")
    val webSocketBufferSizeLimit: Int,
) {
    val transportEnum: MessageTransportEnum
        get() = MessageTransportEnum.matches(transport) ?: MessageTransportEnum.SSE

    init {
        require(path == MessageConstants.MESSAGE_PATH) {
            "Quarkus 消息推送路由固定为 ${MessageConstants.MESSAGE_PATH}，当前 message.path=$path"
        }
    }
}
