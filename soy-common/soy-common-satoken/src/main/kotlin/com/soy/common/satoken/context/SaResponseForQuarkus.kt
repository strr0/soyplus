package com.soy.common.satoken.context

import cn.dev33.satoken.context.model.SaResponse
import jakarta.ws.rs.core.Response
import org.jboss.resteasy.reactive.server.core.CurrentRequestManager
import org.jboss.resteasy.reactive.server.spi.ServerHttpResponse

/**
 * SaResponse 适配 quarkus-rest。移植自 quarkus-sa-token SaResponseForResteasy。
 */
class SaResponseForQuarkus : SaResponse {

    private val response: ServerHttpResponse = CurrentRequestManager.get().serverResponse()

    override fun getSource(): Any = response

    override fun setStatus(sc: Int): SaResponse {
        response.setStatusCode(sc)
        return this
    }

    override fun setHeader(name: String, value: String): SaResponse {
        response.setResponseHeader(name, value)
        return this
    }

    override fun addHeader(name: String, value: String): SaResponse {
        response.addResponseHeader(name, value)
        return this
    }

    override fun redirect(url: String): Any? {
        response.setStatusCode(Response.Status.FOUND.statusCode)
        response.setResponseHeader("Location", url)
        return null
    }
}