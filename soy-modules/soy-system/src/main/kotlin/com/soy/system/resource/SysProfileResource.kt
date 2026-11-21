package com.soy.system.resource

import cn.dev33.satoken.annotation.SaCheckLogin
import cn.hutool.crypto.digest.BCrypt
import com.fasterxml.jackson.databind.ObjectMapper
import com.soy.common.core.domain.R
import com.soy.common.core.utils.StringUtils
import com.soy.common.log.annotation.Log
import com.soy.common.log.enums.BusinessType
import com.soy.common.redis.annotation.RepeatSubmit
import com.soy.common.satoken.utils.LoginHelper
import com.soy.common.web.encrypt.ApiEncrypt
import com.soy.system.domain.bo.SysUserBo
import com.soy.system.domain.bo.SysUserProfileBo
import com.soy.system.domain.vo.ProfileUserVo
import com.soy.system.service.ISysUserService
import jakarta.validation.ConstraintViolationException
import jakarta.validation.Valid
import jakarta.validation.Validator
import jakarta.validation.constraints.NotBlank
import jakarta.ws.rs.GET
import jakarta.ws.rs.PUT
import jakarta.ws.rs.Path
import jakarta.ws.rs.Produces
import jakarta.ws.rs.core.MediaType

/**
 * 个人信息 业务处理
 */
@SaCheckLogin
@Path("/system/user/profile")
@Produces(MediaType.APPLICATION_JSON)
class SysProfileResource(
    private val userService: ISysUserService,
    private val objectMapper: ObjectMapper,
    private val validator: Validator,
) {

    /**
     * 获取当前登录用户的个人中心信息。
     */
    @GET
    fun profile(): R<ProfileVo> {
        val userId = LoginHelper.getUserId()!!
        val user = userService.selectUserById(userId)
            ?: return R.fail<ProfileVo>("没有权限访问用户数据!")
        val roleGroup = userService.selectUserRoleGroup(userId)
        val postGroup = userService.selectUserPostGroup(userId)
        val profileUser = objectMapper.convertValue(user, ProfileUserVo::class.java)
        return R.ok(ProfileVo(profileUser, roleGroup, postGroup))
    }

    /**
     * 修改当前登录用户的个人资料。
     */
    @RepeatSubmit
    @Log(title = "个人信息", businessType = BusinessType.UPDATE)
    @PUT
    fun updateProfile(@Valid profile: SysUserProfileBo): R<Void> {
        val userId = LoginHelper.getUserId()!!
        val username = LoginHelper.getUsername()
        val user = SysUserBo(
            userId = userId,
            nickName = profile.nickName,
            email = profile.email,
            phoneNumber = profile.phoneNumber,
            gender = profile.gender,
            avatar = profile.avatar,
        )
        if (StringUtils.isNotEmpty(user.phoneNumber) && !userService.checkPhoneUnique(user)) {
            return R.fail<Void>("修改用户'$username'失败，手机号码已存在")
        }
        if (StringUtils.isNotEmpty(user.email) && !userService.checkEmailUnique(user)) {
            return R.fail<Void>("修改用户'$username'失败，邮箱账号已存在")
        }
        val rows = userService.updateUserProfile(user)
        return if (rows > 0) R.ok<Void>() else R.fail<Void>("修改个人信息异常，请联系管理员")
    }

    /**
     * 重置密码
     */
    @RepeatSubmit
    @ApiEncrypt
    @Log(title = "个人信息", businessType = BusinessType.UPDATE)
    @PUT
    @Path("/updatePwd")
    fun updatePwd(@Valid bo: SysUserPasswordBo): R<Void> {
        val userId = LoginHelper.getUserId()!!
        val user = userService.selectUserById(userId)
            ?: return R.fail<Void>("没有权限访问用户数据!")
        val password = user.password
        if (!BCrypt.checkpw(bo.oldPassword, password)) {
            return R.fail<Void>("修改密码失败，旧密码错误")
        }
        if (BCrypt.checkpw(bo.newPassword, password)) {
            return R.fail<Void>("新密码不能与旧密码相同")
        }
        val rows = userService.resetUserPwd(userId, BCrypt.hashpw(bo.newPassword))
        return if (rows > 0) R.ok<Void>() else R.fail<Void>("修改密码异常，请联系管理员")
    }

    /**
     * 用户个人信息
     */
    data class ProfileVo(
        val user: ProfileUserVo?,
        val roleGroup: String?,
        val postGroup: String?,
    )

    /**
     * 用户密码修改
     */
    class SysUserPasswordBo(
        @field:NotBlank(message = "旧密码不能为空")
        var oldPassword: String? = null,
        @field:NotBlank(message = "新密码不能为空")
        var newPassword: String? = null,
    )
}