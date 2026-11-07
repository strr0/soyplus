package com.soy.common.satoken.web

import cn.dev33.satoken.exception.NotLoginException
import cn.dev33.satoken.exception.NotPermissionException
import cn.dev33.satoken.exception.NotRoleException
import cn.dev33.satoken.exception.SaTokenException
import com.soy.common.core.constant.HttpStatus
import com.soy.common.core.domain.R
import jakarta.ws.rs.core.MediaType
import jakarta.ws.rs.core.Response
import jakarta.ws.rs.ext.ExceptionMapper
import jakarta.ws.rs.ext.Provider
import org.jboss.logging.Logger
import java.util.concurrent.ThreadLocalRandom

/**
 * Sa-Token 异常 → R 信封（对齐 RuoYi SaTokenExceptionHandler）：
 * HTTP 恒为 200，前端按 body code 处理 401/403。
 */
@Provider
open class SaTokenExceptionMapper : ExceptionMapper<SaTokenException> {

    override fun toResponse(exception: SaTokenException): Response {
        if (exception is NotLoginException) {
            LOG.warnf("认证失败,类型'%s'", exception.type)
            val msg = when (exception.type) {
                NotLoginException.TOKEN_TIMEOUT, NotLoginException.TOKEN_FREEZE -> "登录已过期，请重新登录"
                NotLoginException.BE_REPLACED -> "当前账号已在其他设备登录，您已被强制下线"
                NotLoginException.KICK_OUT -> "账号已被管理员强制下线"
                else -> "登录状态异常，请重新登录"
            }
            return ok(R.fail(HttpStatus.UNAUTHORIZED, msg))
        }
        if (exception is NotRoleException || exception is NotPermissionException) {
            LOG.error(exception.message)
            return ok(R.fail(HttpStatus.FORBIDDEN, "没有访问权限，请联系管理员授权"))
        }
        val errorId = ThreadLocalRandom.current().nextInt(10_000_000, 100_000_000).toString()
        LOG.errorf(exception, "发生未知异常, 错误编号: %s", errorId)
        return Response.status(Response.Status.INTERNAL_SERVER_ERROR)
            .type(MediaType.APPLICATION_JSON)
            .entity(R.fail<Void>("发生未知异常，请联系管理员 [错误编号: $errorId]"))
            .build()
    }

    companion object {
        private val LOG: Logger = Logger.getLogger(SaTokenExceptionMapper::class.java)

        private fun ok(r: R<Void>): Response = Response.ok(r).type(MediaType.APPLICATION_JSON).build()
    }
}