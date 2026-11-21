package com.soy.system.resource

import cn.dev33.satoken.annotation.SaCheckPermission
import cn.hutool.core.lang.tree.Tree
import com.soy.common.core.domain.PageResult
import com.soy.common.core.domain.R
import com.soy.common.excel.utils.ExcelBuilder
import com.soy.common.log.annotation.Log
import com.soy.common.log.enums.BusinessType
import com.soy.common.mybatis.core.page.PageQuery
import com.soy.common.redis.annotation.RepeatSubmit
import com.soy.system.domain.SysUserRole
import com.soy.system.domain.bo.SysDeptBo
import com.soy.system.domain.bo.SysRoleBo
import com.soy.system.domain.bo.SysUserBo
import com.soy.system.domain.vo.SysRoleVo
import com.soy.system.domain.vo.SysUserVo
import com.soy.system.event.OnlineUserCleanEvent
import com.soy.system.service.ISysDeptService
import com.soy.system.service.ISysRoleService
import com.soy.system.service.ISysUserService
import io.vertx.core.eventbus.EventBus
import jakarta.validation.Valid
import jakarta.ws.rs.BeanParam
import jakarta.ws.rs.DELETE
import jakarta.ws.rs.GET
import jakarta.ws.rs.POST
import jakarta.ws.rs.PUT
import jakarta.ws.rs.Path
import jakarta.ws.rs.PathParam
import jakarta.ws.rs.Produces
import jakarta.ws.rs.QueryParam
import jakarta.ws.rs.core.MediaType
import jakarta.ws.rs.core.Response

/**
 * 角色信息
 */
