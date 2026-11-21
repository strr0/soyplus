package com.soy.common.json.validate

import jakarta.validation.Constraint
import jakarta.validation.Payload
import java.lang.annotation.Documented
import kotlin.reflect.KClass

/**
 * JSON 格式校验注解（对齐 RuoYi JsonPattern）。
 */
@Documented
@Target(AnnotationTarget.FIELD, AnnotationTarget.FUNCTION)
@Retention(AnnotationRetention.RUNTIME)
@Constraint(validatedBy = [JsonPatternValidator::class])
annotation class JsonPattern(
    val type: JsonType = JsonType.ANY,
    val message: String = "不是有效的 JSON 格式",
    val groups: Array<KClass<*>> = [],
    val payload: Array<KClass<out Payload>> = [],
)