package com.soy.system.api

import com.soy.system.api.domain.PushPayloadDTO

/**
 * 通用 消息服务
 */
interface MessageService {
    /**
     * 发送指定用户文本消息
     */
    fun sendMessage(userId: Long, message: String)

    /**
     * 全局广播文本消息
     */
    fun sendMessage(message: String)

    /**
     * 发送指定用户自定义消息体
     */
    fun sendMessage(userId: Long, payload: PushPayloadDTO)

    /**
     * 全局广播自定义消息体
     */
    fun sendMessage(payload: PushPayloadDTO)

    /**
     * 批量发布消息给指定用户列表
     */
    fun publishMessage(userIds: List<Long>, payload: PushPayloadDTO)

    /**
     * 发布全局广播文本消息
     */
    fun publishAll(message: String)

    /**
     * 发布全局广播自定义消息体
     */
    fun publishAll(payload: PushPayloadDTO)
}
