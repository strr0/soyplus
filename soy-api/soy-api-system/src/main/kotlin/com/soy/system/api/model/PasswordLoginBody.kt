package com.soy.system.api.model

import jakarta.validation.constraints.NotBlank
import jakarta.validation.constraints.Size

/**
 * 密码登录对象（对齐 RuoYi PasswordLoginBody）。
 */
class PasswordLoginBody(
    @field:NotBlank(message = "用户名不能为空")
    @field:Size(min = 2, max = 30, message = "账户长度必须在{min}到{max}个字符之间")
    var username: String? = null,
    @field:NotBlank(message = "用户密码不能为空")
    @field:Size(min = 5, max = 30, message = "用户密码长度必须在{min}到{max}个字符之间")
    var password: String? = null,
) : LoginBody()