package com.soy.common.core.xss

import jakarta.validation.Constraint
import jakarta.validation.Payload
import kotlin.reflect.KClass

/**
 * 自定义 XSS 校验注解（对齐 RuoYi @Xss），拒绝包含 HTML 标签的字符串。
 */
@Retention(AnnotationRetention.RUNTIME)
@Target(
    AnnotationTarget.FUNCTION,
    AnnotationTarget.FIELD,
    AnnotationTarget.CONSTRUCTOR,
    AnnotationTarget.VALUE_PARAMETER,
    AnnotationTarget.PROPERTY_GETTER,
)
@Constraint(validatedBy = [XssValidator::class])
annotation class Xss(
    val message: String = "不允许任何脚本运行",
    val groups: Array<KClass<*>> = [],
    val payload: Array<KClass<out Payload>> = [],
)