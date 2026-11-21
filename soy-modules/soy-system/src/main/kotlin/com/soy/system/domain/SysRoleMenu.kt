package com.soy.system.domain

import com.baomidou.mybatisplus.annotation.IdType
import com.baomidou.mybatisplus.annotation.TableId
import com.baomidou.mybatisplus.annotation.TableName

/**
 * 角色和菜单关联 sys_role_menu
 */
@TableName("sys_role_menu")
class SysRoleMenu(
    /**
     * 角色ID
     */
    @TableId(type = IdType.INPUT)
    var roleId: Long? = null,

    /**
     * 菜单ID
     */
    var menuId: Long? = null,
)
