package com.soy.system.service.impl

import com.soy.system.domain.SysDept
import com.soy.system.mapper.SysDeptMapper
import com.soy.system.service.ISysDeptService
import jakarta.enterprise.context.ApplicationScoped

@ApplicationScoped
class SysDeptServiceImpl(
    private val deptMapper: SysDeptMapper,
) : ISysDeptService {

    override fun selectDeptById(deptId: Long): SysDept? {
        return deptMapper.selectVoById(deptId)
    }
}