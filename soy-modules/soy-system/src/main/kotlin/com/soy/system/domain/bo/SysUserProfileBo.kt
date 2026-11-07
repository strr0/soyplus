package com.soy.system.domain.bo

import cn.hutool.core.lang.RegexPool
import com.soy.common.core.xss.Xss
import jakarta.validation.constraints.Email
import jakarta.validation.constraints.Pattern
import jakarta.validation.constraints.Size

/**
 * 个人信息修改业务对象（对齐 RuoYi SysUserProfileBo）。
 */
class SysUserProfileBo(
    @field:Xss(message = "用户昵称不能包含脚本字符")
    @field:Size(min = 0, max = 30, message = "用户昵称长度不能超过{max}个字符")
    var nickName: String? = null,
    @field:Email(message = "邮箱格式不正确")
    @field:Size(min = 0, max = 50, message = "邮箱长度不能超过{max}个字符")
    var email: String? = null,
    @field:Pattern(regexp = RegexPool.MOBILE, message = "手机号格式不正确")
    var phoneNumber: String? = null,
    var gender: String? = null,
    var avatar: Long? = null,
)