package com.soy.system.api.domain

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
) : Serializable
