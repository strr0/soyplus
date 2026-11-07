package com.soy.common.web.exception

import com.soy.common.core.constant.HttpStatus
import com.soy.common.core.domain.R
import jakarta.ws.rs.BadRequestException
import jakarta.ws.rs.core.MediaType
import jakarta.ws.rs.core.Response
import jakarta.ws.rs.ext.ExceptionMapper
import jakarta.ws.rs.ext.Provider

/**
 * 请求参数/请求体格式错误（对齐 RuoYi handleHttpMessageNotReadableException）。
 */
@Provider
open class BadRequestExceptionMapper : ExceptionMapper<BadRequestException> {

    override fun toResponse(e: BadRequestException): Response =
        Response.ok(R.fail<Void>(HttpStatus.BAD_REQUEST, "请求参数格式错误"))
            .type(MediaType.APPLICATION_JSON)
            .build()
}