package com.soy.system.api.domain

import com.soy.common.core.enums.PushSourceEnum
import com.soy.common.core.enums.PushTypeEnum
import java.io.Serializable

/**
 * 推送给前端的统一消息体
 */
class PushPayloadDTO(
    /**
     * 消息记录ID
     */
    var messageId: Long? = null,

    /**
     * 消息类型
     */
    var type: String? = null,

    /**
     * 消息来源
     */
    var source: String? = null,

    /**
     * 文本消息
     */
    var message: String? = null,

    /**
     * 扩展数据
     */
    var data: Any? = null,

    /**
     * 前端跳转路径
     */
    var path: String? = null,

    /**
     * 时间戳
     */
    var timestamp: Long? = null,
) : Serializable {
    companion object {
        @JvmStatic
        @JvmOverloads
        fun of(
            type: String? = null,
            source: String? = null,
            message: String? = null,
            data: Any? = null,
        ): PushPayloadDTO = PushPayloadDTO(
            type = type?.takeIf { it.isNotBlank() } ?: PushTypeEnum.MESSAGE.type,
            source = source?.takeIf { it.isNotBlank() } ?: PushSourceEnum.BACKEND.source,
            message = message,
            data = data,
            timestamp = System.currentTimeMillis(),
        )

        @JvmStatic
        @JvmOverloads
        fun of(
            type: PushTypeEnum?,
            source: PushSourceEnum?,
            message: String? = null,
            data: Any? = null,
            path: String? = null,
        ): PushPayloadDTO = of(type?.type, source?.source, message, data).also { it.path = path }
    }
}
