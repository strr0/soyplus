package com.soy.system.mapper

import com.baomidou.mybatisplus.extension.kotlin.KtQueryWrapper
import com.soy.common.core.constant.SystemConstants
import com.soy.common.mybatis.core.mapper.BaseMapperPlus
import com.soy.system.domain.SysMenu
import com.soy.system.domain.bo.SysMenuBo
import com.soy.system.domain.vo.SysMenuVo
import com.soy.system.domain.vo.SysRoleMenuPermVo
import org.apache.ibatis.annotations.Mapper
import org.apache.ibatis.annotations.Param
import org.apache.ibatis.annotations.Select

/**
 * 菜单表 数据层
 */
@Mapper
interface SysMenuMapper : BaseMapperPlus<SysMenu, SysMenuVo> {
    /**
     * 根据用户ID查询权限
     */
    @Select(
        "select distinct m.perms from sys_menu m " +
            "left join sys_role_menu srm on srm.menu_id = m.menu_id " +
            "left join sys_user_role sur on sur.role_id = srm.role_id " +
            "left join sys_role sr on sr.role_id = srm.role_id " +
            "where sur.user_id = #{userId} and sr.status = '0' and m.perms is not null"
    )
    fun selectMenuPermsByUserId(@Param("userId") userId: Long): Set<String>

    /**
     * 根据角色ID查询权限
     */
    @Select(
        "select distinct m.perms from sys_menu m " +
            "left join sys_role_menu srm on srm.menu_id = m.menu_id " +
            "left join sys_role sr on sr.role_id = srm.role_id " +
            "where srm.role_id = #{roleId} and sr.status = '0' and m.perms is not null"
    )
    fun selectMenuPermsByRoleId(@Param("roleId") roleId: Long): Set<String>

    /**
     * 根据角色ID列表批量查询权限
     */
    @Select(
        "<script>select distinct srm.role_id, m.perms from sys_menu m " +
            "left join sys_role_menu srm on srm.menu_id = m.menu_id " +
            "left join sys_role sr on sr.role_id = srm.role_id " +
            "where sr.status = '0' and m.perms is not null and srm.role_id in " +
            "<foreach collection='roleIds' item='id' open='(' separator=',' close=')'>#{id}</foreach></script>"
    )
    fun selectMenuPermsByRoleIds(@Param("roleIds") roleIds: Collection<Long>): List<SysRoleMenuPermVo>

    /**
     * 查询全部正常状态的目录和菜单
     */
    fun selectMenuTreeAll(): List<SysMenu> {
        val kqw = KtQueryWrapper(SysMenu::class.java)
            .`in`(SysMenu::menuType, SystemConstants.TYPE_DIR, SystemConstants.TYPE_MENU)
            .eq(SysMenu::status, SystemConstants.NORMAL)
            .orderByAsc(SysMenu::parentId)
            .orderByAsc(SysMenu::orderNum)
        return this.selectList(kqw)
    }

    /**
     * 根据角色ID查询菜单树信息
     */
    @Select(
        "select distinct m.menu_id, m.parent_id, m.order_num from sys_menu m " +
            "left join sys_role_menu srm on srm.menu_id = m.menu_id " +
            "left join sys_role sr on sr.role_id = srm.role_id " +
            "where srm.role_id = #{roleId} and sr.status = '0' " +
            "order by m.parent_id, m.order_num"
    )
    fun selectRoleMenuNodes(@Param("roleId") roleId: Long): List<SysMenu>

    fun selectMenuListByRoleId(roleId: Long, menuCheckStrictly: Boolean): List<Long> {
        val menus = selectRoleMenuNodes(roleId)
        val parentIds = if (menuCheckStrictly) menus.map { it.parentId }.toSet() else emptySet()
        return menus.mapNotNull { it.menuId }.filterNot { it in parentIds }.distinct()
    }

    /**
     * 根据用户ID查询已授权菜单ID
     */
    @Select(
        "select distinct srm.menu_id from sys_role_menu srm " +
            "left join sys_user_role sur on sur.role_id = srm.role_id " +
            "left join sys_role sr on sr.role_id = srm.role_id " +
            "where sur.user_id = #{userId} and sr.status = '0'"
    )
    fun selectMenuIdsByUserId(@Param("userId") userId: Long): List<Long>

    /**
     * 根据用户ID和查询条件查询菜单列表
     */
    fun selectMenuListByUserId(menu: SysMenuBo, userId: Long): List<SysMenuVo> {
        val menuIds = selectMenuIdsByUserId(userId)
        if (menuIds.isEmpty()) {
            return emptyList()
        }
        return selectVoList(KtQueryWrapper(SysMenu::class.java)
            .`in`(SysMenu::menuId, menuIds)
            .like(!menu.menuName.isNullOrEmpty(), SysMenu::menuName, menu.menuName)
            .eq(!menu.visible.isNullOrEmpty(), SysMenu::visible, menu.visible)
            .eq(!menu.status.isNullOrEmpty(), SysMenu::status, menu.status)
            .eq(!menu.menuType.isNullOrEmpty(), SysMenu::menuType, menu.menuType)
            .eq(menu.parentId != null, SysMenu::parentId, menu.parentId)
            .orderByAsc(SysMenu::parentId)
            .orderByAsc(SysMenu::orderNum))
    }

    /**
     * 根据用户ID查询正常状态的目录和菜单
     */
    @Select(
        "select distinct m.menu_id, m.menu_name, m.parent_id, m.order_num, m.path, m.component, m.query_param, " +
            "m.is_frame as frame, m.is_cache as cache, m.menu_type, m.visible, m.status, m.perms, m.icon, m.active_menu, m.ext " +
            "from sys_menu m " +
            "left join sys_role_menu srm on srm.menu_id = m.menu_id " +
            "left join sys_user_role sur on sur.role_id = srm.role_id " +
            "left join sys_role sr on sr.role_id = srm.role_id " +
            "where sur.user_id = #{userId} and sr.status = '0' and m.menu_type in ('M', 'C') and m.status = '0' " +
            "order by m.parent_id, m.order_num"
    )
    fun selectMenuTreeByUserId(@Param("userId") userId: Long): List<SysMenu>
}