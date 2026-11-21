package com.soy.common.excel.core

/**
 * excel 返回对象（对齐 RuoYi ExcelResult）。
 */
interface ExcelResult<T> {
    /** 对象列表 */
    val list: List<T>

    /** 错误列表 */
    val errorList: List<String>

    /** 导入回执 */
    val analysis: String
}