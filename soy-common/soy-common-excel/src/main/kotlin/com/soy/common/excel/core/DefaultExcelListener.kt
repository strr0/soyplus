package com.soy.common.excel.core

import cn.hutool.core.util.StrUtil
import com.soy.common.json.utils.JsonUtils
import io.quarkus.arc.Arc
import jakarta.validation.ConstraintViolationException
import jakarta.validation.Validator
import org.apache.fesod.sheet.context.AnalysisContext
import org.apache.fesod.sheet.event.AnalysisEventListener
import org.apache.fesod.sheet.exception.ExcelAnalysisException
import org.apache.fesod.sheet.exception.ExcelDataConvertException
import org.slf4j.LoggerFactory

/**
 * Excel 导入监听（对齐 RuoYi DefaultExcelListener，校验器经 Arc 容器获取）。
 */
class DefaultExcelListener<T> : AnalysisEventListener<T>, ExcelListener<T> {

    private var isValidate: Boolean = true
    private var headMap: Map<Int, String>? = null
    private val excelResult = DefaultExcelResult<T>()
    private var failFast: Boolean = true

    constructor()

    constructor(isValidate: Boolean) {
        this.isValidate = isValidate
    }

    constructor(isValidate: Boolean, failFast: Boolean) {
        this.isValidate = isValidate
        this.failFast = failFast
    }

    override fun onException(exception: Exception, context: AnalysisContext) {
        var errMsg: String? = null
        if (exception is ExcelDataConvertException) {
            val rowIndex = exception.rowIndex
            val columnIndex = exception.columnIndex
            errMsg = StrUtil.format(
                "第{}行-第{}列-表头{}: 解析异常<br/>",
                rowIndex + 1, columnIndex + 1, headMap?.get(columnIndex) ?: ""
            )
        }
        if (exception is ConstraintViolationException) {
            val constraintViolationsMsg = exception.constraintViolations.joinToString(", ") { it.message }
            errMsg = StrUtil.format("第{}行数据校验异常: {}", context.readRowHolder().rowIndex + 1, constraintViolationsMsg)
        }
        if (errMsg == null) {
            errMsg = StrUtil.format("第{}行数据异常: {}", context.readRowHolder().rowIndex + 1, exception.message)
            log.warn(errMsg, exception)
        }
        excelResult.errorList.add(errMsg)
        if (failFast) {
            throw ExcelAnalysisException(errMsg)
        }
    }

    override fun invokeHeadMap(headMap: Map<Int, String>, context: AnalysisContext) {
        this.headMap = headMap
        log.debug("解析到一条表头数据: {}", JsonUtils.toJsonString(headMap))
    }

    override fun invoke(data: T, context: AnalysisContext) {
        if (isValidate) {
            validate(data)
        }
        excelResult.list.add(data)
    }

    override fun doAfterAllAnalysed(context: AnalysisContext) {
        log.debug("所有数据解析完成！")
    }

    override fun getExcelResult(): ExcelResult<T> = excelResult

    private fun validate(data: T) {
        if (data == null) {
            throw RuntimeException("请求参数不能为空")
        }
        val validator = Arc.container().instance(Validator::class.java).get()
        val violations = validator.validate(data)
        if (violations.isNotEmpty()) {
            throw ConstraintViolationException("参数校验异常", violations)
        }
    }

    companion object {
        private val log = LoggerFactory.getLogger(DefaultExcelListener::class.java)
    }
}