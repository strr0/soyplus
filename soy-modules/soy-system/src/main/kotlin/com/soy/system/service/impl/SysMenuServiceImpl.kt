package com.soy.system.service.impl

import cn.hutool.core.collection.CollUtil
import cn.hutool.core.lang.tree.Tree
import cn.hutool.core.util.ObjectUtil
import com.baomidou.mybatisplus.extension.kotlin.KtQueryWrapper
import com.fasterxml.jackson.databind.ObjectMapper
import com.soy.common.core.constant.Constants
import com.soy.common.core.constant.SystemConstants
import com.soy.common.core.utils.StringUtils
import com.soy.common.core.utils.TreeBuildUtils
import com.soy.common.satoken.utils.LoginHelper
import com.soy.system.domain.SysMenu
import com.soy.system.domain.SysRole
import com.soy.system.domain.SysRoleMenu
import com.soy.system.domain.bo.SysMenuBo
import com.soy.system.domain.vo.MetaVo
import com.soy.system.domain.vo.RouterVo
import com.soy.system.domain.vo.SysMenuVo
import com.soy.system.mapper.SysMenuMapper
import com.soy.system.mapper.SysRoleMapper
import com.soy.system.mapper.SysRoleMenuMapper
import com.soy.system.service.ISysMenuService
import jakarta.enterprise.context.ApplicationScoped
import jakarta.transaction.Transactional
import org.slf4j.LoggerFactory

/**
 * 菜单 业务层处理
 */
