package com.soy.common.log.annotation

import com.soy.common.log.enums.BusinessType
import com.soy.common.log.enums.OperatorType
import jakarta.enterprise.util.Nonbinding
import jakarta.interceptor.InterceptorBinding

/**
 * 操作日志注解（对齐 RuoYi @Log），由 LogInterceptor 拦截记录。
 * 所有成员 @Nonbinding：注解取值不影响拦截器绑定解析。
 */
@InterceptorBinding
@Target(AnnotationTarget.FUNCTION, AnnotationTarget.CLASS)
@Retention(AnnotationRetention.RUNTIME)
annotation class Log(
    @get:Nonbinding val title: String = "",
    @get:Nonbinding val businessType: BusinessType = BusinessType.OTHER,
    @get:Nonbinding val operatorType: OperatorType = OperatorType.MANAGE,
    @get:Nonbinding val isSaveRequestData: Boolean = true,
    @get:Nonbinding val isSaveResponseData: Boolean = true,
    @get:Nonbinding val excludeParamNames: Array<String> = [],
)