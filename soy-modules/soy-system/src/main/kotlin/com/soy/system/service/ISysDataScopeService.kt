package com.soy.system.service

/**
 * 通用 数据权限 服务
 */
interface ISysDataScopeService {
    /**
     * 获取角色自定义权限
     */
    fun getRoleCustom(roleId: Long): String

    /**
     * 获取部门及以下权限
     */
    fun getDeptAndChild(deptId: Long): String
}
