package com.soy.system.resource

import cn.dev33.satoken.annotation.SaCheckLogin
import cn.dev33.satoken.annotation.SaCheckPermission
import cn.hutool.core.convert.Convert
import cn.hutool.core.lang.tree.Tree
import cn.hutool.core.util.ObjectUtil
import cn.hutool.crypto.digest.BCrypt
import com.soy.common.core.constant.CacheNames
import com.soy.common.core.constant.SystemConstants
import com.soy.common.core.domain.PageResult
import com.soy.common.core.domain.R
import com.soy.common.core.utils.StringUtils
import com.soy.common.excel.core.ExcelResult
import com.soy.common.excel.utils.ExcelBuilder
import com.soy.common.log.annotation.Log
import com.soy.common.log.enums.BusinessType
import com.soy.common.mybatis.core.page.PageQuery
import com.soy.common.redis.annotation.RepeatSubmit
import com.soy.common.redis.utils.RedisUtils
import com.soy.common.satoken.utils.LoginHelper
import com.soy.common.web.encrypt.ApiEncrypt
import java.io.InputStream
import com.soy.system.api.model.LoginUser
import com.soy.system.domain.bo.SysDeptBo
import com.soy.system.domain.bo.SysPostBo
import com.soy.system.domain.bo.SysRoleBo
import com.soy.system.domain.bo.SysUserBo
import com.soy.system.domain.vo.*
import com.soy.system.listener.SysUserImportListener
import com.soy.system.service.ISysDeptService
import com.soy.system.service.ISysPostService
import com.soy.system.service.ISysRoleService
import com.soy.system.service.ISysUserService
import jakarta.validation.Valid
import jakarta.validation.constraints.NotNull
import jakarta.ws.rs.*
import org.jboss.resteasy.reactive.RestForm
import jakarta.ws.rs.core.MediaType
import jakarta.ws.rs.core.Response

/**
 * 用户信息
 */
