package com.soy.common.mybatis.spi

import com.soy.common.mybatis.core.domain.DataPermissionAccess
import com.soy.common.mybatis.core.domain.RoleDataScope

interface DataPermissionScopeProvider {
    fun isSuperAdmin(): Boolean

    fun getRoleScopes(access: DataPermissionAccess): List<RoleDataScope>
}
