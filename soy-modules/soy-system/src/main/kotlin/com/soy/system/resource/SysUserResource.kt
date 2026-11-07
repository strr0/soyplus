package com.soy.system.resource

import cn.dev33.satoken.annotation.SaCheckLogin
import com.soy.common.core.domain.R
import com.soy.common.satoken.utils.LoginHelper
import com.soy.system.api.model.LoginUser
import com.soy.system.domain.vo.UserInfoVo
import com.soy.system.service.ISysUserService
import jakarta.ws.rs.GET
import jakarta.ws.rs.Path
import jakarta.ws.rs.Produces
import jakarta.ws.rs.core.MediaType

/**
 * 用户信息（对齐 RuoYi SysUserController 的 getInfo 部分）。
 */
@Path("/system/user")
@Produces(MediaType.APPLICATION_JSON)
class SysUserResource(
    private val userService: ISysUserService,
) {

    /**
     * 获取当前登录用户信息、角色与权限集合。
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
}