package com.soy.system.domain.vo

import io.quarkus.runtime.annotations.RegisterForReflection
import java.time.LocalDateTime

/**
 * 用户信息视图对象 sys_user
 */
@RegisterForReflection
data class ProfileUserVo(
    /**
     * 用户ID
     */
    var userId: Long? = null,

    /**
     * 部门ID
     */
    var deptId: Long? = null,

    /**
     * 用户账号
     */
    var userName: String? = null,

    /**
     * 用户昵称
     */
    var nickName: String? = null,

    /**
     * 用户类型（sys_user系统用户）
     */
    var userType: String? = null,

    /**
     * 用户邮箱
     */
    var email: String? = null,

    /**
     * 手机号码
     */
    var phoneNumber: String? = null,

    /**
     * 用户性别（0男 1女 2未知）
     */
    var gender: String? = null,

    /**
     * 头像 OSS ID
     */
    var avatar: Long? = null,

    /**
     * 最后登录IP
     */
    var loginIp: String? = null,

    /**
     * 最后登录时间
     */
    var loginDate: LocalDateTime? = null,
)