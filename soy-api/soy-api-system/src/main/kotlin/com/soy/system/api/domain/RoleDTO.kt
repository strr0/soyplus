package com.soy.system.api.domain

import java.io.Serializable

/**
 * 角色简要信息对象（对齐 RuoYi RoleDTO）。
 */
data class RoleDTO(
    var roleId: Long? = null,
    var roleName: String? = null,
    var roleKey: String? = null,
    /** 数据范围（1：全部数据权限 2：自定数据权限 3：本部门数据权限 4：本部门及以下数据权限 5：仅本人数据权限 6：部门及以下或本人数据权限） */
    var dataScope: String? = null,
) : Serializable