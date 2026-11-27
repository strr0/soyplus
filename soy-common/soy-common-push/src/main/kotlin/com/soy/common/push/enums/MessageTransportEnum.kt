package com.soy.common.push.enums

/**
 * 消息传输方式
 */
enum class MessageTransportEnum(val value: String) {
    SSE("sse"),
    WEBSOCKET("websocket");

    companion object {
        fun matches(value: String?): MessageTransportEnum? =
            entries.firstOrNull { it.value.equals(value, ignoreCase = true) }
    }
}
