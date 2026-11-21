package com.soy.system.mapper

import com.baomidou.mybatisplus.extension.kotlin.KtQueryWrapper
import com.soy.common.mybatis.core.mapper.BaseMapperPlus
import com.soy.system.domain.SysRoleMenu
import org.apache.ibatis.annotations.Mapper

/**
 * 角色与菜单关联表 数据层
 */
@Mapper
interface SysRoleMenuMapper : BaseMapperPlus<SysRoleMenu, SysRoleMenu> {
    /**
     * 根据菜单ID串删除关联关系
     *
     * @param menuIds 菜单ID串
     * @return 结果
     */
    fun deleteByMenuIds(menuIds: List<Long>): Int {
        return this.delete(KtQueryWrapper(SysRoleMenu::class.java).`in`(SysRoleMenu::menuId, menuIds))
    }
}
