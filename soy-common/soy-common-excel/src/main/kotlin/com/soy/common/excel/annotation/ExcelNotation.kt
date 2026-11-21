package com.soy.common.excel.annotation

/**
 * 批注，此注解仅用于单表头，不支持多层级表头（对齐 RuoYi ExcelNotation）。
 */
@Target(AnnotationTarget.FIELD)
@Retention(AnnotationRetention.RUNTIME)
annotation class ExcelNotation(
    /** 批注内容 */
    val value: String = "",
)