package com.soy.common.mybatis.handler

import cn.dev33.satoken.exception.NotLoginException
import com.soy.common.core.constant.HttpStatus
import com.soy.common.core.domain.R
import jakarta.ws.rs.core.Response
import jakarta.ws.rs.ext.ExceptionMapper
import jakarta.ws.rs.ext.Provider
import org.apache.ibatis.exceptions.PersistenceException
import org.jboss.logging.Logger
import java.sql.SQLException
import java.sql.SQLIntegrityConstraintViolationException

/**
 * MyBatis 异常处理（对齐 RuoYi MybatisExceptionHandler：HTTP 200 + body code）。
 * Quarkus 无 Spring 异常翻译，直接识别 cause 链中的约束冲突。
 */
@Provider
open class MybatisExceptionMapper : ExceptionMapper<PersistenceException> {

    override fun toResponse(e: PersistenceException): Response {
        if (findCause(e, SQLIntegrityConstraintViolationException::class.java) != null || isConstraintViolation(e)) {
            LOG.errorf("数据库中已存在记录: %s", e.message)
            return ok(R.fail<Void>(HttpStatus.CONFLICT, "数据库中已存在该记录，请联系管理员确认"))
        }
        if (rootCause(e) is NotLoginException) {
            LOG.errorf("认证失败，无法访问系统资源: %s", e.message)
            return ok(R.fail<Void>(HttpStatus.UNAUTHORIZED, "认证失败，无法访问系统资源"))
        }
        LOG.error("Mybatis系统异常", e)
        return ok(R.fail<Void>(HttpStatus.ERROR, e.message))
    }

    private fun ok(body: R<Void>): Response = Response.status(Response.Status.OK).entity(body).build()

    private fun isConstraintViolation(e: Throwable): Boolean {
        val sql = findCause(e, SQLException::class.java) as SQLException?
        return sql != null && sql.sqlState != null && sql.sqlState.startsWith("23")
    }

    companion object {
        private val LOG: Logger = Logger.getLogger(MybatisExceptionMapper::class.java)

        private fun rootCause(e: Throwable): Throwable {
            var t = e
            while (t.cause != null && t.cause !== t) {
                t = t.cause!!
            }
            return t
        }

        private fun findCause(e: Throwable, clazz: Class<out Throwable>): Throwable? {
            var t: Throwable? = e
            while (t != null && t !== t.cause) {
                if (clazz.isInstance(t)) {
                    return t
                }
                t = t.cause
            }
            return null
        }
    }
}