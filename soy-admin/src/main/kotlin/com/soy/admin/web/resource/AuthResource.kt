package com.soy.admin.web.resource

import cn.dev33.satoken.annotation.SaIgnore
import com.baomidou.mybatisplus.extension.kotlin.KtQueryWrapper
import com.fasterxml.jackson.databind.ObjectMapper
import com.soy.admin.web.domain.vo.LoginVo
import com.soy.admin.web.service.IAuthStrategy
import com.soy.common.core.constant.SystemConstants
import com.soy.common.core.domain.R
import com.soy.common.web.encrypt.ApiEncrypt
import com.soy.system.api.model.LoginBody
import com.soy.system.domain.SysClient
import com.soy.system.mapper.SysClientMapper
import com.soy.admin.web.service.SysLoginService
import jakarta.validation.ConstraintViolationException
import jakarta.validation.Validator
import jakarta.ws.rs.POST
import jakarta.ws.rs.Path
import jakarta.ws.rs.Produces
import jakarta.ws.rs.core.MediaType
import org.jboss.logging.Logger

/**
 * 认证控制器（对齐 RuoYi AuthController，仅密码登录与退出闭环）。
 * 注册、社交绑定与欢迎推送随后续模块补充。
 */
@SaIgnore
@Path("/auth")
@Produces(MediaType.APPLICATION_JSON)
class AuthResource(
    private val loginService: SysLoginService,
    private val clientMapper: SysClientMapper,
    private val objectMapper: ObjectMapper,
    private val validator: Validator,
) {

    @ApiEncrypt
    @POST
    @Path("/login")
    fun login(body: String): R<LoginVo> {
        val loginBody = objectMapper.readValue(body, LoginBody::class.java)
        val violations = validator.validate(loginBody)
        if (violations.isNotEmpty()) {
            throw ConstraintViolationException(violations)
        }
        val clientId = loginBody.clientId!!
        val grantType = loginBody.grantType!!
        val client = clientMapper.selectOne(KtQueryWrapper(SysClient::class.java).eq(SysClient::clientId, clientId))
        if (client == null || client.grantType?.contains(grantType) != true) {
            LOG.info("客户端id: $clientId 认证类型：$grantType 异常!.")
            return R.fail<LoginVo>("认证权限类型错误")
        }
        if (SystemConstants.NORMAL != client.status) {
            return R.fail<LoginVo>("认证权限类型已禁用")
        }
        val loginVo: LoginVo = IAuthStrategy.login(body, client, grantType)
        return R.ok(loginVo)
    }

    @POST
    @Path("/logout")
    fun logout(): R<Void> {
        loginService.logout()
        return R.ok<Void>("退出成功")
    }

    companion object {
        private val LOG: Logger = Logger.getLogger(AuthResource::class.java)
    }
}