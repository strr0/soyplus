package com.soy.common.web.exception

import com.soy.common.core.domain.R
import jakarta.ws.rs.core.MediaType
import jakarta.ws.rs.core.Response
import jakarta.ws.rs.ext.ExceptionMapper
import jakarta.ws.rs.ext.Provider
import org.jboss.logging.Logger
import java.util.concurrent.ThreadLocalRandom

/**
 * 兜底系统异常（对齐 RuoYi handleException）：HTTP 200 + 错误编号。
 */
@Provider
open class GlobalExceptionMapper : ExceptionMapper<Exception> {

    override fun toResponse(e: Exception): Response {
        val errorId = ThreadLocalRandom.current().nextInt(10_000_000, 100_000_000).toString()
        LOG.errorf(e, "发生系统异常, 错误编号: %s", errorId)
        return Response.ok(R.fail<Void>("发生系统异常，请联系管理员 [错误编号: $errorId]"))
            .type(MediaType.APPLICATION_JSON)
            .build()
    }

    companion object {
        private val LOG: Logger = Logger.getLogger(GlobalExceptionMapper::class.java)
    }
}