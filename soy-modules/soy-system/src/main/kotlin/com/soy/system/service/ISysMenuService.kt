package com.soy.system.service

import cn.hutool.core.lang.tree.Tree
import com.soy.system.domain.SysMenu
import com.soy.system.domain.bo.SysMenuBo
import com.soy.system.domain.vo.RouterVo
import com.soy.system.domain.vo.SysMenuVo

/**
 * 菜单 业务层
 */
interface ISysMenuService {
    /**
     * 根据用户查询系统菜单列表
     */
    fun selectMenuList(userId: Long): List<SysMenuVo>

    /**
     * 根据用户查询系统菜单列表
     */
    fun selectMenuList(menu: SysMenuBo, userId: Long): List<SysMenuVo>

    /**
     * 根据用户ID查询权限
     */
    fun selectMenuPermsByUserId(userId: Long): Set<String>

    /**
     * 根据角色ID查询权限
     */
    fun selectMenuPermsByRoleId(roleId: Long): Set<String>

    /**
     * 根据角色ID列表批量查询权限
     */
    fun selectMenuPermsByRoleIds(roleIds: List<Long>): Map<Long, Set<String>>

    /**
     * 根据用户ID查询菜单树信息
     */
    fun selectMenuTreeByUserId(userId: Long): List<SysMenu>

    /**
     * 根据角色ID查询菜单树信息
     */
    fun selectMenuListByRoleId(roleId: Long): List<Long>

    /**
     * 构建前端路由所需要的菜单
     */
    fun buildMenus(menus: List<SysMenu>): List<RouterVo>

    /**
     * 构建前端所需要下拉树结构
     */
    fun buildMenuTreeSelect(menus: List<SysMenuVo>): List<Tree<Long>>

    /**
     * 根据菜单ID查询信息
     */
    fun selectMenuById(menuId: Long): SysMenuVo?

    /**
     * 是否存在菜单子节点
     */
    fun hasChildByMenuId(menuId: Long): Boolean

    /**
     * 是否存在菜单子节点
     */
    fun hasChildByMenuId(menuIds: List<Long>): Boolean

    /**
     * 查询菜单是否存在角色
     */
    fun checkMenuExistRole(menuId: Long): Boolean

    /**
     * 新增保存菜单信息
     */
    fun insertMenu(bo: SysMenuBo): Int

    /**
     * 修改保存菜单信息
     */
    fun updateMenu(bo: SysMenuBo): Int

    /**
     * 删除菜单管理信息
     */
    fun deleteMenuById(menuId: Long): Int

    /**
     * 批量删除菜单管理信息
     */
    fun deleteMenuById(menuIds: List<Long>)

    /**
     * 校验菜单名称是否唯一
     */
    fun checkMenuNameUnique(menu: SysMenuBo): Boolean

    /**
     * 校验路由组合是否唯一
     */
    fun checkRouteConfigUnique(menu: SysMenuBo): Boolean
}
