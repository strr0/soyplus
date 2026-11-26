package com.soy.common.log.interceptor

import cn.dev33.satoken.context.SaHolder
import com.fasterxml.jackson.databind.ObjectMapper
import com.soy.common.core.constant.SystemConstants
import com.soy.common.core.utils.StringUtils
import com.soy.common.log.annotation.Log
import com.soy.common.log.enums.BusinessStatus
import com.soy.common.log.event.OperLogEvent
import com.soy.common.satoken.utils.LoginHelper
import com.soy.system.api.model.LoginUser
import io.quarkus.arc.Arc
import jakarta.annotation.Priority
import jakarta.enterprise.event.Event
import jakarta.inject.Inject
import jakarta.interceptor.AroundInvoke
import jakarta.interceptor.Interceptor
import jakarta.interceptor.InvocationContext
import jakarta.ws.rs.core.HttpHeaders
import jakarta.ws.rs.core.Request
import jakarta.ws.rs.core.Response
import jakarta.ws.rs.core.SecurityContext
import jakarta.ws.rs.core.UriInfo
import org.jboss.logging.Logger
import org.jboss.resteasy.reactive.multipart.FileUpload
import java.io.InputStream
import java.time.LocalDateTime

/**
 * 操作日志拦截器（对齐 RuoYi LogAspect）：请求线程内采集上下文，CDI 异步事件落库。
 */
@Log
@Interceptor
@Priority(Interceptor.Priority.APPLICATION)
open class LogInterceptor {

    @Inject
    lateinit var operLogEvents: Event<OperLogEvent>

    @AroundInvoke
    fun aroundInvoke(ctx: InvocationContext): Any? {
        val start = System.nanoTime()
        var result: Any? = null
        var error: Exception? = null
        try {
            result = ctx.proceed()
            return result
        } catch (e: Exception) {
            error = e
            throw e
        } finally {
            try {
                handleLog(ctx, error, result, (System.nanoTime() - start) / 1_000_000)
            } catch (e: Exception) {
                LOG.error("记录操作日志异常", e)
            }
        }
    }

    private fun handleLog(ctx: InvocationContext, e: Exception?, result: Any?, costTime: Long) {
        val log = ctx.method.getAnnotation(Log::class.java) ?: return
        val request = SaHolder.getRequest()
        val event = OperLogEvent(
            status = BusinessStatus.SUCCESS.ordinal,
            operIp = LoginHelper.getClientIP(),
            operUrl = limit(request.requestPath, MAX_URL_LENGTH),
            clientKey = limit(request.getHeader(LoginHelper.CLIENT_KEY), MAX_CLIENT_KEY_LENGTH),
            requestMethod = request.method,
            method = "${ctx.method.declaringClass.name}.${ctx.method.name}()",
            businessType = log.businessType.ordinal,
            title = log.title,
            operatorType = log.operatorType.ordinal,
            operTime = LocalDateTime.now(),
            costTime = costTime,
        )
        val loginUser = LoginHelper.getLoginUser<LoginUser>()
        if (loginUser != null) {
            event.operName = loginUser.username
            event.userId = loginUser.userId
            event.deptId = loginUser.deptId
            event.deptName = loginUser.deptName
            event.deviceType = loginUser.deviceType
            event.browser = loginUser.browser
            event.os = loginUser.os
            if (StringUtils.isBlank(event.clientKey)) {
                event.clientKey = loginUser.clientKey
            }
        }
        if (e != null) {
            event.status = BusinessStatus.FAIL.ordinal
            event.errorMsg = limit(e.message, MAX_CONTENT_LENGTH)
        }
        if (log.isSaveRequestData) {
            setRequestValue(ctx, event, log.excludeParamNames)
        }
        if (log.isSaveResponseData && result != null) {
            event.jsonResult = if (result is Response) {
                """{"status":${result.status}}"""
            } else {
                limit(MAPPER.writeValueAsString(result), MAX_CONTENT_LENGTH)
            }
        }
        operLogEvents.fireAsync(event)
    }

    private fun setRequestValue(ctx: InvocationContext, event: OperLogEvent, excludeParamNames: Array<String>) {
        val paramsMap = SaHolder.getRequest().paramMap.toMutableMap()
        if (paramsMap.isEmpty() && event.requestMethod in BODY_METHODS) {
            event.operParam = limit(argsArrayToString(ctx.parameters, excludeParamNames), MAX_CONTENT_LENGTH)
        } else {
            SystemConstants.EXCLUDE_PROPERTIES.forEach { paramsMap.remove(it) }
            excludeParamNames.forEach { paramsMap.remove(it) }
            event.operParam = limit(MAPPER.writeValueAsString(paramsMap), MAX_CONTENT_LENGTH)
        }
    }

    private fun argsArrayToString(args: Array<Any?>, excludeParamNames: Array<String>): String {
        val exclude = excludeParamNames + SystemConstants.EXCLUDE_PROPERTIES
        return args.filterNotNull()
            .filter { !isFilterObject(it) }
            .joinToString(" ") { serializeArg(it, exclude) }
    }

    private fun serializeArg(arg: Any, exclude: Array<String>): String = try {
        @Suppress("UNCHECKED_CAST")
        val map = MAPPER.convertValue(arg, MutableMap::class.java) as MutableMap<String, Any?>
        exclude.forEach { map.remove(it) }
        MAPPER.writeValueAsString(map)
    } catch (e: Exception) {
        arg.toString()
    }

    private fun isFilterObject(o: Any): Boolean = when (o) {
        is UriInfo, is HttpHeaders, is Request, is SecurityContext, is InputStream, is FileUpload -> true
        is Collection<*> -> o.any { it != null && isFilterObject(it) }
        is Map<*, *> -> o.values.any { it != null && isFilterObject(it) }
        is Array<*> -> o.any { it != null && isFilterObject(it) }
        else -> false
    }

    private fun limit(value: String?, maxLength: Int): String? =
        value?.let { if (it.length <= maxLength) it else it.substring(0, maxLength) }

    companion object {
        private val LOG: Logger = Logger.getLogger(LogInterceptor::class.java)
        private const val MAX_URL_LENGTH = 255
        private const val MAX_CLIENT_KEY_LENGTH = 32
        private const val MAX_CONTENT_LENGTH = 3800
        private val BODY_METHODS = setOf("PUT", "POST", "DELETE")

        private val MAPPER: ObjectMapper by lazy {
            Arc.container().instance(ObjectMapper::class.java).get()
        }
    }
}