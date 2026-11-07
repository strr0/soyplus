package com.soy.common.web.xss

import com.soy.common.core.utils.XssUtil
import jakarta.ws.rs.FormParam
import jakarta.ws.rs.QueryParam
import jakarta.ws.rs.ext.ParamConverter
import jakarta.ws.rs.ext.ParamConverterProvider
import jakarta.ws.rs.ext.Provider
import org.eclipse.microprofile.config.inject.ConfigProperty
import org.jboss.resteasy.reactive.RestForm
import org.jboss.resteasy.reactive.server.core.CurrentRequestManager
import java.lang.reflect.Type

/**
 * XSS 参数清洗（对齐 RuoYi XssHttpServletRequestWrapper 的 getParameter 系列）：
 * 仅处理 @QueryParam/@FormParam 字符串参数，GET/DELETE 与排除路径放行。
 */
@Provider
open class XssParamConverterProvider(
    @ConfigProperty(name = "xss.enabled", defaultValue = "true") private val enabled: Boolean,
    @ConfigProperty(name = "xss.exclude-urls", defaultValue = "") private val excludeUrls: List<String>,
) : ParamConverterProvider {

    @Suppress("UNCHECKED_CAST")
    override fun <T : Any> getConverter(rawType: Class<T>, genericType: Type, annotations: Array<Annotation>): ParamConverter<T>? {
        if (rawType != String::class.java) {
            return null
        }
        if (annotations.none { it is QueryParam || it is FormParam || it is RestForm }) {
            return null
        }
        return object : ParamConverter<String> {
            override fun fromString(value: String?): String? {
                if (value == null) {
                    return null
                }
                val context = CurrentRequestManager.get() ?: return value
                if (!XssGuard.shouldClean(enabled, excludeUrls, context.method, context.path)) {
                    return value
                }
                return XssUtil.cleanHtmlTag(value).trim()
            }

            override fun toString(value: String?): String? = value
        } as ParamConverter<T>
    }
}