package com.soy.system.service

import com.soy.common.core.domain.PageResult
import com.soy.common.mybatis.core.page.PageQuery
import com.soy.system.domain.SysUserRole
import com.soy.system.domain.bo.SysRoleBo
import com.soy.system.domain.vo.SysRoleVo

/**
 * 角色业务层
 */
interface ISysRoleService {
    /**
     * 分页查询角色列表
     */
    fun selectPageRoleList(role: SysRoleBo, pageQuery: PageQuery): PageResult<SysRoleVo>

    /**
     * 根据条件查询角色数据
     */
    fun selectRoleList(role: SysRoleBo): List<SysRoleVo>

    /**
     * 根据用户ID查询角色列表
     */
    fun selectRolesByUserId(userId: Long): List<SysRoleVo>

    /**
     * 根据用户ID查询角色列表(包含被授权状态)
     */
    fun selectRolesAuthByUserId(userId: Long): List<SysRoleVo>

    /**
     * 根据用户ID查询角色权限
     */
    fun selectRolePermissionByUserId(userId: Long): Set<String>

    /**
     * 查询所有角色
     */
    fun selectRoleAll(): List<SysRoleVo>

    /**
     * 根据用户ID获取角色选择框列表
     */
    fun selectRoleListByUserId(userId: Long): List<Long>

    /**
     * 通过角色ID查询角色
     */
    fun selectRoleById(roleId: Long): SysRoleVo?

    /**
     * 通过角色ID串查询角色
     */
    fun selectRoleByIds(roleIds: List<Long>): List<SysRoleVo>

    /**
     * 校验角色名称是否唯一
     */
    fun checkRoleNameUnique(role: SysRoleBo): Boolean

    /**
     * 校验角色权限是否唯一
     */
    fun checkRoleKeyUnique(role: SysRoleBo): Boolean

    /**
     * 校验角色是否允许操作
     */
    fun checkRoleAllowed(role: SysRoleBo)

    /**
     * 校验角色是否有数据权限
     */
    fun checkRoleDataScope(roleId: Long)

    /**
     * 校验角色是否有数据权限
     */
    fun checkRoleDataScope(roleIds: List<Long>)

    /**
     * 通过角色ID查询角色使用数量
     */
    fun countUserRoleByRoleId(roleId: Long): Long

    /**
     * 新增保存角色信息
     */
    fun insertRole(bo: SysRoleBo): Int

    /**
     * 修改角色基础信息（不包含菜单/数据权限）。
     */
    fun updateRoleBaseInfo(bo: SysRoleBo): Int

    /**
     * 修改角色权限信息（菜单权限 + 数据权限）。
     */
    fun updateRolePermission(bo: SysRoleBo): Int

    /**
     * 修改角色状态
     */
    fun updateRoleStatus(roleId: Long, status: String): Int


    /**
     * 通过角色ID删除角色
     */
    fun deleteRoleById(roleId: Long): Int

    /**
     * 批量删除角色信息
     */
    fun deleteRoleByIds(roleIds: List<Long>): Int

    /**
     * 取消授权用户角色
     */
    fun deleteAuthUser(userRole: SysUserRole): Int

    /**
     * 批量取消授权用户角色
     */
    fun deleteAuthUsers(roleId: Long, userIds: List<Long>): Int

    /**
     * 批量选择授权用户角色
     */
    fun insertAuthUsers(roleId: Long, userIds: List<Long>): Int

    /**
     * 根据角色ID清除该角色关联的所有在线用户的登录状态（踢出在线用户）
     */
    fun cleanOnlineUserByRole(roleId: Long)

    /**
     * 根据用户ID列表清除对应在线用户的登录状态（踢出指定用户）
     */
    fun cleanOnlineUser(userIds: List<Long>)
}
