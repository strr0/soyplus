package com.soy.system.domain.vo

import com.soy.common.excel.annotation.ExcelDictFormat
import com.soy.common.excel.convert.ExcelDictConvert
import io.quarkus.runtime.annotations.RegisterForReflection
import org.apache.fesod.sheet.annotation.ExcelProperty
import java.time.LocalDateTime

/**
 * 岗位信息视图对象 sys_post
 */
@RegisterForReflection
data class SysPostVo(
    /**
     * 岗位ID
     */
    @ExcelProperty(value = ["岗位序号"])
    var postId: Long? = null,

    /**
     * 部门id
     */
    @ExcelProperty(value = ["部门id"])
    var deptId: Long? = null,

    /**
     * 岗位编码
     */
    @ExcelProperty(value = ["岗位编码"])
    var postCode: String? = null,

    /**
     * 岗位名称
     */
    @ExcelProperty(value = ["岗位名称"])
    var postName: String? = null,

    /**
     * 岗位类别编码
     */
    @ExcelProperty(value = ["类别编码"])
    var postCategory: String? = null,

    /**
     * 显示顺序
     */
    @ExcelProperty(value = ["岗位排序"])
    var postSort: Int? = null,

    /**
     * 状态（0正常 1停用）
     */
    @ExcelProperty(value = ["状态"], converter = ExcelDictConvert::class)
    @ExcelDictFormat(dictType = "sys_normal_disable")
    var status: String? = null,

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

    /**
     * 部门名
     */
    var deptName: String? = null,
)