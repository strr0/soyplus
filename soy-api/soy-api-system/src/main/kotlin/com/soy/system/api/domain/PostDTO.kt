package com.soy.system.api.domain

import java.io.Serializable

/**
 * 岗位简要信息对象。
 */
data class PostDTO(
    /**
     * 岗位ID
     */
    var postId: Long? = null,

    /**
     * 部门id
     */
    var deptId: Long? = null,

    /**
     * 岗位编码
     */
    var postCode: String? = null,

    /**
     * 岗位名称
     */
    var postName: String? = null,

    /**
     * 岗位类别编码
     */
    var postCategory: String? = null,
) : Serializable