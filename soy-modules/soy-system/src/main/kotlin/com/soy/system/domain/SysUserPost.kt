package com.soy.system.domain

import com.baomidou.mybatisplus.annotation.IdType
import com.baomidou.mybatisplus.annotation.TableId
import com.baomidou.mybatisplus.annotation.TableName

/**
 * 用户和岗位关联 sys_user_post
 */
@TableName("sys_user_post")
class SysUserPost(
    /**
     * 用户ID
     */
    @TableId(type = IdType.INPUT)
    var userId: Long? = null,

    /**
     * 岗位ID
     */
    var postId: Long? = null,
)
