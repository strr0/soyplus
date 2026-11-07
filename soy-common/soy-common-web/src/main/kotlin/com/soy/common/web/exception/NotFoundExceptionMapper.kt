package com.soy.common.web.exception

import com.soy.common.core.constant.HttpStatus
import com.soy.common.core.domain.R
import jakarta.ws.rs.NotFoundException
import jakarta.ws.rs.core.MediaType
import jakarta.ws.rs.core.Response
import jakarta.ws.rs.ext.ExceptionMapper
import jakarta.ws.rs.ext.Provider

/**
 * 路由不存在（对齐 RuoYi handleNoHandlerFoundException）。
 */
@Provider
open class NotFoundExceptionMapper : ExceptionMapper<NotFoundException> {

    override fun toResponse(e: NotFoundException): Response =
        Response.ok(R.fail<Void>(HttpStatus.NOT_FOUND, "请求地址不存在"))
            .type(MediaType.APPLICATION_JSON)
            .build()
}