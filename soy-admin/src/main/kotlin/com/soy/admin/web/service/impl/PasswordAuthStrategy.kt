package com.soy.admin.web.service.impl

import cn.dev33.satoken.stp.StpUtil
import cn.dev33.satoken.stp.parameter.SaLoginParameter
import cn.hutool.crypto.digest.BCrypt
import com.baomidou.mybatisplus.extension.kotlin.KtQueryWrapper
import com.fasterxml.jackson.databind.ObjectMapper
import com.soy.admin.web.domain.vo.LoginVo
import com.soy.admin.web.service.IAuthStrategy
import com.soy.admin.web.service.SysLoginService
import com.soy.common.core.constant.Constants
import com.soy.common.core.constant.GlobalConstants
import com.soy.common.core.constant.SystemConstants
import com.soy.common.core.exception.ServiceException
import com.soy.common.core.utils.StringUtils
import com.soy.common.redis.utils.RedisUtils
import com.soy.common.satoken.utils.LoginHelper
import com.soy.system.api.model.PasswordLoginBody
import com.soy.system.domain.SysClient
import com.soy.system.domain.SysUser
import com.soy.system.mapper.SysUserMapper
import jakarta.enterprise.context.ApplicationScoped
import jakarta.inject.Named
import jakarta.validation.ConstraintViolationException
import jakarta.validation.Validator
import org.eclipse.microprofile.config.inject.ConfigProperty
import org.jboss.logging.Logger

/**
 * 密码认证策略（对齐 RuoYi PasswordAuthStrategy，仅密码登录闭环）。
 * 登录成功日志与最近登录信息在此内联处理，替代 RuoYi 的登录成功监听器；
 * 在线用户跟踪与欢迎推送随后续模块补充。
 */
@ApplicationScoped
@Named("password" + IAuthStrategy.BASE_NAME)
open class PasswordAuthStrategy(
    @ConfigProperty(name = "captcha.enable", defaultValue = "true") private val captchaEnabled: Boolean,
    private val loginService: SysLoginService,
    private val userMapper: SysUserMapper,
    private val objectMapper: ObjectMapper,
    private val validator: Validator,
) : IAuthStrategy {

    override fun login(body: String, client: SysClient): LoginVo {
        val loginBody = objectMapper.readValue(body, PasswordLoginBody::class.java)
        val violations = validator.validate(loginBody)
        if (violations.isNotEmpty()) {
            throw ConstraintViolationException(violations)
        }
        val username = loginBody.username!!
        val password = loginBody.password!!
        if (captchaEnabled) {
            validateCaptcha(username, loginBody.code, loginBody.uuid)
        }
        val user = loadUserByUsername(username)
        loginService.checkLogin(username) { !BCrypt.checkpw(password, user.password) }
        val loginUser = loginService.buildLoginUser(user)
        loginUser.clientKey = client.clientKey
        loginUser.deviceType = client.deviceType
        LoginHelper.login(loginUser, IAuthStrategy.buildLoginParameter(client))

        loginService.recordLoginInfo(username, Constants.LOGIN_SUCCESS, "登录成功")
        loginService.updateLastLoginInfo(user.userId!!, LoginHelper.getClientIP())

        return LoginVo(
            accessToken = StpUtil.getTokenValue(),
            expireIn = StpUtil.getTokenTimeout(),
            clientId = client.clientId,
        )
    }

    private fun validateCaptcha(username: String, code: String?, uuid: String?) {
        val verifyKey = GlobalConstants.CAPTCHA_CODE_KEY + (if (StringUtils.isBlank(uuid)) "" else uuid!!)
        val captcha = RedisUtils.getCacheObject<String>(verifyKey)
        RedisUtils.deleteObject(verifyKey)
        if (captcha == null) {
            loginService.recordLoginInfo(username, Constants.LOGIN_FAIL, "验证码已失效")
            throw ServiceException("验证码已失效")
        }
        if (!code.equals(captcha, ignoreCase = true)) {
            loginService.recordLoginInfo(username, Constants.LOGIN_FAIL, "验证码错误")
            throw ServiceException("验证码错误")
        }
    }

    private fun loadUserByUsername(username: String): SysUser {
        val user = userMapper.selectOne(KtQueryWrapper(SysUser::class.java).eq(SysUser::userName, username))
        if (user == null) {
            LOG.info("登录用户：$username 不存在.")
            throw ServiceException("对不起, 您的账号：$username 不存在.")
        }
        if (SystemConstants.DISABLE == user.status) {
            LOG.info("登录用户：$username 已被停用.")
            throw ServiceException("对不起，您的账号：$username 已禁用，请联系管理员")
        }
        return user
    }

    companion object {
        private val LOG: Logger = Logger.getLogger(PasswordAuthStrategy::class.java)
    }
}