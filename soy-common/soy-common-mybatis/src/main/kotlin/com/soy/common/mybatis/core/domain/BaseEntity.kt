package com.soy.common.mybatis.core.domain

import com.baomidou.mybatisplus.annotation.FieldFill
import com.baomidou.mybatisplus.annotation.TableField
import java.io.Serializable
import java.time.LocalDateTime

/**
 * 实体基类，审计字段由 InjectionMetaObjectHandler 自动填充（对齐 RuoYi BaseEntity）。
 */
open class BaseEntity(
    @TableField(fill = FieldFill.INSERT)
    var createDept: Long? = null,
    @TableField(fill = FieldFill.INSERT)
    var createBy: Long? = null,
    @TableField(fill = FieldFill.INSERT)
    var createTime: LocalDateTime? = null,
    @TableField(fill = FieldFill.INSERT_UPDATE)
    var updateBy: Long? = null,
    @TableField(fill = FieldFill.INSERT_UPDATE)
    var updateTime: LocalDateTime? = null,
) : Serializable {
    companion object {
        private const val serialVersionUID = 1L
    }
}