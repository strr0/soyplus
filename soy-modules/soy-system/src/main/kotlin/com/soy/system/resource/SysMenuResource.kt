package com.soy.system.resource

import cn.dev33.satoken.annotation.SaCheckLogin
import com.soy.common.core.domain.R
import com.soy.common.satoken.utils.LoginHelper
import com.soy.system.domain.vo.RouterVo
import com.soy.system.service.ISysMenuService
import jakarta.ws.rs.GET
import jakarta.ws.rs.Path
import jakarta.ws.rs.Produces
import jakarta.ws.rs.core.MediaType

/**
 * 菜单信息（对齐 RuoYi SysMenuController 的路由查询部分）。
 */
@Path("/system/menu")
@Produces(MediaType.APPLICATION_JSON)
class SysMenuResource(
    private val menuService: ISysMenuService,
) {

    /**
     * 获取当前登录用户的路由菜单。
     */
    @SaCheckLogin
    @GET
    @Path("/getRouters")
    fun getRouters(): R<List<RouterVo>> {
        val menus = menuService.selectMenuTreeByUserId(LoginHelper.getUserId()!!)
        return R.ok(menuService.buildMenus(menus))
    }
}