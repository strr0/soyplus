package com.soy.system.service

import com.soy.system.domain.SysRole

interface ISysRoleService {
    fun selectRolesByUserId(userId: Long): List<SysRole>
}