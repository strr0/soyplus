package com.soy.system.api.model

import jakarta.validation.constraints.NotBlank
import java.io.Serializable

/**
 * 通用登录请求对象，封装客户端、授权类型和验证码信息（对齐 RuoYi LoginBody）。
 */
open class LoginBody(
    @field:NotBlank(message = "认证客户端id不能为空")
    var clientId: String? = null,
    @field:NotBlank(message = "认证权限类型不能为空")
    var grantType: String? = null,
    var code: String? = null,
    var uuid: String? = null,
) : Serializable