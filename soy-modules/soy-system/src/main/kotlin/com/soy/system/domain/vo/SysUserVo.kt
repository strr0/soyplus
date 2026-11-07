package com.soy.system.domain.vo

import com.fasterxml.jackson.annotation.JsonProperty
import io.quarkus.runtime.annotations.RegisterForReflection
import java.time.LocalDateTime

/**
 * 用户信息视图对象（对齐 RuoYi SysUserVo）。
 * 脱敏（@Sensitive）与翻译（@Translation：avatarUrl/deptName）随后续模块补充。
 */
@RegisterForReflection
data class SysUserVo(
    var userId: Long? = null,
    var deptId: Long? = null,
    var userName: String? = null,
    var nickName: String? = null,
    var userType: String? = null,
    var email: String? = null,
    var phoneNumber: String? = null,
    var gender: String? = null,
    var avatar: Long? = null,
    @JsonProperty(access = JsonProperty.Access.WRITE_ONLY)
    var password: String? = null,
    var status: String? = null,
    var loginIp: String? = null,
    var loginDate: LocalDateTime? = null,
    var remark: String? = null,
    var createTime: LocalDateTime? = null,
    var updateTime: LocalDateTime? = null,
    var roles: List<SysRoleVo>? = null,
)