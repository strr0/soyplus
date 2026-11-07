package com.soy.system.domain.vo

import io.quarkus.runtime.annotations.RegisterForReflection

/**
 * 登录用户信息（对齐 RuoYi UserInfoVo）。
 */
@RegisterForReflection
data class UserInfoVo(
    var user: SysUserVo? = null,
    var permissions: Set<String>? = null,
    var roles: Set<String>? = null,
)