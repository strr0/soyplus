package com.soy.common.excel.annotation

import kotlin.reflect.KClass

/**
 * 枚举格式化（对齐 RuoYi ExcelEnumFormat）。
 */
@Target(AnnotationTarget.FIELD)
@Retention(AnnotationRetention.RUNTIME)
annotation class ExcelEnumFormat(
    /** 字典枚举类型 */
    val enumClass: KClass<out Enum<*>>,
    /** 枚举类中对应的 code 属性名称，默认为 code */
    val codeField: String = "code",
    /** 枚举类中对应的 text 属性名称，默认为 text */
    val textField: String = "text",
)