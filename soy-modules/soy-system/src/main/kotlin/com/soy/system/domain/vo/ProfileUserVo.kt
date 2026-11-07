package com.soy.system.domain.vo

import io.quarkus.runtime.annotations.RegisterForReflection
import java.time.LocalDateTime

/**
 * 个人中心用户信息视图对象（对齐 RuoYi ProfileUserVo，不含密码/角色，避免数据被脱敏）。
 * 翻译字段 avatarUrl/deptName（@Translation）随翻译模块补充。
 */
@RegisterForReflection
data class ProfileUserVo(
    var userId: Long? = null,
    var deptId: Long? = null,
    var userName: String? = null,
    var nickName: String? = null,
    var userType: String? = null,
    var email: String? = null,
    var phoneNumber: String? = null,
    var gender: String? = null,
    var avatar: Long? = null,
    var loginIp: String? = null,
    var loginDate: LocalDateTime? = null,
)