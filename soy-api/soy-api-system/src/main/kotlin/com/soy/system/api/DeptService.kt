package com.soy.system.api

import com.soy.system.api.domain.DeptDTO

/**
 * 通用 部门服务
 */
interface DeptService {
    /**
     * 通过部门ID查询部门名称
     */
    fun selectDeptNameByIds(deptIds: String): String

    /**
     * 根据部门ID查询部门负责人
     */
    fun selectDeptLeaderById(deptId: Long): Long

    /**
     * 查询部门
     */
    fun selectDeptsByList(): List<DeptDTO>

    /**
     * 根据部门 ID 列表查询部门名称映射关系
     */
    fun selectDeptNamesByIds(deptIds: List<Long>): Map<Long, String>
}
