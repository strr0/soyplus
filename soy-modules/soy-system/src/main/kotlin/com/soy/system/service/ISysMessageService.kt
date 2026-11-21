package com.soy.system.service

import com.soy.system.api.domain.PushPayloadDTO
import com.soy.system.domain.vo.SysMessageBoxVo

/**
 * 消息记录服务接口
 */
interface ISysMessageService {
    /**
     * 查询当前用户消息盒子数据
     * 按系统消息、通知公告、工作流消息分类返回
     */
    fun queryMessageBox(userId: Long): SysMessageBoxVo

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

    /**
     * 存储全局广播消息到数据库
     */
    fun storeAll(payload: PushPayloadDTO): PushPayloadDTO

    /**
     * 存储指定用户消息到数据库
     */
    fun storeUsers(userIds: List<Long>, payload: PushPayloadDTO): PushPayloadDTO
}
