package com.soy.common.satoken.context

import cn.dev33.satoken.SaManager
import cn.dev33.satoken.context.model.SaRequest
import cn.dev33.satoken.util.SaFoxUtil
import org.jboss.resteasy.reactive.server.core.CurrentRequestManager
import org.jboss.resteasy.reactive.server.core.ResteasyReactiveRequestContext

/**
 * SaRequest 适配 quarkus-rest（RESTEasy Reactive）。
 * 移植自 quarkiverse/quarkus-sa-token 的 SaRequestForResteasy，升级至 sa-token 1.46 接口。
 */
class SaRequestForQuarkus : SaRequest {

    private val context: ResteasyReactiveRequestContext = CurrentRequestManager.get()

    override fun getSource(): Any = context

    override fun getParam(name: String): String? {
        var value: Any? = context.getQueryParameter(name, true, false)
        if (value == null) {
            value = context.getFormParameter(name, true, true)
        }
        return value?.toString()
    }

    override fun getParamNames(): Collection<String> {
        val names = LinkedHashSet(context.uriInfo.queryParameters.keys)
        context.formData?.forEach { names.add(it) }
        return names
    }

    override fun getParamMap(): Map<String, String> {
        val map = LinkedHashMap<String, String>()
        val formData = context.formData
        if (formData != null) {
            for (name in formData) {
                val value = formData.getFirst(name)
                if (value != null && !value.isFileItem) {
                    map[name] = value.value
                }
            }
        }
        context.uriInfo.queryParameters.forEach { (k, v) ->
            if (v.isNotEmpty()) {
                map[k] = v[0]
            }
        }
        return map
    }

    override fun getHeader(name: String): String? = context.getHeader(name, true)?.toString()

    override fun getCookieValue(name: String): String? = context.getCookieParameter(name)

    override fun getCookieFirstValue(name: String): String? = context.getCookieParameter(name)

    override fun getCookieLastValue(name: String): String? = context.getCookieParameter(name)

    override fun getRequestPath(): String = context.path

    override fun getUrl(): String {
        val currDomain = SaManager.getConfig().currDomain
        if (!SaFoxUtil.isEmpty(currDomain)) {
            return currDomain + requestPath
        }
        return context.uriInfo.absolutePath.toString()
    }

    override fun getMethod(): String = context.method

    override fun getHost(): String =
        getHeader("Host") ?: requireNotNull(context.uriInfo.absolutePath.host)

    override fun forward(path: String): Any =
        throw UnsupportedOperationException("forward is not supported by the Quarkus sa-token context")
}