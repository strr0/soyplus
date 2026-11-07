package com.soy.common.web.exception

import com.soy.common.core.domain.R
import jakarta.validation.ConstraintViolationException
import jakarta.ws.rs.core.MediaType
import jakarta.ws.rs.core.Response
import jakarta.ws.rs.ext.ExceptionMapper
import jakarta.ws.rs.ext.Provider
import org.jboss.logging.Logger

/**
 * 参数校验异常（对齐 RuoYi constraintViolationException）：HTTP 200 + R.fail(拼接消息)。
 */
@Provider
open class ConstraintViolationExceptionMapper : ExceptionMapper<ConstraintViolationException> {

    override fun toResponse(e: ConstraintViolationException): Response {
        LOG.error(e.message)
        val message = e.constraintViolations.joinToString(", ") { it.message }
        return Response.ok(R.fail<Void>(message)).type(MediaType.APPLICATION_JSON).build()
    }

    companion object {
        private val LOG: Logger = Logger.getLogger(ConstraintViolationExceptionMapper::class.java)
    }
}