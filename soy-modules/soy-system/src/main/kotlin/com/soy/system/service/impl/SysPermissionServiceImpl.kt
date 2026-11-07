package com.soy.system.service.impl

import com.soy.common.core.constant.SystemConstants
import com.soy.common.satoken.utils.LoginHelper
import com.soy.system.api.domain.RoleDTO
import com.soy.system.mapper.SysMenuMapper
import com.soy.system.mapper.SysRoleMapper
import com.soy.system.service.ISysPermissionService
import jakarta.enterprise.context.ApplicationScoped

/**
 * 用户权限处理（对齐 RuoYi SysPermissionServiceImpl）。
 */
@ApplicationScoped
class SysPermissionServiceImpl(
    private val roleMapper: SysRoleMapper,
    private val menuMapper: SysMenuMapper,
) : ISysPermissionService {

    override fun getRolePermission(userId: Long): Set<String> {
        if (LoginHelper.isSuperAdmin(userId)) {
            return setOf(SystemConstants.SUPER_ADMIN_ROLE_KEY)
        }
        val perms = HashSet<String>()
        for (role in roleMapper.selectRolesByUserId(userId)) {
            role.roleKey.trim().split(",").forEach { if (it.isNotBlank()) perms.add(it) }
        }
        return perms
    }

    override fun getMenuPermission(userId: Long): Set<String> {
        if (LoginHelper.isSuperAdmin(userId)) {
            return setOf("*:*:*")
        }
        return menuMapper.selectMenuPermsByUserId(userId)
            .filterNotNull()
            .filter { it.isNotBlank() }
            .toHashSet()
    }

    override fun getDataScopeRoleMap(roles: List<RoleDTO>): Map<String, List<Long>> {
        val roleIds = roles.mapNotNull { it.roleId }
        if (roleIds.isEmpty()) {
            return emptyMap()
        }
        val result = LinkedHashMap<String, MutableList<Long>>()
        for (item in menuMapper.selectMenuPermsByRoleIds(roleIds)) {
            val perm = item.perms
            val roleId = item.roleId
            if (perm.isNullOrBlank() || roleId == null) {
                continue
            }
            result.computeIfAbsent(perm) { ArrayList() }.add(roleId)
        }
        return result
    }
}