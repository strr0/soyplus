package com.soy.common.redis.interceptor

import cn.dev33.satoken.context.SaHolder
import com.soy.common.core.constant.GlobalConstants
import com.soy.common.core.exception.ServiceException
import com.soy.common.core.utils.StringUtils
import com.soy.common.redis.annotation.RateLimiter
import com.soy.common.redis.enums.LimitType
import com.soy.common.redis.utils.RedisUtils
import com.soy.common.satoken.utils.LoginHelper
import jakarta.annotation.Priority
import jakarta.interceptor.AroundInvoke
import jakarta.interceptor.Interceptor
import jakarta.interceptor.InvocationContext
import org.jboss.logging.Logger
import org.redisson.api.RateType

/**
 * 限流拦截器（对齐 RuoYi RateLimiterAspect）：Redisson RRateLimiter 令牌桶。
 * key 表达式以 #参数名 / #{#参数名} / #参数名.属性 简单解析替代 Spring SpEL。
 */
@RateLimiter
@Interceptor
@Priority(Interceptor.Priority.APPLICATION + 20)
open class RateLimiterInterceptor {

    @AroundInvoke
    fun aroundInvoke(ctx: InvocationContext): Any? {
        val rateLimiter = ctx.method.getAnnotation(RateLimiter::class.java) ?: return ctx.proceed()
        try {
            val combineKey = getCombineKey(rateLimiter, ctx)
            val rateType = if (rateLimiter.limitType == LimitType.CLUSTER) RateType.PER_CLIENT else RateType.OVERALL
            val number = RedisUtils.rateLimiter(combineKey, rateType, rateLimiter.count, rateLimiter.time, rateLimiter.timeout)
            if (number == -1L) {
                throw ServiceException(GuardMessages.resolve(rateLimiter.message))
            }
            LOG.info("限制令牌 => ${rateLimiter.count}, 剩余令牌 => $number, 缓存key => '$combineKey'")
        } catch (e: ServiceException) {
            throw e
        } catch (e: Exception) {
            throw RuntimeException("服务器限流异常，请稍候再试", e)
        }
        return ctx.proceed()
    }

    private fun getCombineKey(rateLimiter: RateLimiter, ctx: InvocationContext): String {
        var key = rateLimiter.key
        if (StringUtils.isNotBlank(key) && key.contains("#")) {
            key = resolveExpression(key, ctx)
        }
        val builder = StringBuilder(GlobalConstants.RATE_LIMIT_KEY)
        builder.append(SaHolder.getRequest().requestPath).append(StringUtils.COLON)
        when (rateLimiter.limitType) {
            LimitType.IP -> builder.append(LoginHelper.getClientIP()).append(StringUtils.COLON)
            LimitType.CLUSTER -> builder.append(RedisUtils.getClient().id).append(StringUtils.COLON)
            LimitType.DEFAULT -> {}
        }
        return builder.append(key).toString()
    }

    private fun resolveExpression(expression: String, ctx: InvocationContext): String {
        var expr = expression.trim()
        if (expr.startsWith("#{") && expr.endsWith("}")) {
            expr = expr.substring(2, expr.length - 1).trim()
        }
        if (!expr.startsWith("#")) {
            return expression
        }
        val parts = expr.substring(1).split(".")
        val index = ctx.method.parameters.indexOfFirst { it.name == parts[0] }
        if (index < 0) {
            throw ServiceException("限流key表达式解析失败: $expression")
        }
        var value: Any? = ctx.parameters[index]
        for (i in 1 until parts.size) {
            value = value?.let { readProperty(it, parts[i]) }
        }
        return value?.toString() ?: ""
    }

    private fun readProperty(target: Any, name: String): Any? {
        val capitalized = name.replaceFirstChar { it.uppercase() }
        val getter = target.javaClass.methods.firstOrNull {
            it.parameterCount == 0 && (it.name == "get$capitalized" || it.name == "is$capitalized" || it.name == name)
        } ?: return null
        return getter.invoke(target)
    }

    companion object {
        private val LOG: Logger = Logger.getLogger(RateLimiterInterceptor::class.java)
    }
}