package com.soy.system.domain.bo

import cn.hutool.core.lang.RegexPool
import com.soy.common.core.xss.Xss
import io.quarkus.runtime.annotations.RegisterForReflection
import jakarta.validation.constraints.Email
import jakarta.validation.constraints.Pattern
import jakarta.validation.constraints.Size

/**
 * 个人信息业务处理
 */
@RegisterForReflection
class SysUserProfileBo(
    /**
     * 用户昵称
     */
    @field:Xss(message = "用户昵称不能包含脚本字符")
    @field:Size(min = 0, max = 30, message = "用户昵称长度不能超过{max}个字符")
    var nickName: String? = null,

    /**
     * 用户邮箱
     */
    @field:Email(message = "邮箱格式不正确")
    @field:Size(min = 0, max = 50, message = "邮箱长度不能超过{max}个字符")
    var email: String? = null,

    /**
     * 手机号码
     */
    @field:Pattern(regexp = RegexPool.MOBILE, message = "手机号格式不正确")
    var phoneNumber: String? = null,

    /**
     * 用户性别（0男 1女 2未知）
     */
    var gender: String? = null,

    /**
     * 头像 OSS ID
     */
    var avatar: Long? = null,
)