package com.soy.system.domain.vo

import com.soy.common.excel.annotation.ExcelDictFormat
import com.soy.common.excel.convert.ExcelDictConvert
import io.quarkus.runtime.annotations.RegisterForReflection
import org.apache.fesod.sheet.annotation.ExcelProperty
import java.time.LocalDateTime

/**
 * 字典数据视图对象 sys_dict_data
 */
@RegisterForReflection
data class SysDictDataVo(
    /**
     * 字典编码
     */
    @ExcelProperty(value = ["字典编码"])
    var dictCode: Long? = null,

    /**
     * 字典排序
     */
    @ExcelProperty(value = ["字典排序"])
    var dictSort: Int? = null,

    /**
     * 字典标签
     */
    @ExcelProperty(value = ["字典标签"])
    var dictLabel: String? = null,

    /**
     * 字典键值
     */
    @ExcelProperty(value = ["字典键值"])
    var dictValue: String? = null,

    /**
     * 字典类型
     */
    @ExcelProperty(value = ["字典类型"])
    var dictType: String? = null,

    /**
     * 样式属性（其他样式扩展）
     */
    var cssClass: String? = null,

    /**
     * 表格回显样式
     */
    var listClass: String? = null,

    /**
     * 是否默认（Y是 N否）
     */
    @ExcelProperty(value = ["是否默认"], converter = ExcelDictConvert::class)
    @ExcelDictFormat(dictType = "sys_yes_no")
    var isDefault: String? = null,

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