package com.soy.system.service

import com.soy.system.api.domain.RoleDTO

/**
 * 用户权限处理
 */
interface ISysPermissionService {
    /**
     * 获取角色数据权限
     */
    fun getRolePermission(userId: Long): Set<String>

    /**
     * 获取菜单数据权限
     */
    fun getMenuPermission(userId: Long): Set<String>

    /**
     * 根据角色列表构建数据权限角色映射
     */
    fun getDataScopeRoleMap(roles: List<RoleDTO>): Map<String, List<Long>>
}
