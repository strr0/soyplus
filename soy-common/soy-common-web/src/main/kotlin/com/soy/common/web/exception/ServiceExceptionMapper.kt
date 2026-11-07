package com.soy.common.web.exception

import com.soy.common.core.domain.R
import com.soy.common.core.exception.ServiceException
import jakarta.ws.rs.core.MediaType
import jakarta.ws.rs.core.Response
import jakarta.ws.rs.ext.ExceptionMapper
import jakarta.ws.rs.ext.Provider
import org.jboss.logging.Logger

/**
 * 业务异常（对齐 RuoYi GlobalExceptionHandler.handleServiceException）：HTTP 200 + R 信封。
 */
@Provider
open class ServiceExceptionMapper : ExceptionMapper<ServiceException> {

    override fun toResponse(e: ServiceException): Response {
        LOG.error(e.message)
        val code = e.getCode()
        val r: R<Void> = if (code != null) R.fail(code, e.message) else R.fail(e.message)
        return Response.ok(r).type(MediaType.APPLICATION_JSON).build()
    }

    companion object {
        private val LOG: Logger = Logger.getLogger(ServiceExceptionMapper::class.java)
    }
}