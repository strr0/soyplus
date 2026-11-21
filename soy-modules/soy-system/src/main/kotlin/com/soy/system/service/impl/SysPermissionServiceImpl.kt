package com.soy.system.service.impl

import cn.hutool.core.collection.CollUtil
import com.soy.common.core.constant.SystemConstants
import com.soy.common.satoken.utils.LoginHelper
import com.soy.system.api.domain.RoleDTO
import com.soy.system.service.ISysMenuService
import com.soy.system.service.ISysPermissionService
import com.soy.system.service.ISysRoleService
import jakarta.enterprise.context.ApplicationScoped

/**
 * 用户权限处理
 */
@ApplicationScoped
class SysPermissionServiceImpl(
    private val roleService: ISysRoleService,
    private val menuService: ISysMenuService,
) : ISysPermissionService {

    /**
     * 获取角色数据权限
     */
    override fun getRolePermission(userId: Long): Set<String> {
        val roles: MutableSet<String> = HashSet<String>()
        // 管理员拥有所有权限
        if (LoginHelper.isSuperAdmin(userId)) {
            roles.add(SystemConstants.SUPER_ADMIN_ROLE_KEY)
        } else {
            roles.addAll(roleService.selectRolePermissionByUserId(userId))
        }
        return roles
    }

    /**
     * 获取菜单数据权限
     */
    override fun getMenuPermission(userId: Long): Set<String> {
        val perms: MutableSet<String> = HashSet<String>()
        // 管理员拥有所有权限
        if (LoginHelper.isSuperAdmin(userId)) {
            perms.add("*:*:*")
        } else {
            perms.addAll(menuService.selectMenuPermsByUserId(userId))
        }
        return perms
    }

    /**
     * 按权限标识汇总具备数据权限的角色集合。
     */
    override fun getDataScopeRoleMap(roles: List<RoleDTO>): Map<String, List<Long>> {
        if (CollUtil.isEmpty(roles)) {
            return mapOf()
        }
        val roleIds: List<Long> = roles.map { it.roleId!! }
        val permsRoleIds: Map<Long, Set<String>> = menuService.selectMenuPermsByRoleIds(roleIds)
        val rolePermsMap: MutableMap<String, MutableList<Long>> = mutableMapOf()
        permsRoleIds.forEach { (roleId: Long, perms: Set<String>) ->
            perms.forEach { perm: String ->
                rolePermsMap.computeIfAbsent(perm) { mutableListOf() }
                    .add(roleId)
            }
        }
        return rolePermsMap
    }
}
