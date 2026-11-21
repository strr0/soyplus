package com.soy.system.api.domain

import java.io.Serializable

/**
 * 部门
 */
class DeptDTO(
    /**
     * 部门ID
     */
    var deptId: Long? = null,

    /**
     * 父部门ID
     */
    var parentId: Long? = null,

    /**
     * 部门名称
     */
    var deptName: String? = null,
) : Serializable
