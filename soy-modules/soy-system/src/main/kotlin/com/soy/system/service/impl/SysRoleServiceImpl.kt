package com.soy.system.service.impl

import com.soy.system.domain.SysRole
import com.soy.system.mapper.SysRoleMapper
import com.soy.system.service.ISysRoleService
import jakarta.enterprise.context.ApplicationScoped

@ApplicationScoped
class SysRoleServiceImpl(
    private val roleMapper: SysRoleMapper,
) : ISysRoleService {

    override fun selectRolesByUserId(userId: Long): List<SysRole> {
        return roleMapper.selectRolesByUserId(userId)
    }
}