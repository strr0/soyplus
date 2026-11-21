package com.soy.common.excel.core

import cn.hutool.core.util.StrUtil

/**
 * 默认 excel 返回对象（对齐 RuoYi DefaultExcelResult）。
 */
class DefaultExcelResult<T> : ExcelResult<T> {

    override var list: MutableList<T> = mutableListOf()
    override var errorList: MutableList<String> = mutableListOf()

    constructor()

    constructor(list: MutableList<T>, errorList: MutableList<String>) {
        this.list = list
        this.errorList = errorList
    }

    constructor(excelResult: ExcelResult<T>) {
        this.list = excelResult.list.toMutableList()
        this.errorList = excelResult.errorList.toMutableList()
    }

    override val analysis: String
        get() {
            val successCount = list.size
            val errorCount = errorList.size
            return when {
                successCount == 0 -> "读取失败，未解析到数据"
                errorCount == 0 -> StrUtil.format("恭喜您，全部读取成功！共{}条", successCount)
                else -> StrUtil.format("共{}条，成功导入{}条，错误{}条", successCount + errorCount, successCount, errorCount)
            }
        }
}