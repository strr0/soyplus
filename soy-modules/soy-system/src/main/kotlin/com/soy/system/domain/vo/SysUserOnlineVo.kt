package com.soy.system.domain.vo

import io.quarkus.runtime.annotations.RegisterForReflection
import java.io.Serializable

/**
 * 当前在线会话
 */
@RegisterForReflection
data class SysUserOnlineVo(
    var tokenId: String? = null,
    var deptName: String? = null,
    var userName: String? = null,
    var clientKey: String? = null,
    var deviceType: String? = null,
    var ipaddr: String? = null,
    var loginLocation: String? = null,
    var browser: String? = null,
    var os: String? = null,
    var loginTime: Long? = null,
) : Serializable
