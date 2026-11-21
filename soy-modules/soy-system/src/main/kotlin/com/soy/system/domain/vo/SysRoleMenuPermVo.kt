package com.soy.system.domain.vo

/**
 * 角色菜单权限视图
 */
data class SysRoleMenuPermVo(
    /**
     * 角色ID
     */
    var roleId: Long? = null,

    /**
     * 权限字符串
     */
    var perms: String? = null,
)
