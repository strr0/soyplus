package com.soy.common.excel.core

import cn.hutool.core.convert.Convert
import cn.hutool.core.util.StrUtil
import com.soy.common.core.exception.ServiceException

/**
 * Excel 下拉可选项（对齐 RuoYi DropDownOptions）。
 * 注意：为确保下拉框解析正确，传值务必使用 createOptionValue() 做为值的拼接。
 */
class DropDownOptions(
    /** 一级下拉所在列 index，从 0 开始算 */
    var index: Int = 0,
    /** 二级下拉所在的 index，从 0 开始算，不能与一级相同 */
    var nextIndex: Int = 0,
    /** 一级下拉所包含的数据 */
    var options: MutableList<String> = mutableListOf(),
    /** 二级下拉所包含的数据 Map，以每一个一级选项值为 Key，每个一级选项对应的二级数据为 Value */
    var nextOptions: MutableMap<String, MutableList<String>> = mutableMapOf(),
) {

    constructor(index: Int, options: MutableList<String>) : this(
        index = index, nextIndex = 0, options = options, nextOptions = mutableMapOf()
    )

    companion object {
        private const val DELIMITER = "_"
        private const val OPTION_PART_REGEX = "^[A-Za-z0-9\\u4e00-\\u9fa5]+$"
        private const val EXCEL_NAME_REGEX = "^[A-Za-z_\\u4e00-\\u9fa5][A-Za-z0-9_\\u4e00-\\u9fa5]*$"
        private const val CELL_REFERENCE_REGEX = "^[A-Za-z]{1,3}[1-9][0-9]*$"

        /**
         * 创建每个选项可选值。不能以数字、特殊符号开头，选项中不可以包含任何运算符号。
         */
        @JvmStatic
        fun createOptionValue(vararg vars: Any?): String {
            val sb = StringBuilder()
            for (i in vars.indices) {
                val v = StrUtil.trimToEmpty(Convert.toStr(vars[i]))
                if (!v.matches(Regex(OPTION_PART_REGEX))) {
                    throw ServiceException("选项数据不符合规则，仅允许使用中英文字符以及数字")
                }
                sb.append(v)
                if (i < vars.size - 1) {
                    sb.append(DELIMITER)
                }
            }
            val optionValue = sb.toString()
            validateOptionValue(optionValue)
            return optionValue
        }

        /**
         * 校验级联下拉选项值是否可作为 Excel 名称管理器名称。
         */
        @JvmStatic
        fun validateOptionValue(optionValue: String) {
            if (StrUtil.isBlank(optionValue)) {
                throw ServiceException("选项数据不能为空")
            }
            if (optionValue.matches(Regex("^[0-9].*"))) {
                throw ServiceException("禁止以数字开头")
            }
            if (!optionValue.matches(Regex(EXCEL_NAME_REGEX))) {
                throw ServiceException("选项数据不符合Excel名称规则，仅允许中英文、数字或下划线，且不能以数字开头")
            }
            if (optionValue.matches(Regex(CELL_REFERENCE_REGEX))) {
                throw ServiceException("选项数据不能为Excel单元格引用")
            }
        }

        /**
         * 将处理后合理的可选值解析为原始的参数。
         */
        @JvmStatic
        fun analyzeOptionValue(option: String): List<String> = StrUtil.split(option, DELIMITER, true, true)

        /**
         * 创建级联下拉选项。
         */
        @JvmStatic
        fun <T> buildLinkedOptions(
            parentList: List<T>,
            parentIndex: Int,
            sonList: List<T>,
            sonIndex: Int,
            parentHowToGetIdFunction: (T) -> Number,
            sonHowToGetParentIdFunction: (T) -> Number,
            howToBuildEveryOption: (T) -> String,
        ): DropDownOptions {
            val result = DropDownOptions()
            result.index = parentIndex
            result.options = parentList.map(howToBuildEveryOption).toMutableList()
            val sonOptions = HashMap<String, MutableList<String>>()
            val parentGroupByIdMap = parentList.groupBy(parentHowToGetIdFunction)
            sonList.forEach { everySon ->
                val parentId = sonHowToGetParentIdFunction(everySon)
                val parents = parentGroupByIdMap[parentId]
                if (parents != null) {
                    val parentObj = parents.first()
                    val key = howToBuildEveryOption(parentObj)
                    val thisParentSonOptionList = sonOptions.getOrPut(key) { mutableListOf() }
                    thisParentSonOptionList.add(howToBuildEveryOption(everySon))
                }
            }
            result.nextIndex = sonIndex
            result.nextOptions = sonOptions
            return result
        }
    }
}