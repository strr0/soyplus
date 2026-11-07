package com.soy.common.web.xss

import com.soy.common.core.utils.AntPathMatcher
import com.soy.common.core.utils.XssUtil
import jakarta.annotation.Priority
import jakarta.ws.rs.container.ContainerRequestContext
import jakarta.ws.rs.container.ContainerRequestFilter
import jakarta.ws.rs.core.HttpHeaders
import jakarta.ws.rs.core.MediaType
import jakarta.ws.rs.ext.Provider
import org.eclipse.microprofile.config.inject.ConfigProperty
import java.io.ByteArrayInputStream
import java.nio.charset.StandardCharsets

/**
 * XSS 请求体过滤（对齐 RuoYi XssFilter + XssHttpServletRequestWrapper 的 JSON 分支）：
 * 非 GET/DELETE 且未命中排除路径的 JSON 请求，在反序列化前清洗请求体中的 HTML 标签。
 * 查询/表单参数由 XssParamConverterProvider 清洗。
 */
@Provider
@Priority(1)
open class XssRequestFilter(
    @ConfigProperty(name = "xss.enabled", defaultValue = "true") private val enabled: Boolean,
    @ConfigProperty(name = "xss.exclude-urls", defaultValue = "") private val excludeUrls: List<String>,
) : ContainerRequestFilter {

    override fun filter(requestContext: ContainerRequestContext) {
        if (!XssGuard.shouldClean(enabled, excludeUrls, requestContext.method, requestContext.uriInfo.path)) {
            return
        }
        val contentType = requestContext.getHeaderString(HttpHeaders.CONTENT_TYPE) ?: return
        if (!contentType.startsWith(MediaType.APPLICATION_JSON, ignoreCase = true)) {
            return
        }
        val body = requestContext.entityStream.readBytes()
        if (body.isEmpty()) {
            return
        }
        val cleaned = XssUtil.cleanHtmlTag(String(body, StandardCharsets.UTF_8)).trim()
        requestContext.entityStream = ByteArrayInputStream(cleaned.toByteArray(StandardCharsets.UTF_8))
    }
}

internal object XssGuard {

    fun shouldClean(enabled: Boolean, excludeUrls: List<String>, method: String?, path: String?): Boolean {
        if (!enabled) {
            return false
        }
        if (method == null || method.equals("GET", ignoreCase = true) || method.equals("DELETE", ignoreCase = true)) {
            return false
        }
        val normalized = path?.let { if (it.startsWith("/")) it else "/$it" }
        return !AntPathMatcher.matches(normalized, excludeUrls)
    }
}