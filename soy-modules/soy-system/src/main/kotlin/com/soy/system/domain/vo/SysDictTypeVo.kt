package com.soy.system.domain.vo

import io.quarkus.runtime.annotations.RegisterForReflection
import org.apache.fesod.sheet.annotation.ExcelProperty
import java.time.LocalDateTime

/**
 * 字典类型视图对象 sys_dict_type
 */
@RegisterForReflection
data class SysDictTypeVo(
    /**
     * 字典主键
     */
    @ExcelProperty(value = ["字典主键"])
    var dictId: Long? = null,

    /**
     * 字典名称
     */
    @ExcelProperty(value = ["字典名称"])
    var dictName: String? = null,

    /**
     * 字典类型
     */
    @ExcelProperty(value = ["字典类型"])
    var dictType: String? = null,

    /**
     * 备注
     */
    @ExcelProperty(value = ["备注"])
    var remark: String? = null,

    /**
     * 创建时间
     */
    @ExcelProperty(value = ["创建时间"])
    var createTime: LocalDateTime? = null,
)