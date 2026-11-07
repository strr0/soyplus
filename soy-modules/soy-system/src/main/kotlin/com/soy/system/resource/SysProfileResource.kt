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
import com.soy.system.domain.bo.SysUserProfileBo
import com.soy.system.domain.vo.ProfileUserVo
import com.soy.system.service.ISysUserService
import jakarta.validation.ConstraintViolationException
import jakarta.validation.Validator
import jakarta.validation.constraints.NotBlank
import jakarta.ws.rs.GET
import jakarta.ws.rs.PUT
import jakarta.ws.rs.Path
import jakarta.ws.rs.Produces
import jakarta.ws.rs.core.MediaType

/**
 * 个人中心（对齐 RuoYi SysProfileController）。
 * 头像上传/OSS、数据权限（DataPermissionHelper）与翻译字段随后续模块补充。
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
     * 获取当前登录用户的个人中心信息（用户信息、角色组、岗位组）。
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
    fun updateProfile(profile: SysUserProfileBo): R<Void> {
        validate(profile)
        val userId = LoginHelper.getUserId()!!
        val username = LoginHelper.getUsername()
        if (StringUtils.isNotEmpty(profile.phoneNumber) && !userService.checkPhoneUnique(userId, profile.phoneNumber)) {
            return R.fail<Void>("修改用户'$username'失败，手机号码已存在")
        }
        if (StringUtils.isNotEmpty(profile.email) && !userService.checkEmailUnique(userId, profile.email)) {
            return R.fail<Void>("修改用户'$username'失败，邮箱账号已存在")
        }
        val rows = userService.updateUserProfile(userId, profile)
        return if (rows > 0) R.ok<Void>() else R.fail<Void>("修改个人信息异常，请联系管理员")
    }

    /**
     * 修改当前登录用户的密码。
     */
    @RepeatSubmit
    @ApiEncrypt
    @Log(title = "个人信息", businessType = BusinessType.UPDATE)
    @PUT
    @Path("/updatePwd")
    fun updatePwd(bo: SysUserPasswordBo): R<Void> {
        validate(bo)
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

    private fun validate(target: Any) {
        val violations = validator.validate(target)
        if (violations.isNotEmpty()) {
            throw ConstraintViolationException(violations)
        }
    }

    /**
     * 个人中心信息（对齐 RuoYi ProfileVo record）。
     */
    data class ProfileVo(
        val user: ProfileUserVo?,
        val roleGroup: String?,
        val postGroup: String?,
    )

    /**
     * 密码修改对象（对齐 RuoYi SysUserPasswordBo record）。
     */
    class SysUserPasswordBo(
        @field:NotBlank(message = "旧密码不能为空")
        var oldPassword: String? = null,
        @field:NotBlank(message = "新密码不能为空")
        var newPassword: String? = null,
    )
}