package com.soy.admin.web.domain.vo

import com.fasterxml.jackson.annotation.JsonInclude
import com.fasterxml.jackson.annotation.JsonProperty

/**
 * 登录成功后的令牌信息返回对象（对齐 RuoYi LoginVo，snake_case 前端契约）。
 */
@JsonInclude(JsonInclude.Include.NON_NULL)
data class LoginVo(
    @JsonProperty("access_token")
    var accessToken: String? = null,
    @JsonProperty("refresh_token")
    var refreshToken: String? = null,
    @JsonProperty("expire_in")
    var expireIn: Long? = null,
    @JsonProperty("refresh_expire_in")
    var refreshExpireIn: Long? = null,
    @JsonProperty("client_id")
    var clientId: String? = null,
    var scope: String? = null,
    var openid: String? = null,
)