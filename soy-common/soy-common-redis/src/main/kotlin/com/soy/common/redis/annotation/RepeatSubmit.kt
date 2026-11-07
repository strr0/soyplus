package com.soy.common.redis.annotation

import jakarta.enterprise.util.Nonbinding
import jakarta.interceptor.InterceptorBinding
import java.util.concurrent.TimeUnit

/**
 * 防重复提交注解（对齐 RuoYi @RepeatSubmit），由 RepeatSubmitInterceptor 拦截。
 */
@InterceptorBinding
@Target(AnnotationTarget.FUNCTION, AnnotationTarget.CLASS)
@Retention(AnnotationRetention.RUNTIME)
annotation class RepeatSubmit(
    /** 间隔时间，小于此时间视为重复提交。 */
    @get:Nonbinding val interval: Int = 5000,
    /** 间隔时间单位。 */
    @get:Nonbinding val timeUnit: TimeUnit = TimeUnit.MILLISECONDS,
    /** 提示消息，{code} 形式走内置文案。 */
    @get:Nonbinding val message: String = "{repeat.submit.message}",
)