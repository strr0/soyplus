package com.soy.common.redis.interceptor

import cn.dev33.satoken.SaManager
import cn.dev33.satoken.context.SaHolder
import com.fasterxml.jackson.databind.ObjectMapper
import com.soy.common.core.constant.GlobalConstants
import com.soy.common.core.constant.HttpStatus
import com.soy.common.core.domain.R
import com.soy.common.core.exception.ServiceException
import com.soy.common.core.utils.StringUtils
import com.soy.common.redis.annotation.RepeatSubmit
import com.soy.common.redis.utils.RedisUtils
import io.quarkus.arc.Arc
import jakarta.annotation.Priority
import jakarta.interceptor.AroundInvoke
import jakarta.interceptor.Interceptor
import jakarta.interceptor.InvocationContext
import jakarta.ws.rs.core.HttpHeaders
import jakarta.ws.rs.core.Request
import jakarta.ws.rs.core.SecurityContext
import jakarta.ws.rs.core.UriInfo
import org.jboss.resteasy.reactive.multipart.FileUpload
import java.io.InputStream
import java.nio.charset.StandardCharsets
import java.security.MessageDigest
import java.time.Duration

/**
 * 防重复提交拦截器（对齐 RuoYi RepeatSubmitAspect，参考美团 GTIS 防重系统）：
 * 以 url + md5(token + 参数) 为键做 Redis setIfAbsent；
 * 业务成功保留键直至过期，业务失败或异常删除键允许重试。
 */
@RepeatSubmit
@Interceptor
@Priority(Interceptor.Priority.APPLICATION + 10)
open class RepeatSubmitInterceptor {

    @AroundInvoke
    fun aroundInvoke(ctx: InvocationContext): Any? {
        val repeatSubmit = ctx.method.getAnnotation(RepeatSubmit::class.java) ?: return ctx.proceed()
        val interval = repeatSubmit.timeUnit.toMillis(repeatSubmit.interval.toLong())
        if (interval < 1000) {
            throw ServiceException("重复提交间隔时间不能小于'1'秒")
        }
        val request = SaHolder.getRequest()
        val url = request.requestPath
        val nowParams = argsArrayToString(ctx.parameters)
        val submitKey = md5(
            StringUtils.trimToEmpty(request.getHeader(SaManager.getConfig().tokenName)) + StringUtils.COLON + nowParams
        )
        val cacheRepeatKey = GlobalConstants.REPEAT_SUBMIT_KEY + url + submitKey
        if (!RedisUtils.setObjectIfAbsent(cacheRepeatKey, "", Duration.ofMillis(interval))) {
            throw ServiceException(GuardMessages.resolve(repeatSubmit.message))
        }
        try {
            val result = ctx.proceed()
            if (result is R<*> && result.code != HttpStatus.SUCCESS) {
                RedisUtils.deleteObject(cacheRepeatKey)
            }
            return result
        } catch (e: Exception) {
            RedisUtils.deleteObject(cacheRepeatKey)
            throw e
        }
    }

    private fun argsArrayToString(args: Array<Any?>): String =
        args.filterNotNull()
            .filter { !isFilterObject(it) }
            .joinToString(" ") { serializeArg(it) }

    private fun serializeArg(arg: Any): String = try {
        MAPPER.writeValueAsString(arg)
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

    private fun md5(input: String): String {
        val digest = MessageDigest.getInstance("MD5").digest(input.toByteArray(StandardCharsets.UTF_8))
        return digest.joinToString("") { "%02x".format(it) }
    }

    companion object {
        private val MAPPER: ObjectMapper by lazy {
            Arc.container().instance(ObjectMapper::class.java).get()
        }
    }
}