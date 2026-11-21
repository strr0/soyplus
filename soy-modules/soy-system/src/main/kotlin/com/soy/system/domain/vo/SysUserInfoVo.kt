package com.soy.system.domain.vo

/**
 * 用户信息
 */
data class SysUserInfoVo(
    /**
     * 用户信息
     */
    var user: SysUserVo? = null,

    /**
     * 角色ID列表
     */
    var roleIds: List<Long>? = null,

    /**
     * 角色列表
     */
    var roles: List<SysRoleVo>? = null,

    /**
     * 岗位ID列表
     */
    var postIds: List<Long>? = null,

    /**
     * 岗位列表
     */
    var posts: List<SysPostVo>? = null,
)
