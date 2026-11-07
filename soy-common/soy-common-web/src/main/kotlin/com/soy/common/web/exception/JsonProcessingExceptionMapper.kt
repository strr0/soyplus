package com.soy.common.web.exception

import com.fasterxml.jackson.core.JsonProcessingException
import com.soy.common.core.constant.HttpStatus
import com.soy.common.core.domain.R
import jakarta.ws.rs.core.MediaType
import jakarta.ws.rs.core.Response
import jakarta.ws.rs.ext.ExceptionMapper
import jakarta.ws.rs.ext.Provider
import org.jboss.logging.Logger

/**
 * JSON 解析异常（对齐 RuoYi handleJsonParseException）。
 */
@Provider
open class JsonProcessingExceptionMapper : ExceptionMapper<JsonProcessingException> {

    override fun toResponse(e: JsonProcessingException): Response {
        LOG.errorf("发生 JSON 解析异常: %s", e.message)
        return Response.ok(R.fail<Void>(HttpStatus.BAD_REQUEST, "请求数据格式错误"))
            .type(MediaType.APPLICATION_JSON)
            .build()
    }

    companion object {
        private val LOG: Logger = Logger.getLogger(JsonProcessingExceptionMapper::class.java)
    }
}