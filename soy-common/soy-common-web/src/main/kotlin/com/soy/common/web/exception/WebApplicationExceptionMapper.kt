package com.soy.common.web.exception

import com.fasterxml.jackson.core.JsonProcessingException
import com.soy.common.core.constant.HttpStatus
import com.soy.common.core.domain.R
import jakarta.ws.rs.WebApplicationException
import jakarta.ws.rs.core.MediaType
import jakarta.ws.rs.core.Response
import jakarta.ws.rs.ext.ExceptionMapper
import jakarta.ws.rs.ext.Provider
import org.jboss.logging.Logger

/**
 * RESTEasy Reactive 会将请求体反序列化失败包装为 WebApplicationException(400)，
 * 此处解包后按 RuoYi 契约返回 R 信封。
 */
@Provider
open class WebApplicationExceptionMapper : ExceptionMapper<WebApplicationException> {

    override fun toResponse(e: WebApplicationException): Response {
        val status = e.response.status
        val cause = e.cause
        if (cause is JsonProcessingException) {
            LOG.errorf("发生 JSON 解析异常: %s", cause.message)
            return Response.ok(R.fail<Void>(HttpStatus.BAD_REQUEST, "请求数据格式错误"))
                .type(MediaType.APPLICATION_JSON).build()
        }
        if (status == HttpStatus.NOT_FOUND) {
            return Response.ok(R.fail<Void>(HttpStatus.NOT_FOUND, "请求地址不存在"))
                .type(MediaType.APPLICATION_JSON).build()
        }
        if (status == HttpStatus.BAD_METHOD) {
            return Response.ok(R.fail<Void>(HttpStatus.BAD_METHOD, e.message))
                .type(MediaType.APPLICATION_JSON).build()
        }
        if (status == HttpStatus.BAD_REQUEST) {
            return Response.ok(R.fail<Void>(HttpStatus.BAD_REQUEST, "请求参数格式错误"))
                .type(MediaType.APPLICATION_JSON).build()
        }
        LOG.errorf(e, "请求处理异常, HTTP %d", status)
        return Response.status(status)
            .type(MediaType.APPLICATION_JSON)
            .entity(R.fail<Void>("发生系统异常，请联系管理员"))
            .build()
    }

    companion object {
        private val LOG: Logger = Logger.getLogger(WebApplicationExceptionMapper::class.java)
    }
}