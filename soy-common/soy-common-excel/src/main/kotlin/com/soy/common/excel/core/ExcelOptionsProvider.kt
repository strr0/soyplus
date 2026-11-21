package com.soy.common.excel.core

/**
 * Excel 下拉选项数据提供接口（对齐 RuoYi ExcelOptionsProvider）。
 */
interface ExcelOptionsProvider {
    /** 获取下拉选项数据。 */
    fun getOptions(): Set<String>
}