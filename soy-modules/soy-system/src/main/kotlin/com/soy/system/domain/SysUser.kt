package com.soy.system.domain

import com.baomidou.mybatisplus.annotation.FieldStrategy
import com.baomidou.mybatisplus.annotation.IdType
import com.baomidou.mybatisplus.annotation.TableField
import com.baomidou.mybatisplus.annotation.TableId
import com.baomidou.mybatisplus.annotation.TableLogic
import com.baomidou.mybatisplus.annotation.TableName
import com.soy.common.mybatis.core.domain.BaseEntity
import io.quarkus.runtime.annotations.RegisterForReflection
import java.time.LocalDateTime

/**
 * 用户对象 sys_user
 */
@RegisterForReflection
@TableName("sys_user")
class SysUser(
    /**
     * 用户ID
     */
    @TableId(value = "user_id", type = IdType.ASSIGN_ID)
    var userId: Long? = null,

    /**
     * 部门ID
     */
    var deptId: Long? = null,

    /**
     * 用户账号
     */
    var userName: String = "",

    /**
     * 用户昵称
     */
    var nickName: String = "",

    /**
     * 用户类型（sys_user系统用户）
     */
    var userType: String? = "sys_user",

    /**
     * 用户邮箱
     */
    var email: String? = null,

    /**
     * 手机号码
     */
    var phoneNumber: String? = null,

    /**
     * 用户性别
     */
    var gender: String? = "0",

    /**
     * 用户头像
     */
    var avatar: Long? = null,

    /**
     * 密码
     */
    @TableField(
        insertStrategy = FieldStrategy.NOT_EMPTY,
        updateStrategy = FieldStrategy.NOT_EMPTY,
        whereStrategy = FieldStrategy.NOT_EMPTY,
    )
    var password: String? = null,

    /**
     * 账号状态（0正常 1停用）
     */
    var status: String = "0",

    /**
     * 删除标志（0代表存在 1代表删除）
     */
    @TableLogic
    var delFlag: String = "0",

    /**
     * 最后登录IP
     */
    var loginIp: String? = null,

    /**
     * 最后登录时间
     */
    var loginDate: LocalDateTime? = null,

    /**
     * 备注
     */
    var remark: String? = null,
) : BaseEntity()