package com.soy.system.service.impl

import cn.dev33.satoken.exception.SaTokenException
import cn.dev33.satoken.stp.StpUtil
import cn.hutool.core.bean.BeanUtil
import cn.hutool.core.collection.CollUtil
import cn.hutool.core.util.ObjectUtil
import com.baomidou.mybatisplus.extension.kotlin.KtQueryWrapper
import com.baomidou.mybatisplus.extension.kotlin.KtUpdateWrapper
import com.baomidou.mybatisplus.extension.plugins.pagination.Page
import com.fasterxml.jackson.databind.ObjectMapper
import com.soy.common.core.constant.CacheNames
import com.soy.common.core.constant.SystemConstants
import com.soy.common.core.domain.PageResult
import com.soy.common.core.exception.ServiceException
import com.soy.common.core.utils.StringUtils
import com.soy.common.mybatis.annotation.DataColumn
import com.soy.common.mybatis.annotation.DataPermission
import com.soy.common.mybatis.core.page.PageQuery
import com.soy.common.mybatis.helper.DataPermissionHelper
import com.soy.common.satoken.utils.LoginHelper
import com.soy.system.api.RoleService
import com.soy.system.api.model.LoginUser
import com.soy.system.domain.SysRole
import com.soy.system.domain.SysRoleDept
import com.soy.system.domain.SysRoleMenu
import com.soy.system.domain.SysUserRole
import com.soy.system.domain.bo.SysRoleBo
import com.soy.system.domain.vo.SysRoleVo
import com.soy.system.event.OnlineUserCleanEvent
import com.soy.system.mapper.SysRoleDeptMapper
import com.soy.system.mapper.SysRoleMapper
import com.soy.system.mapper.SysRoleMenuMapper
import com.soy.system.mapper.SysUserRoleMapper
import com.soy.system.service.ISysRoleService
import com.soy.system.service.ISysUserService
import io.quarkus.cache.CacheInvalidateAll
import io.vertx.core.eventbus.EventBus
import jakarta.enterprise.context.ApplicationScoped
import jakarta.transaction.Transactional

/**
 * 角色 业务层处理
 */
