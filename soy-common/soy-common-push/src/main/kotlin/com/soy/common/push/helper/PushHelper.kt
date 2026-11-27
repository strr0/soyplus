package com.soy.common.push.helper

import com.soy.common.push.core.PushDispatcher
import com.soy.common.push.config.MessageProperties
import com.soy.common.push.dto.PushDTO
import com.soy.system.api.domain.PushPayloadDTO
import io.quarkus.arc.Arc

/**
 * 消息推送统一入口
 */
object PushHelper {

    private val properties: MessageProperties
        get() = Arc.container().instance(MessageProperties::class.java).get()

    private val dispatcher: PushDispatcher
        get() = Arc.container().instance(PushDispatcher::class.java).get()

    @JvmStatic
    fun isEnabled(): Boolean = properties.enabled

    @JvmStatic
    fun sendMessage(userId: Long, message: String) {
        sendMessage(userId, PushPayloadDTO.of(message = message))
    }

    @JvmStatic
    fun sendMessage(message: String) {
        sendMessage(PushPayloadDTO.of(message = message))
    }

    @JvmStatic
    fun sendMessage(userId: Long, payload: PushPayloadDTO) {
        if (isEnabled()) {
            dispatcher.sendMessage(userId, payload)
        }
    }

    @JvmStatic
    fun sendMessage(payload: PushPayloadDTO) {
        if (isEnabled()) {
            dispatcher.sendMessage(payload)
        }
    }

    @JvmStatic
    fun publishMessage(userIds: List<Long>, payload: PushPayloadDTO) {
        publishMessage(PushDTO.of(userIds, payload))
    }

    @JvmStatic
    fun publishMessage(pushDTO: PushDTO) {
        if (isEnabled()) {
            dispatcher.publishMessage(pushDTO)
        }
    }

    @JvmStatic
    fun publishAll(message: String) {
        publishAll(PushPayloadDTO.of(message = message))
    }

    @JvmStatic
    fun publishAll(payload: PushPayloadDTO) {
        if (isEnabled()) {
            dispatcher.publishAll(payload)
        }
    }
}
