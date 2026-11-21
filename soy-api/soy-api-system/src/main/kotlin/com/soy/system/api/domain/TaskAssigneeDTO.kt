package com.soy.system.api.domain

import java.io.Serializable
import java.time.LocalDateTime
import java.util.function.Function

/**
 * 任务受让人
 */
class TaskAssigneeDTO(total: Long, list: List<TaskHandler>?) : Serializable {
    /**
     * 总大小
     */
    var total: Long = 0L

    /**
     * 受让人列表。
     */
    var list: List<TaskHandler>?

    /**
     * 创建任务受让人分页结果。
     */
    init {
        this.total = total
        this.list = list
    }

    /**
     * 任务受让人明细对象。
     */
    class TaskHandler(
        /**
         * 主键
         */
        var storageId: String? = null,

        /**
         * 权限编码
         */
        var handlerCode: String? = null,

        /**
         * 权限名称
         */
        var handlerName: String? = null,

        /**
         * 权限分组
         */
        var groupName: String? = null,

        /**
         * 创建时间
         */
        var createTime: LocalDateTime? = null,
    )

    companion object {
        /**
         * 将源列表转换为 TaskHandler 列表
         */
        fun <T> convertToHandlerList(
            sourceCollection: Collection<T>?,
            storageId: Function<T, String>,
            handlerCode: Function<T, String?>,
            handlerName: Function<T, String?>,
            groupName: Function<T, String>,
            createTimeMapper: Function<T, LocalDateTime?>
        ): List<TaskHandler>? {
            return sourceCollection?.map {
                TaskHandler(
                    storageId.apply(it),
                    handlerCode.apply(it),
                    handlerName.apply(it),
                    groupName.apply(it),
                    createTimeMapper.apply(it)
                )
            }
        }
    }
}
