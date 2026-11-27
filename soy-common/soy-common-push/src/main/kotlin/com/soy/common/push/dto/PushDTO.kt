package com.soy.common.push.dto

import com.soy.system.api.domain.PushPayloadDTO
import java.io.Serializable

/**
 * Redis 消息主题信封
 */
data class PushDTO(
    var userIds: List<Long>? = null,
    var payload: PushPayloadDTO? = null,
) : Serializable {
    companion object {
        @JvmStatic
        fun of(userIds: List<Long>?, payload: PushPayloadDTO?): PushDTO = PushDTO(userIds, payload)

        @JvmStatic
        fun broadcast(payload: PushPayloadDTO?): PushDTO = PushDTO(null, payload)
    }
}