@ApplicationScoped
class SysMenuServiceImpl(
    private val menuMapper: SysMenuMapper,
    private val roleMapper: SysRoleMapper,
    private val roleMenuMapper: SysRoleMenuMapper,
    private val objectMapper: ObjectMapper,
) : ISysMenuService {

    /**
     * 根据用户查询系统菜单列表
     */
    override fun selectMenuList(userId: Long): List<SysMenuVo> {
        return selectMenuList(SysMenuBo(), userId)
    }

    /**
     * 查询系统菜单列表
     */
    override fun selectMenuList(menu: SysMenuBo, userId: Long): List<SysMenuVo> {
        // 管理员显示所有菜单信息 不是管理员 按用户id过滤菜单
        if (LoginHelper.isSuperAdmin(userId)) {
            return menuMapper.selectVoList(KtQueryWrapper(SysMenu::class.java)
                .like(StringUtils.isNotEmpty(menu.menuName), SysMenu::menuName, menu.menuName)
                .eq(StringUtils.isNotEmpty(menu.visible), SysMenu::visible, menu.visible)
                .eq(StringUtils.isNotEmpty(menu.status), SysMenu::status, menu.status)
                .eq(StringUtils.isNotEmpty(menu.menuType), SysMenu::menuType, menu.menuType)
                .eq(menu.parentId != null, SysMenu::parentId, menu.parentId)
                .orderByAsc(SysMenu::parentId)
                .orderByAsc(SysMenu::orderNum))
        }
        return menuMapper.selectMenuListByUserId(menu, userId)
    }

    /**
     * 根据用户ID查询权限
     */
    override fun selectMenuPermsByUserId(userId: Long): Set<String> {
        return menuMapper.selectMenuPermsByUserId(userId).filter { StringUtils.isNotBlank(it) }.toSet()
    }

    /**
     * 根据角色ID查询权限
     */
    override fun selectMenuPermsByRoleId(roleId: Long): Set<String> {
        return menuMapper.selectMenuPermsByRoleId(roleId).filter { StringUtils.isNotBlank(it) }.toSet()
    }

    /**
     * 根据角色ID列表批量查询权限
     */
    override fun selectMenuPermsByRoleIds(roleIds: List<Long>): Map<Long, Set<String>> {
        if (roleIds.isEmpty()) {
            return emptyMap()
        }
        val list = menuMapper.selectMenuPermsByRoleIds(roleIds)
        val result = mutableMapOf<Long, MutableSet<String>>()
        for (item in list) {
            if (StringUtils.isBlank(item.perms)) {
                continue
            }
            result.computeIfAbsent(item.roleId!!) { key: Long -> mutableSetOf<String>() }.add(item.perms!!)
        }
        return result
    }

    /**
     * 根据用户ID查询菜单树信息
     */
    override fun selectMenuTreeByUserId(userId: Long): List<SysMenu> {
        val menus: List<SysMenu>
        if (LoginHelper.isSuperAdmin(userId)) {
            menus = menuMapper.selectMenuTreeAll()
        } else {
            menus = menuMapper.selectMenuTreeByUserId(userId)
        }
        if (CollUtil.isEmpty(menus)) {
            return CollUtil.newArrayList<SysMenu>()
        }

        val menuTree: List<SysMenu> = TreeBuildUtils.build(menus, Constants.TOP_PARENT_ID, { it.parentId }, { menu, nodeTreeMaps ->
            menu.children = nodeTreeMaps[menu.menuId!!] ?: emptyList()
        })
        return if (CollUtil.isEmpty(menuTree)) CollUtil.newArrayList<SysMenu>() else menuTree
    }

    /**
     * 根据角色ID查询菜单树信息
     */
    override fun selectMenuListByRoleId(roleId: Long): List<Long> {
        val role: SysRole = roleMapper.selectById(roleId) ?: return emptyList()
        return menuMapper.selectMenuListByRoleId(roleId, role.menuCheckStrictly == true)
    }

    /**
     * 构建前端路由所需要的菜单
     * 路由name命名规则 path首字母转大写 + id
     */
    override fun buildMenus(menus: List<SysMenu>): List<RouterVo> {
        if (CollUtil.isEmpty(menus)) {
            return CollUtil.newArrayList<RouterVo>()
        }
        val routers: MutableList<RouterVo> = mutableListOf()
        for (menu in menus) {
            val name: String = menu.getRouteName() + menu.menuId
            val router: RouterVo = RouterVo()
            router.hidden = "1" == menu.visible
            router.name = name
            router.path = menu.getRouterPath()
            router.component = menu.getComponentInfo()
            router.query = menu.queryParam
            router.ext = menu.ext
            router.meta = MetaVo.of(
                menu.menuName,
                menu.icon,
                SystemConstants.NO.equals(menu.cache),
                menu.path,
                menu.activeMenu
            )
            val cMenus: List<SysMenu> = menu.children
            if (CollUtil.isNotEmpty(cMenus) && SystemConstants.TYPE_DIR == menu.menuType) {
                router.alwaysShow = true
                router.redirect = "noRedirect"
                router.children = buildMenus(cMenus)
            } else if (menu.isMenuFrame()) {
                val frameName = StringUtils.capitalize(menu.path) + menu.menuId
                router.meta = null
                val childrenList: MutableList<RouterVo> = ArrayList<RouterVo>()
                val children: RouterVo = RouterVo()
                children.path = menu.path
                children.component = menu.component
                children.name = frameName
                children.meta = MetaVo.of(
                    menu.menuName,
                    menu.icon,
                    SystemConstants.NO.equals(menu.cache),
                    menu.path,
                    menu.activeMenu
                )
                children.query = menu.queryParam
                children.ext = menu.ext
                childrenList.add(children)
                router.children = childrenList
            } else if (menu.parentId.equals(Constants.TOP_PARENT_ID) && menu.isInnerLink()) {
                router.meta = MetaVo(menu.menuName, menu.icon)
                router.path = "/"
                val childrenList: MutableList<RouterVo> = ArrayList<RouterVo>()
                val children: RouterVo = RouterVo()
                val routerPath: String? = SysMenu.innerLinkReplaceEach(menu.path)
                val innerLinkName = StringUtils.capitalize(routerPath) + menu.menuId
                children.path = routerPath
                children.component = SystemConstants.INNER_LINK
                children.name = innerLinkName
                children.meta = MetaVo(title = menu.menuName, icon = menu.icon, link = menu.path)
                children.ext = menu.ext
                childrenList.add(children)
                router.children = childrenList
            }
            routers.add(router)
        }
        return routers
    }

    /**
     * 构建前端所需要下拉树结构
     */
    override fun buildMenuTreeSelect(menus: List<SysMenuVo>): List<Tree<Long>> {
        if (CollUtil.isEmpty(menus)) {
            return CollUtil.newArrayList<Tree<Long>>()
        }
        return TreeBuildUtils.build(menus, { menu, tree ->
            val menuTree: Tree<Long> = tree.setId(menu.menuId)
                .setParentId(menu.parentId)
                .setName(menu.menuName)
                .setWeight(menu.orderNum)
            menuTree["menuType"] = menu.menuType
            menuTree["icon"] = menu.icon
            menuTree["visible"] = menu.visible
            menuTree["status"] = menu.status
        })
    }

    /**
     * 根据菜单ID查询信息
     */
    override fun selectMenuById(menuId: Long): SysMenuVo? {
        return menuMapper.selectVoById(menuId)
    }

    /**
     * 是否存在菜单子节点
     */
    override fun hasChildByMenuId(menuId: Long): Boolean {
        return menuMapper.exists(KtQueryWrapper(SysMenu::class.java).eq(SysMenu::parentId, menuId))
    }

    /**
     * 是否存在菜单子节点
     */
    override fun hasChildByMenuId(menuIds: List<Long>): Boolean {
        return menuMapper.exists(KtQueryWrapper(SysMenu::class.java)
            .`in`(SysMenu::parentId, menuIds)
            .notIn(SysMenu::menuId, menuIds))
    }

    /**
     * 查询菜单使用数量
     */
    override fun checkMenuExistRole(menuId: Long): Boolean {
        return roleMenuMapper.exists(KtQueryWrapper(SysRoleMenu()).eq(SysRoleMenu::menuId, menuId))
    }

    /**
     * 新增保存菜单信息
     */
    override fun insertMenu(bo: SysMenuBo): Int {
        val menu: SysMenu = objectMapper.convertValue(bo, SysMenu::class.java)
        return menuMapper.insert(menu)
    }

    /**
     * 修改保存菜单信息
     */
    override fun updateMenu(bo: SysMenuBo): Int {
        val menu: SysMenu = objectMapper.convertValue(bo, SysMenu::class.java)
        return menuMapper.updateById(menu)
    }

    /**
     * 删除菜单管理信息
     */
    override fun deleteMenuById(menuId: Long): Int {
        return menuMapper.deleteById(menuId)
    }

    /**
     * 批量删除菜单管理信息
     */
    @Transactional
    override fun deleteMenuById(menuIds: List<Long>) {
        menuMapper.deleteByIds(menuIds)
        roleMenuMapper.deleteByMenuIds(menuIds)
    }

    /**
     * 校验菜单名称是否唯一
     */
    override fun checkMenuNameUnique(menu: SysMenuBo): Boolean {
        val exist: Boolean = menuMapper.exists(KtQueryWrapper(SysMenu::class.java)
            .eq(SysMenu::menuName, menu.menuName)
            .eq(SysMenu::parentId, menu.parentId)
            .ne(menu.menuId != null, SysMenu::menuId, menu.menuId))
        return !exist
    }

    /**
     * 校验路由组合是否唯一
     */
    override fun checkRouteConfigUnique(menu: SysMenuBo): Boolean {
        val menuEntity: SysMenu = objectMapper.convertValue(menu, SysMenu::class.java)
        if (SystemConstants.TYPE_BUTTON == menuEntity.menuType) {
            return true
        }
        val menuId = if (ObjectUtil.isNull(menuEntity.menuId)) -1L else menuEntity.menuId
        val parentId: Long = menuEntity.parentId
        val path: String? = menuEntity.path
        val routeName = if (StringUtils.isEmpty(menuEntity.getRouteName())) path else menuEntity.getRouteName()
        val sysMenuList: MutableList<SysMenu> = menuMapper.selectList(KtQueryWrapper(SysMenu::class.java)
            .`in`(SysMenu::menuType, SystemConstants.TYPE_DIR, SystemConstants.TYPE_MENU)
            .and({ w -> w.eq(SysMenu::path, path).or().eq(SysMenu::path, routeName) }))
        for (sysMenu in sysMenuList) {
            if (sysMenu.menuId != menuId) {
                val dbParentId: Long = sysMenu.parentId
                val dbPath: String? = sysMenu.path
                val dbRouteName = if (StringUtils.isEmpty(sysMenu.getRouteName())) dbPath else sysMenu.getRouteName()
                if (StringUtils.equalsAnyIgnoreCase(path, dbPath) && parentId == dbParentId) {
                    log.warn("[同级路由冲突] 同级下已存在相同路由路径 '{}'，冲突菜单：{}", dbPath, sysMenu.menuName)
                    return false
                } else if (StringUtils.equalsAnyIgnoreCase(path, dbPath)
                    && Constants.TOP_PARENT_ID.equals(parentId)
                    && Constants.TOP_PARENT_ID.equals(dbParentId)
                ) {
                    log.warn("[根目录路由冲突] 根目录下路由 '{}' 必须唯一，已被菜单 '{}' 占用", path, sysMenu.menuName)
                    return false
                } else if (StringUtils.equalsAnyIgnoreCase(routeName, dbRouteName)
                    && sysMenu.menuType == menuEntity.menuType
                ) {
                    log.warn("[路由名称冲突] 路由名称 '{}' 需全局唯一，已被菜单 '{}' 使用", routeName, sysMenu.menuName)
                    return false
                }
            }
        }
        return true
    }

    companion object {
        private val log = LoggerFactory.getLogger(SysMenuServiceImpl::class.java)
    }
}
