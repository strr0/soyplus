package com.soy.system.resource

import cn.dev33.satoken.annotation.SaCheckLogin
import cn.dev33.satoken.annotation.SaCheckPermission
import cn.hutool.core.lang.tree.Tree
import com.soy.common.core.constant.SystemConstants
import com.soy.common.core.domain.PageResult
import com.soy.common.core.domain.R
import com.soy.common.excel.utils.ExcelBuilder
import com.soy.common.log.annotation.Log
import com.soy.common.log.enums.BusinessType
import com.soy.common.mybatis.core.page.PageQuery
import com.soy.common.redis.annotation.RepeatSubmit
import com.soy.system.domain.bo.SysDeptBo
import com.soy.system.domain.bo.SysPostBo
import com.soy.system.domain.vo.SysPostVo
import com.soy.system.service.ISysDeptService
import com.soy.system.service.ISysPostService
import jakarta.validation.Valid
import jakarta.ws.rs.*
import jakarta.ws.rs.core.MediaType
import jakarta.ws.rs.core.Response

/**
 * 岗位信息操作处理
 */
@SaCheckLogin
@Path("/system/post")
@Produces(MediaType.APPLICATION_JSON)
class SysPostResource(
    private val postService: ISysPostService,
    private val deptService: ISysDeptService,
) {

    /**
     * 分页查询岗位列表。
     */
    @SaCheckPermission("system:post:list")
    @GET
    @Path("/list")
    fun list(
        @QueryParam("deptId") deptId: Long?,
        @QueryParam("belongDeptId") belongDeptId: Long?,
        @QueryParam("postCode") postCode: String?,
        @QueryParam("postName") postName: String?,
        @QueryParam("postCategory") postCategory: String?,
        @QueryParam("status") status: String?,
        @QueryParam("beginTime") beginTime: String?,
        @QueryParam("endTime") endTime: String?,
        @BeanParam pageQuery: PageQuery,
    ): R<PageResult<SysPostVo>> {
        val post = SysPostBo(
            deptId = deptId,
            belongDeptId = belongDeptId,
            postCode = postCode,
            postName = postName,
            postCategory = postCategory,
            status = status,
            beginTime = beginTime,
            endTime = endTime,
        )
        return R.ok(postService.selectPagePostList(post, pageQuery))
    }

    /**
     * 导出岗位列表。
     */
    @Log(title = "岗位管理", businessType = BusinessType.EXPORT)
    @SaCheckPermission("system:post:export")
    @POST
    @Path("/export")
    fun export(
        @QueryParam("deptId") deptId: Long?,
        @QueryParam("belongDeptId") belongDeptId: Long?,
        @QueryParam("postCode") postCode: String?,
        @QueryParam("postName") postName: String?,
        @QueryParam("postCategory") postCategory: String?,
        @QueryParam("status") status: String?,
        @QueryParam("beginTime") beginTime: String?,
        @QueryParam("endTime") endTime: String?,
    ): Response {
        val post = SysPostBo(
            deptId = deptId,
            belongDeptId = belongDeptId,
            postCode = postCode,
            postName = postName,
            postCategory = postCategory,
            status = status,
            beginTime = beginTime,
            endTime = endTime,
        )
        val list: List<SysPostVo> = postService.selectPostList(post)
        return ExcelBuilder.of(list, SysPostVo::class.java).sheetName("岗位数据").toResponse()
    }

    /**
     * 根据岗位编号获取详细信息
     */
    @SaCheckPermission("system:post:query")
    @GET
    @Path("/{postId}")
    fun getInfo(@PathParam("postId") postId: Long): R<SysPostVo> {
        val vo = postService.selectPostById(postId)
        return R.ok<SysPostVo>().apply { data = vo }
    }

    /**
     * 新增岗位。
     */
    @SaCheckPermission("system:post:add")
    @Log(title = "岗位管理", businessType = BusinessType.INSERT)
    @RepeatSubmit
    @POST
    fun add(@Valid post: SysPostBo): R<Void> {
        if (!postService.checkPostNameUnique(post)) {
            return R.fail<Void>("新增岗位'${post.postName}'失败，岗位名称已存在")
        } else if (!postService.checkPostCodeUnique(post)) {
            return R.fail<Void>("新增岗位'${post.postName}'失败，岗位编码已存在")
        }
        return toAjax(postService.insertPost(post))
    }

    /**
     * 修改岗位。
     */
    @SaCheckPermission("system:post:edit")
    @Log(title = "岗位管理", businessType = BusinessType.UPDATE)
    @RepeatSubmit
    @PUT
    fun edit(@Valid post: SysPostBo): R<Void> {
        if (!postService.checkPostNameUnique(post)) {
            return R.fail<Void>("修改岗位'${post.postName}'失败，岗位名称已存在")
        } else if (!postService.checkPostCodeUnique(post)) {
            return R.fail<Void>("修改岗位'${post.postName}'失败，岗位编码已存在")
        } else if (SystemConstants.DISABLE == post.status && post.postId != null &&
            postService.countUserPostById(post.postId!!) > 0
        ) {
            return R.fail<Void>("该岗位下存在已分配用户，不能禁用!")
        }
        return toAjax(postService.updatePost(post))
    }

    /**
     * 删除岗位
     */
    @SaCheckPermission("system:post:remove")
    @Log(title = "岗位管理", businessType = BusinessType.DELETE)
    @DELETE
    @Path("/{postIds}")
    fun remove(@PathParam("postIds") postIds: String): R<Void> =
        toAjax(postService.deletePostByIds(postIds.split(",").map { it.trim().toLong() }))

    /**
     * 获取岗位选择框列表
     */
    @SaCheckPermission("system:post:query")
    @GET
    @Path("/optionselect")
    fun optionselect(
        @QueryParam("postIds") postIds: String?,
        @QueryParam("deptId") deptId: Long?,
    ): R<List<SysPostVo>> {
        val list = if (deptId != null) {
            postService.selectPostList(SysPostBo(deptId = deptId))
        } else if (postIds != null) {
            postService.selectPostByIds(postIds.split(",").map { it.trim().toLong() })
        } else {
            emptyList()
        }
        return R.ok(list)
    }

    /**
     * 获取岗位筛选用的部门树。
     */
    @SaCheckPermission("system:post:list")
    @GET
    @Path("/deptTree")
    fun deptTree(
        @QueryParam("deptName") deptName: String?,
        @QueryParam("deptCategory") deptCategory: String?,
        @QueryParam("status") status: String?,
    ): R<List<Tree<Long>>> {
        val query = SysDeptBo(deptName = deptName, deptCategory = deptCategory, status = status)
        return R.ok(deptService.selectDeptTreeList(query))
    }

    private fun toAjax(rows: Int): R<Void> = if (rows > 0) R.ok<Void>() else R.fail<Void>("操作失败")
}