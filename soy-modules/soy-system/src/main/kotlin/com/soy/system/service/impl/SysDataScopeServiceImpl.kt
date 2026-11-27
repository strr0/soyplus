package com.soy.system.service.impl

import cn.hutool.core.collection.CollUtil
import cn.hutool.core.util.ObjectUtil
import com.baomidou.mybatisplus.extension.kotlin.KtQueryWrapper
import com.soy.common.core.constant.CacheNames
import com.soy.common.core.exception.ServiceException
import com.soy.common.core.utils.StringUtils
import com.soy.common.mybatis.core.domain.DataPermissionAccess
import com.soy.common.mybatis.core.domain.RoleDataScope
import com.soy.common.mybatis.enums.DataScopeType
import com.soy.common.mybatis.spi.DataPermissionScopeProvider
import com.soy.common.satoken.utils.LoginHelper
import com.soy.system.api.domain.RoleDTO
import com.soy.system.api.model.LoginUser
import com.soy.system.domain.SysRoleDept
import com.soy.system.mapper.SysDeptMapper
import com.soy.system.mapper.SysRoleDeptMapper
import com.soy.system.service.ISysDataScopeService
import io.quarkus.cache.CacheResult
import jakarta.enterprise.context.ApplicationScoped

/**
 * 数据权限 实现
 */
@ApplicationScoped
class SysDataScopeServiceImpl(
    private val roleDeptMapper: SysRoleDeptMapper,
    private val deptMapper: SysDeptMapper,
) : ISysDataScopeService, DataPermissionScopeProvider {
    /**
     * 获取角色自定义权限
     *
     * @param roleId 角色Id
     * @return 逗号分隔的部门 id 字符串，未配置时返回 `-1`
     */
    @CacheResult(cacheName = CacheNames.SYS_ROLE_CUSTOM)
    override fun getRoleCustom(roleId: Long): String {
        if (ObjectUtil.isNull(roleId)) {
            return "-1"
        }
        val list: List<SysRoleDept> = roleDeptMapper.selectList(KtQueryWrapper(SysRoleDept::class.java).eq(SysRoleDept::roleId, roleId))
        if (CollUtil.isNotEmpty(list)) {
            return list.map { it.deptId }.joinToString(StringUtils.SEPARATOR)
        }
        return "-1"
    }

    /**
     * 获取部门及以下权限
     *
     * @param deptId 部门Id
     * @return 当前部门及其子部门的逗号分隔 id 字符串，未查询到时返回 `-1`
     */
    @CacheResult(cacheName = CacheNames.SYS_DEPT_AND_CHILD)
    override fun getDeptAndChild(deptId: Long): String {
        if (ObjectUtil.isNull(deptId)) {
            return "-1"
        }
        val deptIds: List<Long> = deptMapper.selectDeptAndChildById(deptId)
        return if (CollUtil.isNotEmpty(deptIds)) deptIds.map { it.toString() }.joinToString(StringUtils.SEPARATOR) else "-1"
    }

    override fun isSuperAdmin(): Boolean = LoginHelper.isSuperAdmin()

    override fun getRoleScopes(access: DataPermissionAccess): List<RoleDataScope> {
        if (isSuperAdmin()) {
            return listOf(RoleDataScope(DataScopeType.ALL))
        }
        val user = LoginHelper.getLoginUser<LoginUser>() ?: return emptyList()
        val roles = selectScopeRoles(user.roles.orEmpty(), user.dataScopeRoleMap, access)
        return roles.map { role ->
            val roleId = role.roleId ?: throw ServiceException("角色数据范围异常 => roleId为空")
            val type = DataScopeType.fromCode(role.dataScope)
                ?: throw ServiceException("角色数据范围异常 => ${role.dataScope}")
            when (type) {
                DataScopeType.ALL -> RoleDataScope(type)
                DataScopeType.CUSTOM -> RoleDataScope(type, deptIds = parseIds(getRoleCustom(roleId)))
                DataScopeType.DEPT -> RoleDataScope(type, deptIds = user.deptId?.let(::setOf).orEmpty())
                DataScopeType.DEPT_AND_CHILD -> user.deptId?.let {
                    RoleDataScope(type, deptIds = parseIds(getDeptAndChild(it)))
                } ?: RoleDataScope(type)
                DataScopeType.SELF -> RoleDataScope(type, userIds = user.userId?.let(::setOf).orEmpty())
                DataScopeType.DEPT_AND_CHILD_OR_SELF -> RoleDataScope(
                    type,
                    deptIds = user.deptId?.let { parseIds(getDeptAndChild(it)) }.orEmpty(),
                    userIds = user.userId?.let(::setOf).orEmpty(),
                )
            }
        }
    }

    private fun selectScopeRoles(
        roles: List<RoleDTO>,
        dataScopeRoleMap: Map<String, List<Long>>?,
        access: DataPermissionAccess,
    ): List<RoleDTO> {
        if (!access.constrained) {
            return roles.distinctBy { it.roleId }
        }
        val allRoleMap = roles.associateBy { it.roleId }
        val roleMap = linkedMapOf<Long, RoleDTO>()
        access.perms.forEach { permission ->
            dataScopeRoleMap?.get(permission).orEmpty().forEach { roleId ->
                allRoleMap[roleId]?.let { roleMap.putIfAbsent(roleId, it) }
            }
        }
        roles.filter { role ->
            role.roleKey.orEmpty().split(StringUtils.SEPARATOR).any(access.roleKeys::contains)
        }.forEach { role -> role.roleId?.let { roleMap.putIfAbsent(it, role) } }
        return roleMap.values.toList()
    }

    private fun parseIds(value: String): Set<Long> =
        value.split(StringUtils.SEPARATOR)
            .mapNotNull { it.toLongOrNull() }
            .filter { it > 0 }
            .toSet()
}
