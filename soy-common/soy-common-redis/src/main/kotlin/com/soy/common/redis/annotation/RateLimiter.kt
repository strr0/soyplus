package com.soy.common.redis.annotation

import com.soy.common.redis.enums.LimitType
import jakarta.enterprise.util.Nonbinding
import jakarta.interceptor.InterceptorBinding

/**
 * 限流注解（对齐 RuoYi @RateLimiter），由 RateLimiterInterceptor 拦截。
 * key 支持 #参数名 / #{#参数名} / #参数名.属性 形式的简单表达式（替代 Spring SpEL）。
 */
@InterceptorBinding
@Target(AnnotationTarget.FUNCTION, AnnotationTarget.CLASS)
@Retention(AnnotationRetention.RUNTIME)
annotation class RateLimiter(
    /** 限流 key，支持 #参数名 表达式动态取值。 */
    @get:Nonbinding val key: String = "",
    /** 限流时间，单位秒。 */
    @get:Nonbinding val time: Int = 60,
    /** 限流次数。 */
    @get:Nonbinding val count: Int = 100,
    /** 限流类型。 */
    @get:Nonbinding val limitType: LimitType = LimitType.DEFAULT,
    /** 提示消息，{code} 形式走内置文案。 */
    @get:Nonbinding val message: String = "{rate.limiter.message}",
    /** 限流策略超时时间（秒），默认一天。 */
    @get:Nonbinding val timeout: Int = 86400,
)