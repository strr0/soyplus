package com.soy.common.excel.annotation

import com.soy.common.core.utils.StringUtils

/**
 * 字典格式化（对齐 RuoYi ExcelDictFormat）。
 */
@Target(AnnotationTarget.FIELD)
@Retention(AnnotationRetention.RUNTIME)
annotation class ExcelDictFormat(
    /** 字典类型 type 值 (如: sys_user_gender) */
    val dictType: String = "",
    /** 读取内容转表达式 (如: 0=男,1=女,2=未知) */
    val readConverterExp: String = "",
    /** 分隔符，读取字符串组内容 */
    val separator: String = StringUtils.SEPARATOR,
)