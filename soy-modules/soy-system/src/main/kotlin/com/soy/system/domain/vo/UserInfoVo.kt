package com.soy.system.domain.vo

import io.quarkus.runtime.annotations.RegisterForReflection

/**
 * 登录用户信息
 */
@RegisterForReflection
data class UserInfoVo(
    /**
     * 用户基本信息
     */
    var user: SysUserVo? = null,

    /**
     * 菜单权限
     */
    var permissions: Set<String>? = null,

    /**
     * 角色权限
     */
    var roles: Set<String>? = null,
)