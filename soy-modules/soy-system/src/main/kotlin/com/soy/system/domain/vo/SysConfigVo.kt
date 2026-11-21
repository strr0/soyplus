package com.soy.system.domain.vo

import com.soy.common.excel.annotation.ExcelDictFormat
import com.soy.common.excel.convert.ExcelDictConvert
import io.quarkus.runtime.annotations.RegisterForReflection
import org.apache.fesod.sheet.annotation.ExcelProperty
import java.time.LocalDateTime

/**
 * 参数配置视图对象 sys_config
 */
@RegisterForReflection
data class SysConfigVo(
    /**
     * 参数主键
     */
    @ExcelProperty(value = ["参数主键"])
    var configId: Long? = null,

    /**
     * 参数名称
     */
    @ExcelProperty(value = ["参数名称"])
    var configName: String? = null,

    /**
     * 参数键名
     */
    @ExcelProperty(value = ["参数键名"])
    var configKey: String? = null,

    /**
     * 参数键值
     */
    @ExcelProperty(value = ["参数键值"])
    var configValue: String? = null,

    /**
     * 系统内置（Y是 N否）
     */
    @ExcelProperty(value = ["系统内置"], converter = ExcelDictConvert::class)
    @ExcelDictFormat(dictType = "sys_yes_no")
    var configType: String? = null,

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