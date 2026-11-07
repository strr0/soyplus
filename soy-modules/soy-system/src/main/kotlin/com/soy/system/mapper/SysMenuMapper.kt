package com.soy.system.mapper

import com.baomidou.mybatisplus.extension.kotlin.KtQueryWrapper
import com.soy.common.core.constant.SystemConstants
import com.soy.common.mybatis.core.mapper.BaseMapperPlus
import com.soy.system.domain.SysMenu
import com.soy.system.domain.SysRoleMenuPerm
import org.apache.ibatis.annotations.Mapper
import org.apache.ibatis.annotations.Param
import org.apache.ibatis.annotations.Select

@Mapper
interface SysMenuMapper : BaseMapperPlus<SysMenu, SysMenu> {

    @Select(
        "select distinct m.perms from sys_menu m " +
            "left join sys_role_menu srm on srm.menu_id = m.menu_id " +
            "left join sys_user_role sur on sur.role_id = srm.role_id " +
            "left join sys_role sr on sr.role_id = srm.role_id " +
            "where sur.user_id = #{userId} and sr.status = '0' and m.perms is not null"
    )
    fun selectMenuPermsByUserId(@Param("userId") userId: Long): List<String?>

    @Select(
        "<script>select distinct srm.role_id, m.perms from sys_menu m " +
            "left join sys_role_menu srm on srm.menu_id = m.menu_id " +
            "left join sys_role sr on sr.role_id = srm.role_id " +
            "where sr.status = '0' and m.perms is not null and srm.role_id in " +
            "<foreach collection='roleIds' item='id' open='(' separator=',' close=')'>#{id}</foreach></script>"
    )
    fun selectMenuPermsByRoleIds(@Param("roleIds") roleIds: Collection<Long>): List<SysRoleMenuPerm>

    fun selectMenuTreeAll(): List<SysMenu> {
        val kqw = KtQueryWrapper(SysMenu::class.java)
            .`in`(SysMenu::menuType, SystemConstants.TYPE_DIR, SystemConstants.TYPE_MENU)
            .eq(SysMenu::status, SystemConstants.NORMAL)
            .orderByAsc(SysMenu::parentId)
            .orderByAsc(SysMenu::orderNum)
        return this.selectList(kqw)
    }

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