@Path("/system/user")
@Produces(MediaType.APPLICATION_JSON)
class SysUserResource(
    private val userService: ISysUserService,
    private val roleService: ISysRoleService,
    private val postService: ISysPostService,
    private val deptService: ISysDeptService,
) {

    /**
     * 分页查询用户列表。
     */
    @SaCheckPermission("system:user:list")
    @GET
    @Path("/list")
    fun list(
        @QueryParam("userId") userId: Long?,
        @QueryParam("userIds") userIds: String?,
        @QueryParam("excludeUserIds") excludeUserIds: String?,
        @QueryParam("userName") userName: String?,
        @QueryParam("nickName") nickName: String?,
        @QueryParam("status") status: String?,
        @QueryParam("phoneNumber") phoneNumber: String?,
        @QueryParam("beginTime") beginTime: String?,
        @QueryParam("endTime") endTime: String?,
        @QueryParam("deptId") deptId: Long?,
        @BeanParam pageQuery: PageQuery,
    ): R<PageResult<SysUserVo>> {
        val user = SysUserBo(
            userId = userId,
            userIds = userIds,
            excludeUserIds = excludeUserIds,
            userName = userName,
            nickName = nickName,
            status = status,
            phoneNumber = phoneNumber,
            beginTime = beginTime,
            endTime = endTime,
            deptId = deptId,
        )
        return R.ok(userService.selectPageUserList(user, pageQuery))
    }

    /**
     * 导出符合条件的用户列表。
     */
    @Log(title = "用户管理", businessType = BusinessType.EXPORT)
    @SaCheckPermission("system:user:export")
    @POST
    @Path("/export")
    fun export(
        @QueryParam("userName") userName: String?,
        @QueryParam("nickName") nickName: String?,
        @QueryParam("status") status: String?,
        @QueryParam("phoneNumber") phoneNumber: String?,
        @QueryParam("beginTime") beginTime: String?,
        @QueryParam("endTime") endTime: String?,
        @QueryParam("deptId") deptId: Long?,
    ): Response {
        val user = SysUserBo(
            userName = userName,
            nickName = nickName,
            status = status,
            phoneNumber = phoneNumber,
            beginTime = beginTime,
            endTime = endTime,
            deptId = deptId,
        )
        val list: List<SysUserExportVo> = userService.selectUserExportList(user)
        return ExcelBuilder.of(list, SysUserExportVo::class.java).sheetName("用户数据").toResponse()
    }

    /**
     * 导入数据
     */
    @Log(title = "用户管理", businessType = BusinessType.IMPORT)
    @SaCheckPermission("system:user:import")
    @POST
    @Path("/importData")
    @Consumes(MediaType.MULTIPART_FORM_DATA)
    @Throws(Exception::class)
    fun importData(
        @RestForm("file") file: InputStream,
        @QueryParam("updateSupport") updateSupport: Boolean,
    ): R<Void> {
        file.use {
            val result: ExcelResult<SysUserImportVo> =
                ExcelBuilder.read(file, SysUserImportVo::class.java)
                    .listener(SysUserImportListener(updateSupport))
                    .doRead()
            return R.ok(result.analysis)
        }
    }

    /**
     * 导出用户导入模板。
     */
    @POST
    @Path("/importTemplate")
    fun importTemplate(): Response {
        return ExcelBuilder.of(listOf(), SysUserImportVo::class.java).sheetName("用户数据").toResponse()
    }

    /**
     * 获取用户信息
     */
    @SaCheckLogin
    @GET
    @Path("/getInfo")
    fun getInfo(): R<UserInfoVo> {
        val loginUser = LoginHelper.getLoginUser<LoginUser>()!!
        val user = userService.selectUserById(loginUser.userId!!)
            ?: return R.fail<UserInfoVo>("没有权限访问用户数据!")
        return R.ok(UserInfoVo(user = user, permissions = loginUser.menuPermission, roles = loginUser.rolePermission))
    }

    /**
     * 根据用户编号获取详细信息
     *
     * @param userId 用户ID
     * @return 用户详情、角色与岗位信息
     */
    @SaCheckPermission("system:user:query")
    @GET
    @Path("/")
    fun getCreateInfo(): R<SysUserInfoVo> = R.ok(buildUserInfo(null))

    @SaCheckPermission("system:user:query")
    @GET
    @Path("/{userId}")
    fun getInfo(@PathParam("userId") userId: Long): R<SysUserInfoVo> = R.ok(buildUserInfo(userId))

    private fun buildUserInfo(userId: Long?): SysUserInfoVo {
        val userInfoVo = SysUserInfoVo()
        if (userId != null) {
            userService.checkUserDataScope(userId)
            val sysUser = userService.selectUserById(userId)
            userInfoVo.user = sysUser
            userInfoVo.roleIds = roleService.selectRoleListByUserId(userId)
            val deptId = sysUser?.deptId
            if (deptId != null) {
                val postBo = SysPostBo(deptId = deptId)
                userInfoVo.posts = postService.selectPostList(postBo)
                userInfoVo.postIds = postService.selectPostListByUserId(userId)
            }
        }
        val roleBo: SysRoleBo = SysRoleBo()
        roleBo.status = SystemConstants.NORMAL
        val roles: List<SysRoleVo> = roleService.selectRoleList(roleBo)
        userInfoVo.roles = if (LoginHelper.isSuperAdmin(userId)) roles else roles.filter { r: SysRoleVo -> !r.isSuperAdmin() }
        return userInfoVo
    }

    /**
     * 新增用户。
     */
    @SaCheckPermission("system:user:add")
    @Log(title = "用户管理", businessType = BusinessType.INSERT)
    @RepeatSubmit
    @POST
    fun add(@Valid user: SysUserBo): R<Void> {
        deptService.checkDeptDataScope(user.deptId)
        if (!userService.checkUserNameUnique(user)) {
            return R.fail("新增用户'" + user.userName + "'失败，登录账号已存在")
        } else if (StringUtils.isNotEmpty(user.phoneNumber) && !userService.checkPhoneUnique(user)) {
            return R.fail("新增用户'" + user.userName + "'失败，手机号码已存在")
        } else if (StringUtils.isNotEmpty(user.email) && !userService.checkEmailUnique(user)) {
            return R.fail("新增用户'" + user.userName + "'失败，邮箱账号已存在")
        }
        user.password = BCrypt.hashpw(user.password)
        return toAjax(userService.insertUser(user))
    }

    /**
     * 修改用户。
     */
    @SaCheckPermission("system:user:edit")
    @Log(title = "用户管理", businessType = BusinessType.UPDATE)
    @RepeatSubmit
    @PUT
    fun edit(@Valid user: SysUserBo): R<Void> {
        userService.checkUserAllowed(user.userId!!)
        userService.checkUserDataScope(user.userId!!)
        deptService.checkDeptDataScope(user.deptId)
        if (!userService.checkUserNameUnique(user)) {
            return R.fail("修改用户'" + user.userName + "'失败，登录账号已存在")
        } else if (StringUtils.isNotEmpty(user.phoneNumber) && !userService.checkPhoneUnique(user)) {
            return R.fail("修改用户'" + user.userName + "'失败，手机号码已存在")
        } else if (StringUtils.isNotEmpty(user.email) && !userService.checkEmailUnique(user)) {
            return R.fail("修改用户'" + user.userName + "'失败，邮箱账号已存在")
        }
        return toAjax(userService.updateUser(user))
    }

    /**
     * 删除用户
     */
    @SaCheckPermission("system:user:remove")
    @Log(title = "用户管理", businessType = BusinessType.DELETE)
    @DELETE
    @Path("/{userIds}")
    fun remove(@PathParam("userIds") userIds: String): R<Void> {
        val ids = StringUtils.splitTo(userIds, Convert::toLong)
        if (LoginHelper.getUserId() in ids) {
            return R.fail("当前用户不能删除")
        }
        return toAjax(userService.deleteUserByIds(ids.toTypedArray()))
    }

    /**
     * 根据用户ID串批量获取用户基础信息
     */
    @SaCheckPermission("system:user:query")
    @GET
    @Path("/optionselect")
    fun optionselect(
        @QueryParam("userIds") userIds: String?,
        @QueryParam("deptId") deptId: Long?,
    ): R<List<SysUserVo>> {
        return R.ok(userService.selectUserByIds(StringUtils.splitTo(userIds, Convert::toLong), deptId))
    }

    /**
     * 重置指定用户密码。
     */
    @ApiEncrypt
    @SaCheckPermission("system:user:resetPwd")
    @Log(title = "用户管理", businessType = BusinessType.UPDATE)
    @RepeatSubmit
    @PUT
    @Path("/resetPwd")
    fun resetPwd(user: SysUserBo): R<Void> {
        userService.checkUserAllowed(user.userId!!)
        userService.checkUserDataScope(user.userId!!)
        user.password = BCrypt.hashpw(user.password)
        return toAjax(userService.resetUserPwd(user.userId!!, user.password!!))
    }

    /**
     * 修改用户状态。
     */
    @SaCheckPermission("system:user:edit")
    @Log(title = "用户管理", businessType = BusinessType.UPDATE)
    @RepeatSubmit
    @PUT
    @Path("/changeStatus")
    fun changeStatus(user: SysUserBo): R<Void> {
        userService.checkUserAllowed(user.userId!!)
        userService.checkUserDataScope(user.userId!!)
        return toAjax(userService.updateUserStatus(user.userId!!, user.status!!))
    }

    /**
     * 解锁用户
     */
    @SaCheckPermission("system:user:edit")
    @Log(title = "用户解锁", businessType = BusinessType.OTHER)
    @RepeatSubmit
    @GET
    @Path("/unlock/{userId}")
    fun unlock(@PathParam("userId") userId: Long): R<Void> {
        userService.checkUserAllowed(userId)
        userService.checkUserDataScope(userId)
        val user = userService.selectUserById(userId)
        if (ObjectUtil.isNull(user)) {
            return R.fail("用户不存在")
        }
        val loginName: String = CacheNames.PWD_ERR_CNT_KEY + user?.userName
        if (RedisUtils.hasKey(loginName)) {
            RedisUtils.deleteObject(loginName)
        }
        return R.ok()
    }

    /**
     * 根据用户编号获取授权角色
     */
    @SaCheckPermission("system:user:query")
    @GET
    @Path("/authRole/{userId}")
    fun authRole(@PathParam("userId") userId: Long?): R<SysUserInfoVo> {
        userService.checkUserDataScope(userId!!)
        val user = userService.selectUserById(userId)
        val roles: List<SysRoleVo> = roleService.selectRolesAuthByUserId(userId)
        val userInfoVo = SysUserInfoVo()
        userInfoVo.user = user
        userInfoVo.roles = if (LoginHelper.isSuperAdmin(userId)) roles else roles.filter { !it.isSuperAdmin() }
        return R.ok(userInfoVo)
    }

    /**
     * 用户授权角色
     */
    @SaCheckPermission("system:user:edit")
    @Log(title = "用户管理", businessType = BusinessType.GRANT)
    @RepeatSubmit
    @PUT
    @Path("/authRole")
    fun insertAuthRole(
        @QueryParam("userId") userId: Long,
        @QueryParam("roleIds") roleIds: String?,
    ): R<Void> {
        userService.checkUserDataScope(userId)
        userService.insertUserAuth(userId, StringUtils.splitTo(roleIds, Convert::toLong).toTypedArray())
        return R.ok()
    }

    /**
     * 获取用户筛选用的部门树。
     */
    @SaCheckPermission("system:user:list")
    @GET
    @Path("/deptTree")
    fun deptTree(
        @QueryParam("deptId") deptId: Long?,
        @QueryParam("parentId") parentId: Long?,
        @QueryParam("deptName") deptName: String?,
        @QueryParam("deptCategory") deptCategory: String?,
        @QueryParam("status") status: String?,
        @QueryParam("belongDeptId") belongDeptId: Long?,
        @QueryParam("beginTime") beginTime: String?,
        @QueryParam("endTime") endTime: String?,
    ): R<List<Tree<Long>>> {
        val dept = SysDeptBo(
            deptId = deptId,
            parentId = parentId,
            deptName = deptName,
            deptCategory = deptCategory,
            status = status,
            belongDeptId = belongDeptId,
            beginTime = beginTime,
            endTime = endTime,
        )
        return R.ok(deptService.selectDeptTreeList(dept))
    }

    /**
     * 获取指定部门下的全部用户信息。
     */
    @SaCheckPermission("system:user:list")
    @GET
    @Path("/list/dept/{deptId}")
    fun listByDept(@PathParam("deptId") @NotNull deptId: Long): R<List<SysUserVo>> {
        return R.ok(userService.selectUserListByDept(deptId))
    }

    private fun toAjax(rows: Int): R<Void> = if (rows > 0) R.ok<Void>() else R.fail<Void>("操作失败")
}