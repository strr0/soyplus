package com.soy.system.service

import com.soy.system.domain.SysDept

interface ISysDeptService {
    fun selectDeptById(deptId: Long): SysDept?
}