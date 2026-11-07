package com.soy.system.service

import com.soy.system.api.domain.RoleDTO

interface ISysPermissionService {
    fun getRolePermission(userId: Long): Set<String>

    fun getMenuPermission(userId: Long): Set<String>

    fun getDataScopeRoleMap(roles: List<RoleDTO>): Map<String, List<Long>>
}