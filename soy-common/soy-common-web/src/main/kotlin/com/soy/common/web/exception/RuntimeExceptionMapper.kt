package com.soy.common.web.exception

import com.soy.common.core.domain.R
import jakarta.ws.rs.core.MediaType
import jakarta.ws.rs.core.Response
import jakarta.ws.rs.ext.ExceptionMapper
import jakarta.ws.rs.ext.Provider
import org.jboss.logging.Logger
import java.util.concurrent.ThreadLocalRandom

/**
 * 未知运行时异常（对齐 RuoYi handleRuntimeException）：HTTP 500 + 错误编号。
 */
@Provider
open class RuntimeExceptionMapper : ExceptionMapper<RuntimeException> {

    override fun toResponse(e: RuntimeException): Response {
        val errorId = ThreadLocalRandom.current().nextInt(10_000_000, 100_000_000).toString()
        LOG.errorf(e, "发生未知异常, 错误编号: %s", errorId)
        return Response.status(Response.Status.INTERNAL_SERVER_ERROR)
            .type(MediaType.APPLICATION_JSON)
            .entity(R.fail<Void>("发生未知异常，请联系管理员 [错误编号: $errorId]"))
            .build()
    }

    companion object {
        private val LOG: Logger = Logger.getLogger(RuntimeExceptionMapper::class.java)
    }
}