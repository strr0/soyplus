package com.soy.common.mybatis.core.page

import com.baomidou.mybatisplus.core.metadata.OrderItem
import com.baomidou.mybatisplus.extension.plugins.pagination.Page
import com.fasterxml.jackson.annotation.JsonIgnore
import com.soy.common.core.exception.ServiceException
import com.soy.common.core.utils.StringUtils
import com.soy.common.core.utils.sql.SqlUtil
import jakarta.ws.rs.QueryParam

/**
 * 分页查询参数（对齐 RuoYi PageQuery），可直接作为 JAX-RS @BeanParam 使用。
 */
class PageQuery(
    @field:QueryParam("pageSize")
    var pageSize: Int? = null,
    @field:QueryParam("pageNum")
    var pageNum: Int? = null,
    @field:QueryParam("orderByColumn")
    var orderByColumn: String? = null,
    @field:QueryParam("isAsc")
    var isAsc: String? = null,
) {

    constructor(pageSize: Int?, pageNum: Int?) : this(pageSize, pageNum, null, null)

    fun <T : Any> build(): Page<T> {
        val num = (pageNum ?: DEFAULT_PAGE_NUM).let { if (it <= 0) DEFAULT_PAGE_NUM else it }
        val size = pageSize ?: DEFAULT_PAGE_SIZE
        val page = Page<T>(num.toLong(), size.toLong())
        val orderItems = buildOrderItem()
        if (orderItems.isNotEmpty()) {
            page.addOrder(orderItems)
        }
        return page
    }

    /**
     * 支持的用法:
     * {isAsc:"asc",orderByColumn:"id"} order by id asc
     * {isAsc:"asc",orderByColumn:"id,createTime"} order by id asc,create_time asc
     * {isAsc:"desc",orderByColumn:"id,createTime"} order by id desc,create_time desc
     * {isAsc:"asc,desc",orderByColumn:"id,createTime"} order by id asc,create_time desc
     */
    private fun buildOrderItem(): List<OrderItem> {
        val column = orderByColumn
        val asc = isAsc
        if (StringUtils.isBlank(column) || StringUtils.isBlank(asc)) {
            return emptyList()
        }
        val orderBy = StringUtils.toUnderScoreCase(SqlUtil.escapeOrderBySql(column!!))!!
        // 兼容前端排序类型
        val orderDirection = asc!!.replace("ascending", "asc").replace("descending", "desc")

        val orderByArr = orderBy.split(StringUtils.SEPARATOR)
        val isAscArr = orderDirection.split(StringUtils.SEPARATOR)
        if (isAscArr.size != 1 && isAscArr.size != orderByArr.size) {
            throw ServiceException("排序参数有误")
        }
        return orderByArr.mapIndexed { i, orderByStr ->
            val isAscStr = if (isAscArr.size == 1) isAscArr[0] else isAscArr[i]
            when (isAscStr) {
                "asc" -> OrderItem.asc(orderByStr)
                "desc" -> OrderItem.desc(orderByStr)
                else -> throw ServiceException("排序参数有误")
            }
        }
    }

    @get:JsonIgnore
    val firstNum: Int
        get() {
            val num = (pageNum ?: DEFAULT_PAGE_NUM).let { if (it <= 0) DEFAULT_PAGE_NUM else it }
            val size = pageSize ?: DEFAULT_PAGE_SIZE
            return (num - 1) * size
        }

    companion object {
        const val DEFAULT_PAGE_NUM = 1
        const val DEFAULT_PAGE_SIZE = Int.MAX_VALUE
    }
}