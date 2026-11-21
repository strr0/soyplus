package com.soy.common.excel.core

import org.apache.fesod.sheet.read.listener.ReadListener

/**
 * Excel 导入监听（对齐 RuoYi ExcelListener）。
 */
interface ExcelListener<T> : ReadListener<T> {
    /** 获取 Excel 导入结果。 */
    fun getExcelResult(): ExcelResult<T>
}