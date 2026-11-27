package com.soy.common.mybatis.core.domain

data class DataPermissionAccess(
    val perms: Set<String> = emptySet(),
    val roleKeys: Set<String> = emptySet(),
) {
    val constrained: Boolean
        get() = perms.isNotEmpty() || roleKeys.isNotEmpty()

    companion object {
        val EMPTY = DataPermissionAccess()
    }
}
