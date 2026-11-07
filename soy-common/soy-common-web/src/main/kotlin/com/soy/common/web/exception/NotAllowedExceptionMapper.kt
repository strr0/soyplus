package com.soy.common.web.exception

import com.soy.common.core.constant.HttpStatus
import com.soy.common.core.domain.R
import jakarta.ws.rs.NotAllowedException
import jakarta.ws.rs.core.MediaType
import jakarta.ws.rs.core.Response
import jakarta.ws.rs.ext.ExceptionMapper
import jakarta.ws.rs.ext.Provider

/**
 * 请求方式不支持（对齐 RuoYi handleHttpRequestMethodNotSupported）。
 */
@Provider
open class NotAllowedExceptionMapper : ExceptionMapper<NotAllowedException> {

    override fun toResponse(e: NotAllowedException): Response =
        Response.ok(R.fail<Void>(HttpStatus.BAD_METHOD, e.message))
            .type(MediaType.APPLICATION_JSON)
            .build()
}