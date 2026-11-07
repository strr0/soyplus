package com.soy.system.service

import com.soy.system.domain.SysMenu
import com.soy.system.domain.vo.RouterVo

interface ISysMenuService {
    fun selectMenuTreeByUserId(userId: Long): List<SysMenu>

    fun buildMenus(menus: List<SysMenu>): List<RouterVo>
}