package com.soy.common.mybatis.core.domain

import com.soy.common.mybatis.enums.DataScopeType

data class RoleDataScope(
    val type: DataScopeType,
    val deptIds: Set<Long> = emptySet(),
    val userIds: Set<Long> = emptySet(),
)
