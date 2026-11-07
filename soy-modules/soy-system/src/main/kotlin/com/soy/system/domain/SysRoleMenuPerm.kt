package com.soy.system.domain

import io.quarkus.runtime.annotations.RegisterForReflection

/**
 * 角色-菜单权限查询投影（对齐 RuoYi SysRoleMenuPermVo，仅用于 selectMenuPermsByRoleIds 结果映射）。
 */
@RegisterForReflection
data class SysRoleMenuPerm(
    var roleId: Long? = null,
    var perms: String? = null,
)