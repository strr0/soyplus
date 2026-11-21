package com.soy.system.domain.vo

import com.soy.common.excel.annotation.ExcelDictFormat
import com.soy.common.excel.convert.ExcelDictConvert
import org.apache.fesod.sheet.annotation.ExcelProperty
import java.time.LocalDateTime

/**
 * 部门视图对象 sys_dept
 */
data class SysDeptVo(
    /**
     * 部门id
     */
    @ExcelProperty(value = ["部门id"])
    var deptId: Long? = null,

    /**
     * 父部门id
     */
    var parentId: Long? = null,

    /**
     * 父部门名称
     */
    var parentName: String? = null,

    /**
     * 祖级列表
     */
    var ancestors: String? = null,

    /**
     * 部门名称
     */
    @ExcelProperty(value = ["部门名称"])
    var deptName: String? = null,

    /**
     * 部门类别编码
     */
    @ExcelProperty(value = ["部门类别编码"])
    var deptCategory: String? = null,

    /**
     * 显示顺序
     */
    var orderNum: Int? = null,

    /**
     * 负责人ID
     */
    var leader: Long? = null,

    /**
     * 负责人
     */
    @ExcelProperty(value = ["负责人"])
    var leaderName: String? = null,

    /**
     * 联系电话
     */
    @ExcelProperty(value = ["联系电话"])
    var phone: String? = null,

    /**
     * 邮箱
     */
    @ExcelProperty(value = ["邮箱"])
    var email: String? = null,

    /**
     * 部门状态（0正常 1停用）
     */
    @ExcelProperty(value = ["部门状态"], converter = ExcelDictConvert::class)
    @ExcelDictFormat(dictType = "sys_normal_disable")
    var status: String? = null,

    /**
     * 创建时间
     */
    @ExcelProperty(value = ["创建时间"])
    var createTime: LocalDateTime? = null,

    /**
     * 子部门
     */
    var children: List<SysDeptVo> = emptyList(),
)