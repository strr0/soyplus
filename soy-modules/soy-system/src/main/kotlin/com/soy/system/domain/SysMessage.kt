package com.soy.system.domain

import com.baomidou.mybatisplus.annotation.TableId
import com.baomidou.mybatisplus.annotation.TableName
import com.soy.common.mybatis.core.domain.BaseEntity

/**
 * 消息记录表 sys_message
 */
@TableName("sys_message")
class SysMessage(
    /**
     * 消息ID
     */
    @TableId(value = "message_id")
    var messageId: Long? = null,

    /**
     * 消息分组
     */
    var category: String? = null,

    /**
     * 消息类型
     */
    var type: String? = null,

    /**
     * 消息来源
     */
    var source: String? = null,

    /**
     * 标题
     */
    var title: String? = null,

    /**
     * 摘要消息
     */
    var message: String? = null,

    /**
     * 详细内容
     */
    var content: String? = null,

    /**
     * 扩展数据 JSON
     */
    var dataJson: String? = null,

    /**
     * 前端跳转路径
     */
    var path: String? = null,

    /**
     * 目标用户ID串，0 表示全局
     */
    var sendUserIds: String? = null,
) : BaseEntity()