@ApplicationScoped
class SysRoleServiceImpl(
    private val roleMapper: SysRoleMapper,
    private val roleMenuMapper: SysRoleMenuMapper,
    private val userRoleMapper: SysUserRoleMapper,
    private val roleDeptMapper: SysRoleDeptMapper,
    private val userService: ISysUserService,
    private val objectMapper: ObjectMapper,
    private val eventBus: EventBus,
) : ISysRoleService, RoleService {

    /**
     * 分页查询角色列表
     */
    @DataPermission(
        DataColumn(key = ["deptName"], value = ["create_dept"]),
        DataColumn(key = ["userName"], value = ["create_by"]),
    )
    override fun selectPageRoleList(role: SysRoleBo, pageQuery: PageQuery): PageResult<SysRoleVo> {
        val page: Page<SysRoleVo> =
            roleMapper.selectPageRoleList(pageQuery.build<SysRole>(), this.buildQueryWrapper(role))
        return PageResult.build<SysRoleVo>(page.getRecords(), page.getTotal())
    }

    /**
     * 根据条件查询角色数据
     *
     * @param role 角色信息
     * @return 角色数据集合信息
     */
    @DataPermission(
        DataColumn(key = ["deptName"], value = ["create_dept"]),
        DataColumn(key = ["userName"], value = ["create_by"]),
    )
    override fun selectRoleList(role: SysRoleBo): List<SysRoleVo> {
        return roleMapper.selectRoleList(this.buildQueryWrapper(role))
    }

    /**
     * 构造角色列表查询条件。
     *
     * @param bo 角色筛选条件
     * @return 包含名称、权限字符、状态和创建时间区间的查询包装器
     */
    private fun buildQueryWrapper(bo: SysRoleBo): KtQueryWrapper<SysRole> {
        val wrapper = KtQueryWrapper(SysRole::class.java)
            .eq(bo.roleId != null, SysRole::roleId, bo.roleId)
            .like(StringUtils.isNotEmpty(bo.roleName), SysRole::roleName, bo.roleName)
            .eq(StringUtils.isNotEmpty(bo.status), SysRole::status, bo.status)
            .like(StringUtils.isNotEmpty(bo.roleKey), SysRole::roleKey, bo.roleKey)
            .ge(StringUtils.isNotEmpty(bo.beginTime), SysRole::createTime, bo.beginTime)
            .le(StringUtils.isNotEmpty(bo.endTime), SysRole::createTime, bo.endTime)
            .orderByAsc(SysRole::roleSort, SysRole::createTime)
        return wrapper
    }

    /**
     * 根据用户ID查询角色
     */
    override fun selectRolesByUserId(userId: Long): List<SysRoleVo> {
        return roleMapper.selectRolesByUserId(userId)
    }

    /**
     * 根据用户ID查询角色列表(包含被授权状态)
     */
    @DataPermission(
        DataColumn(key = ["deptName"], value = ["create_dept"]),
        DataColumn(key = ["userName"], value = ["create_by"]),
    )
    override fun selectRolesAuthByUserId(userId: Long): List<SysRoleVo> {
        val userRoles: List<SysRoleVo> = roleMapper.selectRolesByUserId(userId)
        val roles: List<SysRoleVo> = selectRoleAll()
        // 使用HashSet提高查找效率
        val userRoleIds: Set<Long?> = userRoles.map { it?.roleId }.toSet()
        for (role in roles) {
            if (userRoleIds.contains(role.roleId)) {
                role.flag = true
            }
        }
        return roles
    }

    /**
     * 根据用户ID查询权限
     */
    override fun selectRolePermissionByUserId(userId: Long): Set<String> {
        val perms: List<SysRoleVo> = roleMapper.selectRolesByUserId(userId)
        val permsSet: MutableSet<String> = mutableSetOf()
        for (perm in perms) {
            if (ObjectUtil.isNotNull(perm)) {
                permsSet.addAll(StringUtils.splitList(perm.roleKey?.trim()))
            }
        }
        return permsSet
    }

    /**
     * 查询所有角色
     */
    @DataPermission(
        DataColumn(key = ["deptName"], value = ["create_dept"]),
        DataColumn(key = ["userName"], value = ["create_by"]),
    )
    override fun selectRoleAll(): List<SysRoleVo> {
        return this.selectRoleList(SysRoleBo())
    }

    /**
     * 根据用户ID获取角色选择框列表
     */
    override fun selectRoleListByUserId(userId: Long): List<Long> {
        val list: List<SysRoleVo> = roleMapper.selectRolesByUserId(userId)
        return list.map { it.roleId!! }
    }

    /**
     * 通过角色ID查询角色
     */
    @DataPermission(
        DataColumn(key = ["deptName"], value = ["create_dept"]),
        DataColumn(key = ["userName"], value = ["create_by"]),
    )
    override fun selectRoleById(roleId: Long): SysRoleVo? {
        return roleMapper.selectRoleById(roleId)
    }

    /**
     * 通过角色ID串查询角色
     */
    @DataPermission(
        DataColumn(key = ["deptName"], value = ["create_dept"]),
        DataColumn(key = ["userName"], value = ["create_by"]),
    )
    override fun selectRoleByIds(roleIds: List<Long>): List<SysRoleVo> {
        return roleMapper.selectRoleList(KtQueryWrapper(SysRole::class.java)
            .eq(SysRole::status, SystemConstants.NORMAL)
            .`in`(CollUtil.isNotEmpty(roleIds), SysRole::roleId, roleIds)
        )
    }

    /**
     * 校验角色名称是否唯一
     */
    override fun checkRoleNameUnique(role: SysRoleBo): Boolean {
        val exist: Boolean = roleMapper.exists(KtQueryWrapper(SysRole::class.java)
            .eq(SysRole::roleName, role.roleName)
            .ne(role.roleId != null, SysRole::roleId, role.roleId))
        return !exist
    }

    /**
     * 校验角色权限是否唯一
     */
    override fun checkRoleKeyUnique(role: SysRoleBo): Boolean {
        val exist: Boolean = roleMapper.exists(KtQueryWrapper(SysRole::class.java)
            .eq(SysRole::roleKey, role.roleKey)
            .ne(role.roleId != null, SysRole::roleId, role.roleId))
        return !exist
    }

    /**
     * 校验角色是否允许操作
     */
    override fun checkRoleAllowed(role: SysRoleBo) {
        if (ObjectUtil.isNotNull(role.roleId) && SystemConstants.SUPER_ADMIN_ROLE_ID.equals(role.roleId)) {
            throw ServiceException("不允许操作超级管理员角色")
        }
        if (role.roleId == null && SystemConstants.SUPER_ADMIN_ROLE_KEY == role.roleKey) {
            throw ServiceException("不允许使用系统内置管理员角色标识符!")
        }
        if (role.roleId != null) {
            val sysRole: SysRole? = roleMapper.selectById(role.roleId)
            if (sysRole?.roleKey != role.roleKey) {
                if (SystemConstants.SUPER_ADMIN_ROLE_KEY == sysRole?.roleKey) {
                    throw ServiceException("不允许修改系统内置管理员角色标识符!")
                } else if (SystemConstants.SUPER_ADMIN_ROLE_KEY == role.roleKey) {
                    throw ServiceException("不允许使用系统内置管理员角色标识符!")
                }
            }
        }
    }

    /**
     * 校验角色是否有数据权限
     */
    @DataPermission(
        DataColumn(key = ["deptName"], value = ["create_dept"]),
        DataColumn(key = ["userName"], value = ["create_by"]),
    )
    override fun checkRoleDataScope(roleId: Long) {
        if (ObjectUtil.isNull(roleId)) {
            return
        }
        this.checkRoleDataScope(mutableListOf<Long>(roleId!!))
    }

    /**
     * 校验角色是否有数据权限
     */
    @DataPermission(
        DataColumn(key = ["deptName"], value = ["create_dept"]),
        DataColumn(key = ["userName"], value = ["create_by"]),
    )
    override fun checkRoleDataScope(roleIds: List<Long>) {
        if (CollUtil.isEmpty(roleIds) || LoginHelper.isSuperAdmin()) {
            return
        }
        val count = roleMapper.selectRoleCount(roleIds)
        if (count != roleIds!!.size.toLong()) {
            throw ServiceException("没有权限访问部分角色数据！")
        }
    }

    /**
     * 通过角色ID查询角色使用数量
     */
    override fun countUserRoleByRoleId(roleId: Long): Long {
        return userRoleMapper.selectCount(KtQueryWrapper(SysUserRole::class.java).eq(SysUserRole::roleId, roleId))
    }

    /**
     * 新增保存角色信息
     */
    @Transactional
    override fun insertRole(bo: SysRoleBo): Int {
        val role: SysRole = objectMapper.convertValue(bo, SysRole::class.java)
        // 新增角色信息
        roleMapper.insert(role)
        bo.roleId = role.roleId
        return insertRoleMenu(bo)
    }

    /**
     * 修改角色基础信息（不更新菜单与数据权限）。
     */
    @DataPermission(
        DataColumn(key = ["deptName"], value = ["create_dept"]),
        DataColumn(key = ["userName"], value = ["create_by"]),
    )
    @Transactional
    override fun updateRoleBaseInfo(bo: SysRoleBo): Int {
        val roleId = bo.roleId!!
        if (SystemConstants.DISABLE == bo.status &&
            DataPermissionHelper.ignore { countUserRoleByRoleId(roleId) } > 0
        ) {
            throw ServiceException("角色已分配，不能禁用!")
        }
        return roleMapper.update(
            KtUpdateWrapper(SysRole::class.java)
                .set(SysRole::roleName, bo.roleName)
                .set(SysRole::roleKey, bo.roleKey)
                .set(SysRole::roleSort, bo.roleSort)
                .set(bo.status != null, SysRole::status, bo.status)
                .set(bo.remark != null, SysRole::remark, bo.remark)
                .eq(SysRole::roleId, roleId)
        )
    }

    /**
     * 修改角色权限信息（菜单权限 + 数据权限）。
     */
    @DataPermission(
        DataColumn(key = ["deptName"], value = ["create_dept"]),
        DataColumn(key = ["userName"], value = ["create_by"]),
    )
    @CacheInvalidateAll(cacheName = CacheNames.SYS_ROLE_CUSTOM)
    @Transactional
    override fun updateRolePermission(bo: SysRoleBo): Int {
        val roleId = bo.roleId!!
        val rows = roleMapper.update(
            KtUpdateWrapper(SysRole::class.java)
                .set(bo.dataScope != null, SysRole::dataScope, bo.dataScope)
                .set(bo.menuCheckStrictly != null, SysRole::menuCheckStrictly, bo.menuCheckStrictly)
                .set(bo.deptCheckStrictly != null, SysRole::deptCheckStrictly, bo.deptCheckStrictly)
                .eq(SysRole::roleId, roleId)
        )
        if (rows == 0) {
            throw ServiceException("没有权限访问角色数据！")
        }
        return DataPermissionHelper.ignore {
            roleMenuMapper.delete(KtQueryWrapper(SysRoleMenu::class.java).eq(SysRoleMenu::roleId, roleId))
            insertRoleMenu(bo)
            roleDeptMapper.delete(KtQueryWrapper(SysRoleDept::class.java).eq(SysRoleDept::roleId, roleId))
            insertRoleDept(bo)
        }
    }

    /**
     * 修改角色状态
     */
    @DataPermission(
        DataColumn(key = ["deptName"], value = ["create_dept"]),
        DataColumn(key = ["userName"], value = ["create_by"]),
    )
    override fun updateRoleStatus(roleId: Long, status: String): Int {
        if (SystemConstants.DISABLE == status && DataPermissionHelper.ignore { countUserRoleByRoleId(roleId) } > 0) {
            throw ServiceException("角色已分配，不能禁用!")
        }
        val rows = roleMapper.update(KtUpdateWrapper(SysRole::class.java)
            .set(SysRole::status, status)
            .eq(SysRole::roleId, roleId))
        if (rows == 0) {
            throw ServiceException("没有权限访问角色数据！")
        }
        return rows
    }


    /**
     * 新增角色菜单信息
     */
    private fun insertRoleMenu(role: SysRoleBo): Int {
        var rows = 1
        // 新增用户与角色管理
        val list: MutableList<SysRoleMenu> = ArrayList<SysRoleMenu>()
        for (menuId in role.menuIds!!) {
            val rm: SysRoleMenu = SysRoleMenu()
            rm.roleId = role.roleId
            rm.menuId = menuId
            list.add(rm)
        }
        if (CollUtil.isNotEmpty(list)) {
            rows = if (roleMenuMapper.insertBatch(list)) list.size else 0
        }
        return rows
    }

    /**
     * 新增角色部门信息(数据权限)
     */
    private fun insertRoleDept(role: SysRoleBo): Int {
        var rows = 1
        // 新增角色与部门（数据权限）管理
        val list: MutableList<SysRoleDept> = ArrayList<SysRoleDept>()
        for (deptId in role.deptIds!!) {
            val rd: SysRoleDept = SysRoleDept()
            rd.roleId = role.roleId
            rd.deptId = deptId
            list.add(rd)
        }
        if (CollUtil.isNotEmpty(list)) {
            rows = if (roleDeptMapper.insertBatch(list)) list.size else 0
        }
        return rows
    }

    /**
     * 通过角色ID删除角色
     */
    @DataPermission(
        DataColumn(key = ["deptName"], value = ["create_dept"]),
        DataColumn(key = ["userName"], value = ["create_by"]),
    )
    @CacheInvalidateAll(cacheName = CacheNames.SYS_ROLE_CUSTOM)
    @Transactional
    override fun deleteRoleById(roleId: Long): Int {
        val rows = roleMapper.deleteById(roleId)
        if (rows == 0) {
            throw ServiceException("没有权限访问角色数据！")
        }
        DataPermissionHelper.ignore {
            roleMenuMapper.delete(KtQueryWrapper(SysRoleMenu::class.java).eq(SysRoleMenu::roleId, roleId))
            roleDeptMapper.delete(KtQueryWrapper(SysRoleDept::class.java).eq(SysRoleDept::roleId, roleId))
        }
        return rows
    }

    /**
     * 批量删除角色信息
     */
    @DataPermission(
        DataColumn(key = ["deptName"], value = ["create_dept"]),
        DataColumn(key = ["userName"], value = ["create_by"]),
    )
    @CacheInvalidateAll(cacheName = CacheNames.SYS_ROLE_CUSTOM)
    @Transactional
    override fun deleteRoleByIds(roleIds: List<Long>): Int {
        val distinctRoleIds = roleIds.distinct()
        this.checkRoleDataScope(distinctRoleIds)
        val roles: MutableList<SysRole> = roleMapper.selectByIds(distinctRoleIds)
        for (role in roles) {
            checkRoleAllowed(BeanUtil.toBean<SysRoleBo>(role, SysRoleBo::class.java))
            if (DataPermissionHelper.ignore { countUserRoleByRoleId(role.roleId!!) } > 0) {
                throw ServiceException(String.format("%1\$s已分配，不能删除!", role.roleName))
            }
        }
        val rows = roleMapper.deleteByIds(distinctRoleIds)
        if (rows != distinctRoleIds.size) {
            throw ServiceException("没有权限访问部分角色数据！")
        }
        DataPermissionHelper.ignore {
            roleMenuMapper.delete(KtQueryWrapper(SysRoleMenu::class.java).`in`(SysRoleMenu::roleId, distinctRoleIds))
            roleDeptMapper.delete(KtQueryWrapper(SysRoleDept::class.java).`in`(SysRoleDept::roleId, distinctRoleIds))
        }
        return rows
    }

    /**
     * 取消授权用户角色
     */
    @DataPermission(
        DataColumn(key = ["deptName"], value = ["create_dept"]),
        DataColumn(key = ["userName"], value = ["create_by"]),
    )
    @Transactional
    override fun deleteAuthUser(userRole: SysUserRole): Int {
        if (LoginHelper.getUserId() == userRole.userId) {
            throw ServiceException("不允许修改当前用户角色!")
        }
        checkRoleDataScope(userRole.roleId!!)
        userService.checkUserDataScope(userRole.userId!!)
        return DataPermissionHelper.ignore {
            val rows: Int = userRoleMapper.delete(KtQueryWrapper(SysUserRole::class.java)
                .eq(SysUserRole::roleId, userRole.roleId)
                .eq(SysUserRole::userId, userRole.userId))
            if (rows > 0) {
                eventBus.publish("cleanOnlineUser", OnlineUserCleanEvent.byUsers(listOf(userRole.userId!!)))
            }
            rows
        }
    }

    /**
     * 批量取消授权用户角色
     */
    @DataPermission(
        DataColumn(key = ["deptName"], value = ["create_dept"]),
        DataColumn(key = ["userName"], value = ["create_by"]),
    )
    @Transactional
    override fun deleteAuthUsers(roleId: Long, userIds: List<Long>): Int {
        if (userIds.contains(LoginHelper.getUserId())) {
            throw ServiceException("不允许修改当前用户角色!")
        }
        checkRoleDataScope(roleId)
        userIds.forEach(userService::checkUserDataScope)
        return DataPermissionHelper.ignore {
            val rows: Int = userRoleMapper.delete(KtQueryWrapper(SysUserRole::class.java)
                .eq(SysUserRole::roleId, roleId)
                .`in`(SysUserRole::userId, userIds))
            if (rows > 0) {
                eventBus.publish("cleanOnlineUser", OnlineUserCleanEvent.byUsers(userIds))
            }
            rows
        }
    }

    /**
     * 批量选择授权用户角色
     */
    @DataPermission(
        DataColumn(key = ["deptName"], value = ["create_dept"]),
        DataColumn(key = ["userName"], value = ["create_by"]),
    )
    @Transactional
    override fun insertAuthUsers(roleId: Long, userIds: List<Long>): Int {
        if (userIds.contains(LoginHelper.getUserId())) {
            throw ServiceException("不允许修改当前用户角色!")
        }
        checkRoleDataScope(roleId)
        userIds.forEach(userService::checkUserDataScope)
        return DataPermissionHelper.ignore {
            var rows = 1
            val list: List<SysUserRole> = userIds.map { userId ->
                val ur: SysUserRole = SysUserRole()
                ur.userId = userId
                ur.roleId = roleId
                ur
            }
            if (CollUtil.isNotEmpty(list)) {
                rows = if (userRoleMapper.insertBatch(list)) list.size else 0
            }
            if (rows > 0) {
                eventBus.publish("cleanOnlineUser", OnlineUserCleanEvent.byUsers(userIds))
            }
            rows
        }
    }

    /**
     * 根据角色ID清除该角色关联的所有在线用户的登录状态（踢出在线用户）
     */
    override fun cleanOnlineUserByRole(roleId: Long) {
        // 如果角色未绑定用户 直接返回
        val num: Long = userRoleMapper.selectCount(KtQueryWrapper(SysUserRole::class.java).eq(SysUserRole::roleId, roleId))
        if (num == 0L) {
            return
        }
        val keys: List<String> = StpUtil.searchTokenValue("", 0, -1, false)
        if (CollUtil.isEmpty(keys)) {
            return
        }
        keys.forEach { key ->
            val token = key.substringAfterLast(':')
            try {
                if (StpUtil.stpLogic.getTokenActiveTimeoutByToken(token) < -1) {
                    return@forEach
                }
                val loginUser: LoginUser? = LoginHelper.getLoginUser(token)
                if (loginUser?.roles?.any { it.roleId == roleId } == true) {
                    StpUtil.logoutByTokenValue(token)
                }
            } catch (ignored: SaTokenException) {
            }
        }
    }

    /**
     * 根据用户ID列表清除对应在线用户的登录状态（踢出指定用户）
     */
    override fun cleanOnlineUser(userIds: List<Long>) {
        if (CollUtil.isEmpty(userIds)) {
            return
        }
        val keys: List<String> = StpUtil.searchTokenValue("", 0, -1, false)
        if (CollUtil.isEmpty(keys)) {
            return
        }
        keys.forEach { key ->
            val token = key.substringAfterLast(':')
            try {
                if (StpUtil.stpLogic.getTokenActiveTimeoutByToken(token) < -1) {
                    return@forEach
                }
                val loginUser: LoginUser? = LoginHelper.getLoginUser(token)
                if (loginUser != null && userIds.contains(loginUser.userId)) {
                    StpUtil.logoutByTokenValue(token)
                }
            } catch (ignored: SaTokenException) {
            }
        }
    }

    /**
     * 根据角色 ID 列表查询角色名称映射关系
     */
    override fun selectRoleNamesByIds(roleIds: List<Long>): Map<Long, String> {
        if (CollUtil.isEmpty(roleIds)) {
            return mapOf<Long, String>()
        }
        val list: List<SysRole> = roleMapper.selectList(KtQueryWrapper(SysRole::class.java)
            .`in`(SysRole::roleId, roleIds))
        return list.associate { it.roleId!! to it.roleName }
    }
}
