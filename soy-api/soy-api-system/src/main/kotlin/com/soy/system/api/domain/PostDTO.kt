package com.soy.system.api.domain

import java.io.Serializable

/**
 * 岗位简要信息对象（对齐 RuoYi PostDTO）。
 */
data class PostDTO(
    var postId: Long? = null,
    var deptId: Long? = null,
    var postCode: String? = null,
    var postName: String? = null,
    var postCategory: String? = null,
) : Serializable