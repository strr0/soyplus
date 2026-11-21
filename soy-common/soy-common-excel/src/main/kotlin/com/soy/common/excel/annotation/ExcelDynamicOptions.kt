package com.soy.common.excel.annotation

import com.soy.common.excel.core.ExcelOptionsProvider
import kotlin.reflect.KClass

/**
 * Excel 动态下拉选项注解（对齐 RuoYi ExcelDynamicOptions）。
 */
@Target(AnnotationTarget.FIELD)
@Retention(AnnotationRetention.RUNTIME)
annotation class ExcelDynamicOptions(
    /** 提供者类，ExcelOptionsProvider 接口实现类 */
    val providerClass: KClass<out ExcelOptionsProvider>,
)