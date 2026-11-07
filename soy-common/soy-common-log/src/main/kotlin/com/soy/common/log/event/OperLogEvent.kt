package com.soy.common.log.event

import java.time.LocalDateTime

/**
 * 操作日志事件：请求线程内采集全部上下文，异步落库（对齐 RuoYi OperLogEvent）。
 */
data class OperLogEvent(
    var title: String? = null,
    var businessType: Int? = null,
    var method: String? = null,
    var requestMethod: String? = null,
    var operatorType: Int? = null,
    var operName: String? = null,
    var userId: Long? = null,
    var deptId: Long? = null,
    var deptName: String? = null,
    var clientKey: String? = null,
    var deviceType: String? = null,
    var browser: String? = null,
    var os: String? = null,
    var operUrl: String? = null,
    var operIp: String? = null,
    var operLocation: String? = null,
    var operParam: String? = null,
    var jsonResult: String? = null,
    var status: Int? = null,
    var errorMsg: String? = null,
    var operTime: LocalDateTime? = null,
    var costTime: Long? = null,
)