package com.soy.system.domain.vo

import java.time.LocalDateTime

/**
 * 消息记录视图对象 sys_message
 */
data class SysMessageVo(
    /**
     * 消息ID
     */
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
     * 扩展数据
     */
    var data: Any? = null,

    /**
     * 前端跳转路径
     */
    var path: String? = null,

    /**
     * 创建时间
     */
    var createTime: LocalDateTime? = null,
)
