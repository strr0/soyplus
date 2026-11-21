package com.soy.system.resource

import cn.dev33.satoken.annotation.SaCheckLogin
import cn.dev33.satoken.annotation.SaCheckPermission
import cn.dev33.satoken.annotation.SaCheckRole
import cn.dev33.satoken.annotation.SaMode
import cn.hutool.core.lang.tree.Tree
import com.soy.common.core.constant.SystemConstants
import com.soy.common.core.domain.R
import com.soy.common.core.utils.StringUtils
import com.soy.common.log.annotation.Log
import com.soy.common.log.enums.BusinessType
import com.soy.common.redis.annotation.RepeatSubmit
import com.soy.common.satoken.utils.LoginHelper
import com.soy.system.domain.bo.SysMenuBo
import com.soy.system.domain.vo.RouterVo
import com.soy.system.domain.vo.SysMenuVo
import com.soy.system.service.ISysMenuService
import jakarta.validation.Valid
import jakarta.ws.rs.*
import jakarta.ws.rs.core.MediaType

/**
 * 菜单信息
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

    /**
     * 查询菜单列表。
     */
    @SaCheckRole(
        value = [SystemConstants.SUPER_ADMIN_ROLE_KEY
        ], mode = SaMode.OR
    )
    @SaCheckPermission("system:menu:list")
    @GET
    @Path("/list")
    fun list(
        @QueryParam("menuName") menuName: String?,
        @QueryParam("visible") visible: String?,
        @QueryParam("status") status: String?,
        @QueryParam("menuType") menuType: String?,
        @QueryParam("parentId") parentId: Long?,
    ): R<List<SysMenuVo>> {
        val menu = SysMenuBo(
            menuName = menuName,
            visible = visible,
            status = status,
            menuType = menuType,
            parentId = parentId,
        )
        val menus: List<SysMenuVo> = menuService.selectMenuList(menu, LoginHelper.getUserId()!!)
        return R.ok(menus)
    }

    /**
     * 根据菜单编号获取详细信息
     */
    @SaCheckRole(
        value = [SystemConstants.SUPER_ADMIN_ROLE_KEY
        ], mode = SaMode.OR
    )
    @SaCheckPermission("system:menu:query")
    @GET
    @Path(value = "/{menuId}")
    fun getInfo(@PathParam("menuId") menuId: Long?): R<SysMenuVo?> {
        return R.ok(menuService.selectMenuById(menuId!!))
    }

    /**
     * 获取菜单下拉树列表。
     */
    @SaCheckPermission("system:menu:query")
    @GET
    @Path("/treeselect")
    fun treeselect(
        @QueryParam("menuName") menuName: String?,
        @QueryParam("visible") visible: String?,
        @QueryParam("status") status: String?,
        @QueryParam("menuType") menuType: String?,
        @QueryParam("parentId") parentId: Long?,
    ): R<List<Tree<Long>>> {
        val menu = SysMenuBo(
            menuName = menuName,
            visible = visible,
            status = status,
            menuType = menuType,
            parentId = parentId,
        )
        val menus: List<SysMenuVo> = menuService.selectMenuList(menu, LoginHelper.getUserId()!!)
        return R.ok(menuService.buildMenuTreeSelect(menus))
    }

    /**
     * 加载对应角色菜单列表树
     */
    @SaCheckPermission("system:menu:query")
    @GET
    @Path(value = "/roleMenuTreeselect/{roleId}")
    fun roleMenuTreeselect(@PathParam("roleId") roleId: Long?): R<MenuTreeSelectVo> {
        val menus: List<SysMenuVo> = menuService.selectMenuList(LoginHelper.getUserId()!!)
        val selectVo: MenuTreeSelectVo =
            MenuTreeSelectVo(
                menuService.selectMenuListByRoleId(roleId!!),
                menuService.buildMenuTreeSelect(menus)
            )
        return R.ok(selectVo)
    }

    /**
     * 新增菜单。
     */
    @SaCheckRole(SystemConstants.SUPER_ADMIN_ROLE_KEY)
    @SaCheckPermission("system:menu:add")
    @Log(title = "菜单管理", businessType = BusinessType.INSERT)
    @RepeatSubmit
    @POST
    fun add(@Valid menu: SysMenuBo): R<Void> {
        if (!menuService.checkMenuNameUnique(menu)) {
            return R.fail("新增菜单'" + menu.menuName + "'失败，菜单名称已存在")
        } else if (SystemConstants.YES.equals(menu.isFrame) && !StringUtils.ishttp(menu.path)) {
            return R.fail("新增菜单'" + menu.menuName + "'失败，地址必须以http(s)://开头")
        } else if (!menuService.checkRouteConfigUnique(menu)) {
            return R.fail("新增菜单'" + menu.menuName + "'失败，路由名称或地址已存在")
        }
        return toAjax(menuService.insertMenu(menu))
    }

    /**
     * 修改菜单。
     */
    @SaCheckRole(SystemConstants.SUPER_ADMIN_ROLE_KEY)
    @SaCheckPermission("system:menu:edit")
    @Log(title = "菜单管理", businessType = BusinessType.UPDATE)
    @RepeatSubmit
    @PUT
    fun edit(@Valid menu: SysMenuBo): R<Void> {
        if (!menuService.checkMenuNameUnique(menu)) {
            return R.fail("修改菜单'" + menu.menuName + "'失败，菜单名称已存在")
        } else if (SystemConstants.YES.equals(menu.isFrame) && !StringUtils.ishttp(menu.path)) {
            return R.fail("修改菜单'" + menu.menuName + "'失败，地址必须以http(s)://开头")
        } else if (menu.menuId == menu.parentId) {
            return R.fail("修改菜单'" + menu.menuName + "'失败，上级菜单不能选择自己")
        } else if (!menuService.checkRouteConfigUnique(menu)) {
            return R.fail("修改菜单'" + menu.menuName + "'失败，路由名称或地址已存在")
        }
        return toAjax(menuService.updateMenu(menu))
    }

    /**
     * 删除菜单
     */
    @SaCheckRole(SystemConstants.SUPER_ADMIN_ROLE_KEY)
    @SaCheckPermission("system:menu:remove")
    @Log(title = "菜单管理", businessType = BusinessType.DELETE)
    @DELETE
    @Path("/{menuId}")
    fun remove(@PathParam("menuId") menuId: Long?): R<Void> {
        if (menuService.hasChildByMenuId(menuId!!)) {
            return R.warn("存在子菜单,不允许删除")
        }
        if (menuService.checkMenuExistRole(menuId)) {
            return R.warn("菜单已分配,不允许删除")
        }
        return toAjax(menuService.deleteMenuById(menuId))
    }

    /**
     * 批量级联删除菜单
     */
    @SaCheckRole(SystemConstants.SUPER_ADMIN_ROLE_KEY)
    @SaCheckPermission("system:menu:remove")
    @Log(title = "菜单管理", businessType = BusinessType.DELETE)
    @DELETE
    @Path("/cascade/{menuIds}")
    fun remove(@PathParam("menuIds") menuIds: String): R<Void> {
        val menuIdList = menuIds.split(",").map { it.trim().toLong() }
        if (menuService.hasChildByMenuId(menuIdList)) {
            return R.warn("存在子菜单,不允许删除")
        }
        menuService.deleteMenuById(menuIdList)
        return R.ok()
    }

    private fun toAjax(rows: Int): R<Void> = if (rows > 0) R.ok<Void>() else R.fail<Void>("操作失败")

    /**
     * 角色菜单列表树信息
     */
    @JvmRecord
    data class MenuTreeSelectVo(val checkedKeys: List<Long>, val menus: List<Tree<Long>>)
}