@Path("/system/role")
@Produces(MediaType.APPLICATION_JSON)
class SysRoleResource(
    private val roleService: ISysRoleService,
    private val userService: ISysUserService,
    private val deptService: ISysDeptService,
    private val eventBus: EventBus,
) {

    /**
     * 分页查询角色列表。
     */
    @SaCheckPermission("system:role:list")
    @GET
    @Path("/list")
    fun list(
        @QueryParam("roleId") roleId: Long?,
        @QueryParam("roleName") roleName: String?,
        @QueryParam("roleKey") roleKey: String?,
        @QueryParam("status") status: String?,
        @QueryParam("beginTime") beginTime: String?,
        @QueryParam("endTime") endTime: String?,
        @BeanParam pageQuery: PageQuery,
    ): R<PageResult<SysRoleVo>> {
        val role = SysRoleBo(
            roleId = roleId,
            roleName = roleName,
            roleKey = roleKey,
            status = status,
            beginTime = beginTime,
            endTime = endTime,
        )
        return R.ok(roleService.selectPageRoleList(role, pageQuery))
    }

    /**
     * 导出角色信息列表。
     */
    @Log(title = "角色管理", businessType = BusinessType.EXPORT)
    @SaCheckPermission("system:role:export")
    @POST
    @Path("/export")
    fun export(
        @QueryParam("roleId") roleId: Long?,
        @QueryParam("roleName") roleName: String?,
        @QueryParam("roleKey") roleKey: String?,
        @QueryParam("status") status: String?,
        @QueryParam("beginTime") beginTime: String?,
        @QueryParam("endTime") endTime: String?,
    ): Response {
        val role = SysRoleBo(
            roleId = roleId,
            roleName = roleName,
            roleKey = roleKey,
            status = status,
            beginTime = beginTime,
            endTime = endTime,
        )
        val list: List<SysRoleVo> = roleService.selectRoleList(role)
        return ExcelBuilder.of(list, SysRoleVo::class.java).sheetName("角色数据").toResponse()
    }

    /**
     * 根据角色编号获取详细信息
     */
    @SaCheckPermission("system:role:query")
    @GET
    @Path(value = "/{roleId}")
    fun getInfo(@PathParam("roleId") roleId: Long): R<SysRoleVo?> {
        roleService.checkRoleDataScope(roleId)
        return R.ok(roleService.selectRoleById(roleId))
    }

    /**
     * 新增角色。
     */
    @SaCheckPermission("system:role:add")
    @Log(title = "角色管理", businessType = BusinessType.INSERT)
    @RepeatSubmit
    @POST
    fun add(@Valid role: SysRoleBo): R<Void> {
        roleService.checkRoleAllowed(role)
        if (!roleService.checkRoleNameUnique(role)) {
            return R.fail("新增角色'" + role.roleName + "'失败，角色名称已存在")
        } else if (!roleService.checkRoleKeyUnique(role)) {
            return R.fail("新增角色'" + role.roleName + "'失败，角色权限已存在")
        }
        return toAjax(roleService.insertRole(role))
    }

    /**
     * 修改角色基础信息（不包含菜单权限、数据权限）。
     */
    @SaCheckPermission("system:role:edit")
    @Log(title = "角色管理", businessType = BusinessType.UPDATE)
    @RepeatSubmit
    @PUT
    fun edit(@Valid role: SysRoleBo): R<Void> {
        roleService.checkRoleAllowed(role)
        roleService.checkRoleDataScope(role.roleId!!)
        if (!roleService.checkRoleNameUnique(role)) {
            return R.fail("修改角色'" + role.roleName + "'失败，角色名称已存在")
        } else if (!roleService.checkRoleKeyUnique(role)) {
            return R.fail("修改角色'" + role.roleName + "'失败，角色权限已存在")
        }

        if (roleService.updateRoleBaseInfo(role) > 0) {
            eventBus.publish("cleanOnlineUser", OnlineUserCleanEvent.byRole(role.roleId))
            return R.ok()
        }
        return R.fail("修改角色'" + role.roleName + "'失败，请联系管理员")
    }

    /**
     * 修改角色权限信息（菜单权限 + 数据权限）。
     */
    @SaCheckPermission("system:role:edit")
    @Log(title = "角色管理", businessType = BusinessType.UPDATE)
    @RepeatSubmit
    @PUT
    @Path("/permission")
    fun editPermission(role: SysRoleBo): R<Void> {
        roleService.checkRoleAllowed(role)
        roleService.checkRoleDataScope(role.roleId!!)
        if (roleService.updateRolePermission(role) > 0) {
            eventBus.publish("cleanOnlineUser", OnlineUserCleanEvent.byRole(role.roleId))
            return R.ok()
        }
        return R.fail("修改角色'" + role.roleName + "'权限失败，请联系管理员")
    }

    /**
     * 修改角色状态。
     */
    @SaCheckPermission("system:role:edit")
    @Log(title = "角色管理", businessType = BusinessType.UPDATE)
    @RepeatSubmit
    @PUT
    @Path("/changeStatus")
    fun changeStatus(role: SysRoleBo): R<Void> {
        roleService.checkRoleAllowed(role)
        roleService.checkRoleDataScope(role.roleId!!)
        if (roleService.updateRoleStatus(role.roleId!!, role.status!!) > 0) {
            eventBus.publish("cleanOnlineUser", OnlineUserCleanEvent.byRole(role.roleId))
            return R.ok()
        }
        return R.fail("修改角色'" + role.roleName + "'状态失败，请联系管理员")
    }

    /**
     * 删除角色
     */
    @SaCheckPermission("system:role:remove")
    @Log(title = "角色管理", businessType = BusinessType.DELETE)
    @DELETE
    @Path("/{roleIds}")
    fun remove(@PathParam("roleIds") roleIds: String): R<Void> {
        return toAjax(roleService.deleteRoleByIds(roleIds.split(",").map { it.trim().toLong() }))
    }

    /**
     * 获取角色选择框列表
     */
    @SaCheckPermission("system:role:query")
    @GET
    @Path("/optionselect")
    fun optionselect(@QueryParam("roleIds") roleIds: String?): R<List<SysRoleVo>> {
        val ids = roleIds?.split(",")?.map { it.trim().toLong() } ?: emptyList()
        return R.ok(roleService.selectRoleByIds(ids))
    }

    /**
     * 查询已分配用户角色列表。
     */
    @SaCheckPermission("system:role:list")
    @GET
    @Path("/authUser/allocatedList")
    fun allocatedList(
        @QueryParam("roleId") roleId: Long,
        @QueryParam("userName") userName: String?,
        @QueryParam("status") status: String?,
        @QueryParam("phoneNumber") phoneNumber: String?,
        @BeanParam pageQuery: PageQuery,
    ): R<PageResult<SysUserVo>> {
        val user = SysUserBo(roleId = roleId, userName = userName, status = status, phoneNumber = phoneNumber)
        return R.ok(userService.selectAllocatedList(user, pageQuery))
    }

    /**
     * 查询未分配用户角色列表。
     */
    @SaCheckPermission("system:role:list")
    @GET
    @Path("/authUser/unallocatedList")
    fun unallocatedList(
        @QueryParam("roleId") roleId: Long,
        @QueryParam("userName") userName: String?,
        @QueryParam("status") status: String?,
        @QueryParam("phoneNumber") phoneNumber: String?,
        @BeanParam pageQuery: PageQuery,
    ): R<PageResult<SysUserVo>> {
        val user = SysUserBo(roleId = roleId, userName = userName, status = status, phoneNumber = phoneNumber)
        return R.ok(userService.selectUnallocatedList(user, pageQuery))
    }

    /**
     * 取消授权用户。
     */
    @SaCheckPermission("system:role:edit")
    @Log(title = "角色管理", businessType = BusinessType.GRANT)
    @RepeatSubmit
    @PUT
    @Path("/authUser/cancel")
    fun cancelAuthUser(userRole: SysUserRole): R<Void> {
        return toAjax(roleService.deleteAuthUser(userRole))
    }

    /**
     * 批量取消授权用户
     */
    @SaCheckPermission("system:role:edit")
    @Log(title = "角色管理", businessType = BusinessType.GRANT)
    @RepeatSubmit
    @PUT
    @Path("/authUser/cancelAll")
    fun cancelAuthUserAll(
        @QueryParam("roleId") roleId: Long,
        @QueryParam("userIds") userIds: String,
    ): R<Void> {
        val ids = userIds.split(",").map { it.trim().toLong() }
        return toAjax(roleService.deleteAuthUsers(roleId, ids))
    }

    /**
     * 批量选择用户授权
     */
    @SaCheckPermission("system:role:edit")
    @Log(title = "角色管理", businessType = BusinessType.GRANT)
    @RepeatSubmit
    @PUT
    @Path("/authUser/selectAll")
    fun selectAuthUserAll(
        @QueryParam("roleId") roleId: Long,
        @QueryParam("userIds") userIds: String,
    ): R<Void> {
        roleService.checkRoleDataScope(roleId)
        val ids = userIds.split(",").map { it.trim().toLong() }
        return toAjax(roleService.insertAuthUsers(roleId, ids))
    }

    /**
     * 获取对应角色部门树列表
     */
    @SaCheckPermission("system:role:list")
    @GET
    @Path(value = "/deptTree/{roleId}")
    fun roleDeptTreeselect(@PathParam("roleId") roleId: Long): R<DeptTreeSelectVo> {
        val selectVo = DeptTreeSelectVo(
            deptService.selectDeptListByRoleId(roleId),
            deptService.selectDeptTreeList(SysDeptBo())
        )
        return R.ok(selectVo)
    }

    private fun toAjax(rows: Int): R<Void> = if (rows > 0) R.ok<Void>() else R.fail<Void>("操作失败")

    /**
     * 角色部门列表树信息
     */
    @JvmRecord
    data class DeptTreeSelectVo(val checkedKeys: List<Long>, val depts: List<Tree<Long>>)
}
