package com.soy.system.api

/**
 * 通用 角色服务
 */
interface RoleService {
    /**
     * 根据角色 ID 列表查询角色名称映射关系
     */
    fun selectRoleNamesByIds(roleIds: List<Long>): Map<Long, String>
}
