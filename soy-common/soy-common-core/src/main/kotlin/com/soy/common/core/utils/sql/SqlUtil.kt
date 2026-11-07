package com.soy.common.core.utils.sql

import com.soy.common.core.utils.StringUtils

/**
 * SQL 操作工具（对齐 RuoYi-Vue-Plus SqlUtil 的排序注入防护）。
 */
object SqlUtil {

    /**
     * 仅支持字母、数字、下划线、空格、逗号、小数点（支持多个字段排序）。
     */
    const val SQL_PATTERN = "[a-zA-Z0-9_\\ \\,\\.]+"

    private val ORDER_BY_REGEX = SQL_PATTERN.toRegex()

    @JvmStatic
    fun escapeOrderBySql(value: String?): String? {
        if (StringUtils.isNotEmpty(value) && !isValidOrderBySql(value!!)) {
            throw IllegalArgumentException("参数不符合规范，不能进行查询")
        }
        return value
    }

    @JvmStatic
    fun isValidOrderBySql(value: String): Boolean = ORDER_BY_REGEX.matches(value)
}