package com.soy.common.push.core

import com.soy.common.push.constant.MessageConstants
import com.soy.common.push.dto.PushDTO
import com.soy.system.api.domain.PushPayloadDTO

/**
 * 消息会话管理器
 */
interface PushSessionManager {
    fun sendMessage(userId: Long, payload: PushPayloadDTO)

    fun sendMessage(payload: PushPayloadDTO)

    fun publishMessage(pushDTO: PushDTO)

    fun publishAll(payload: PushPayloadDTO)
}

internal fun publishPush(pushDTO: PushDTO?) {
    if (pushDTO?.payload == null) {
        return
    }
    val json = com.soy.common.json.utils.JsonUtils.toJsonString(pushDTO)
    com.soy.common.redis.utils.RedisUtils.publish(MessageConstants.MESSAGE_TOPIC, json)
}
