package com.soy.system.domain.bo

import io.quarkus.runtime.annotations.RegisterForReflection
import java.time.LocalDateTime

/**
 * 系统访问记录业务对象 sys_login_info
 */
@RegisterForReflection
class SysLoginInfoBo(
    /**
     * 访问ID
     */
    var infoId: Long? = null,

    /**
     * 用户账号
     */
    var userName: String? = null,

    /**
     * 客户端
     */
    var clientKey: String? = null,

    /**
     * 设备类型
     */
    var deviceType: String? = null,

    /**
     * 登录IP地址
     */
    var ipaddr: String? = null,

    /**
     * 登录地点
     */
    var loginLocation: String? = null,

    /**
     * 浏览器类型
     */
    var browser: String? = null,

    /**
     * 操作系统
     */
    var os: String? = null,

    /**
     * 登录状态（0成功 1失败）
     */
    var status: String? = null,

    /**
     * 提示消息
     */
    var msg: String? = null,

    /**
     * 访问时间
     */
    var loginTime: LocalDateTime? = null,

    /**
     * 开始时间
     */
    val beginTime: String? = null,

    /**
     * 结束时间
     */
    val endTime: String? = null,
)
