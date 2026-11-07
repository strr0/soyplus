package com.soy.system.service.impl

import com.soy.common.core.constant.Constants
import com.soy.common.core.constant.SystemConstants
import com.soy.common.core.utils.StringUtils
import com.soy.common.satoken.utils.LoginHelper
import com.soy.system.domain.SysMenu
import com.soy.system.domain.vo.MetaVo
import com.soy.system.domain.vo.RouterVo
import com.soy.system.mapper.SysMenuMapper
import com.soy.system.service.ISysMenuService
import jakarta.enterprise.context.ApplicationScoped
import kotlin.collections.get

/**
 * 菜单业务层（对齐 RuoYi SysMenuServiceImpl 的路由构建部分）。
 */
@ApplicationScoped
class SysMenuServiceImpl(
    private val menuMapper: SysMenuMapper,
) : ISysMenuService {

    /**
     * 根据用户ID查询菜单树信息（超级管理员取全部正常目录/菜单）。
     */
    override fun selectMenuTreeByUserId(userId: Long): List<SysMenu> {
        val menus = if (LoginHelper.isSuperAdmin(userId)) {
            menuMapper.selectMenuTreeAll()
        } else {
            menuMapper.selectMenuTreeByUserId(userId)
        }
        if (menus.isEmpty()) {
            return emptyList()
        }
        // 动态规划：按父ID分组后回溯挂载子节点
        val nodeTreeMaps = menus.groupBy { it.parentId }
        menus.forEach { it.children = nodeTreeMaps[it.menuId] ?: emptyList() }
        return nodeTreeMaps[Constants.TOP_PARENT_ID] ?: emptyList()
    }

    /**
     * 构建前端路由所需要的菜单（路由 name 命名规则：path 首字母大写 + id）。
     */
    override fun buildMenus(menus: List<SysMenu>): List<RouterVo> {
        if (menus.isEmpty()) {
            return emptyList()
        }
        val routers = ArrayList<RouterVo>()
        for (menu in menus) {
            val router = RouterVo()
            router.hidden = "1" == menu.visible
            router.name = menu.getRouteName() + menu.menuId
            router.path = menu.getRouterPath()
            router.component = menu.getComponentInfo()
            router.query = menu.queryParam
            router.ext = menu.ext
            router.meta = MetaVo.of(menu.menuName, menu.icon, SystemConstants.NO == menu.cache, menu.path, menu.activeMenu)
            val cMenus = menu.children
            if (cMenus.isNotEmpty() && SystemConstants.TYPE_DIR == menu.menuType) {
                router.alwaysShow = true
                router.redirect = "noRedirect"
                router.children = buildMenus(cMenus)
            } else if (menu.isMenuFrame()) {
                router.meta = null
                val children = RouterVo()
                children.path = menu.path
                children.component = menu.component
                children.name = StringUtils.capitalize(menu.path) + menu.menuId
                children.meta = MetaVo.of(menu.menuName, menu.icon, SystemConstants.NO == menu.cache, menu.path, menu.activeMenu)
                children.query = menu.queryParam
                children.ext = menu.ext
                router.children = listOf(children)
            } else if (menu.parentId == Constants.TOP_PARENT_ID && menu.isInnerLink()) {
                router.meta = MetaVo(title = menu.menuName, icon = menu.icon)
                router.path = "/"
                val routerPath = SysMenu.innerLinkReplaceEach(menu.path)
                val children = RouterVo()
                children.path = routerPath
                children.component = SystemConstants.INNER_LINK
                children.name = StringUtils.capitalize(routerPath) + menu.menuId
                children.meta = MetaVo(title = menu.menuName, icon = menu.icon, link = menu.path)
                children.ext = menu.ext
                router.children = listOf(children)
            }
            routers.add(router)
        }
        return routers
    }
}