package com.soy.system.resource

import cn.dev33.satoken.annotation.SaCheckLogin
import cn.dev33.satoken.annotation.SaCheckPermission
import com.soy.common.core.constant.SystemConstants
import com.soy.common.core.domain.R
import com.soy.common.log.annotation.Log
import com.soy.common.log.enums.BusinessType
import com.soy.common.redis.annotation.RepeatSubmit
import com.soy.system.domain.bo.SysDeptBo
import com.soy.system.domain.vo.SysDeptVo
import com.soy.system.service.ISysDeptService
import com.soy.system.service.ISysPostService
import jakarta.validation.Valid
import jakarta.ws.rs.DELETE
import jakarta.ws.rs.GET
import jakarta.ws.rs.POST
import jakarta.ws.rs.PUT
import jakarta.ws.rs.Path
import jakarta.ws.rs.PathParam
import jakarta.ws.rs.Produces
import jakarta.ws.rs.QueryParam
import jakarta.ws.rs.core.MediaType

/**
 * 部门信息
 */
@SaCheckLogin
@Path("/system/dept")
@Produces(MediaType.APPLICATION_JSON)
class SysDeptResource(
    private val deptService: ISysDeptService,
    private val postService: ISysPostService,
) {

    /**
     * 查询部门列表。
     */
    @SaCheckPermission("system:dept:list")
    @GET
    @Path("/list")
    fun list(
        @QueryParam("deptId") deptId: Long?,
        @QueryParam("parentId") parentId: Long?,
        @QueryParam("deptName") deptName: String?,
        @QueryParam("deptCategory") deptCategory: String?,
        @QueryParam("status") status: String?,
        @QueryParam("belongDeptId") belongDeptId: Long?,
        @QueryParam("beginTime") beginTime: String?,
        @QueryParam("endTime") endTime: String?,
    ): R<List<SysDeptVo>> {
        val bo = SysDeptBo(
            deptId = deptId,
            parentId = parentId,
            deptName = deptName,
            deptCategory = deptCategory,
            status = status,
            belongDeptId = belongDeptId,
            beginTime = beginTime,
            endTime = endTime,
        )
        return R.ok(deptService.selectDeptList(bo))
    }

    /**
     * 查询部门列表（排除节点）
     */
    @SaCheckPermission("system:dept:list")
    @GET
    @Path("/list/exclude/{deptId}")
    fun excludeChild(@PathParam("deptId") deptId: Long): R<List<SysDeptVo>> {
        val depts = deptService.selectDeptList(SysDeptBo()).toMutableList()
        depts.removeAll {
            it.deptId == deptId || (it.ancestors?.split(",") ?: emptyList()).contains(deptId.toString())
        }
        return R.ok(depts)
    }

    /**
     * 根据部门编号获取详细信息
     */
    @SaCheckPermission("system:dept:query")
    @GET
    @Path("/{deptId}")
    fun getInfo(@PathParam("deptId") deptId: Long): R<SysDeptVo> {
        deptService.checkDeptDataScope(deptId)
        return R.ok<SysDeptVo>().apply { data = deptService.selectDeptById(deptId) }
    }

    /**
     * 新增部门。
     */
    @SaCheckPermission("system:dept:add")
    @Log(title = "部门管理", businessType = BusinessType.INSERT)
    @RepeatSubmit
    @POST
    fun add(@Valid dept: SysDeptBo): R<Void> {
        if (!deptService.checkDeptNameUnique(dept)) {
            return R.fail<Void>("新增部门'${dept.deptName}'失败，部门名称已存在")
        }
        return toAjax(deptService.insertDept(dept))
    }

    /**
     * 修改部门。
     */
    @SaCheckPermission("system:dept:edit")
    @Log(title = "部门管理", businessType = BusinessType.UPDATE)
    @RepeatSubmit
    @PUT
    fun edit(@Valid dept: SysDeptBo): R<Void> {
        val deptId = dept.deptId
        deptService.checkDeptDataScope(deptId)
        if (!deptService.checkDeptNameUnique(dept)) {
            return R.fail<Void>("修改部门'${dept.deptName}'失败，部门名称已存在")
        } else if (dept.parentId == deptId) {
            return R.fail<Void>("修改部门'${dept.deptName}'失败，上级部门不能是自己")
        } else if (SystemConstants.DISABLE == dept.status && deptId != null) {
            if (deptService.selectNormalChildrenDeptById(deptId) > 0) {
                return R.fail<Void>("该部门包含未停用的子部门!")
            } else if (deptService.checkDeptExistUser(deptId)) {
                return R.fail<Void>("该部门下存在已分配用户，不能禁用!")
            }
        }
        return toAjax(deptService.updateDept(dept))
    }

    /**
     * 删除部门
     */
    @SaCheckPermission("system:dept:remove")
    @Log(title = "部门管理", businessType = BusinessType.DELETE)
    @DELETE
    @Path("/{deptId}")
    fun remove(@PathParam("deptId") deptId: Long): R<Void> {
        if (SystemConstants.DEFAULT_DEPT_ID == deptId) {
            return R.warn<Void>("默认部门,不允许删除")
        }
        if (deptService.hasChildByDeptId(deptId)) {
            return R.warn<Void>("存在下级部门,不允许删除")
        }
        if (deptService.checkDeptExistUser(deptId)) {
            return R.warn<Void>("部门存在用户,不允许删除")
        }
        if (postService.countPostByDeptId(deptId) > 0) {
            return R.warn<Void>("部门存在岗位,不允许删除")
        }
        deptService.checkDeptDataScope(deptId)
        return toAjax(deptService.deleteDeptById(deptId))
    }

    /**
     * 获取部门选择框列表
     */
    @SaCheckPermission("system:dept:query")
    @GET
    @Path("/optionselect")
    fun optionselect(@QueryParam("deptIds") deptIds: String?): R<List<SysDeptVo>> {
        val ids = deptIds?.split(",")?.map { it.trim().toLong() } ?: emptyList()
        return R.ok(deptService.selectDeptByIds(ids))
    }

    private fun toAjax(rows: Int): R<Void> = if (rows > 0) R.ok<Void>() else R.fail<Void>("操作失败")
}