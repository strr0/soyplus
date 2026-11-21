package com.soy.system.domain

import com.baomidou.mybatisplus.annotation.IdType
import com.baomidou.mybatisplus.annotation.TableId
import com.baomidou.mybatisplus.annotation.TableName

/**
 * 用户和角色关联 sys_user_role
 */
@TableName("sys_user_role")
class SysUserRole(
    /**
     * 用户ID
     */
    @TableId(type = IdType.INPUT)
    var userId: Long? = null,

    /**
     * 角色ID
     */
    var roleId: Long? = null,
)
