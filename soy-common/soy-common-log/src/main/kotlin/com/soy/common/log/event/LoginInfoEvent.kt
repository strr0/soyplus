package com.soy.common.log.event

/**
 * 登录日志事件：请求线程内采集上下文，异步落库（对齐 RuoYi LoginInfoEvent）。
 */
data class LoginInfoEvent(
    var username: String? = null,
    var status: String? = null,
    var message: String? = null,
    var ip: String? = null,
    var userAgent: String? = null,
    var clientId: String? = null,
)