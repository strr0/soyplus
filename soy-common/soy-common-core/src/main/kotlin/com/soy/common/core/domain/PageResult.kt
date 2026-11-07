package com.soy.common.core.domain

import java.io.Serializable

/**
 * 表格分页数据对象（对齐 RuoYi-Vue-Plus 6.x PageResult，列表接口返回 R<PageResult<T>>）。
 */
class PageResult<T> : Serializable {

    var total: Long = 0
    var rows: Collection<T>? = null

    constructor()

    constructor(list: Collection<T>?, total: Long) : this() {
        this.rows = list ?: emptyList()
        this.total = total
    }

    companion object {
        private const val serialVersionUID = 1L

        @JvmStatic
        fun <T> build(list: Collection<T>?, total: Long): PageResult<T> = PageResult(list, total)

        @JvmStatic
        fun <T> build(list: Collection<T>?): PageResult<T> {
            val rows = list ?: emptyList()
            return build(rows, rows.size.toLong())
        }

        @JvmStatic
        fun <T> build(): PageResult<T> = PageResult()
    }
}