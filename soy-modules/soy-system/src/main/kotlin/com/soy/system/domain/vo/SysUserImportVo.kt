package com.soy.system.domain.vo

import com.soy.common.excel.annotation.ExcelDictFormat
import com.soy.common.excel.annotation.ExcelDynamicOptions
import com.soy.common.excel.convert.ExcelDictConvert
import com.soy.system.listener.DeptExcelConverter
import com.soy.system.listener.DeptExcelOptions
import org.apache.fesod.sheet.annotation.ExcelProperty
import java.io.Serializable

/**
 * 用户对象导入VO
 */
class SysUserImportVo(
    /**
     * 用户ID
     */
    @ExcelProperty(value = ["用户序号"])
    var userId: Long? = null,

    /**
     * 部门ID
     */
    @ExcelProperty(value = ["部门名称"], converter = DeptExcelConverter::class)
    @ExcelDynamicOptions(providerClass = DeptExcelOptions::class)
    var deptId: Long? = null,

    /**
     * 用户账号
     */
    @ExcelProperty(value = ["用户账号"])
    var userName: String? = null,

    /**
     * 用户昵称
     */
    @ExcelProperty(value = ["用户昵称"])
    var nickName: String? = null,

    /**
     * 用户邮箱
     */
    @ExcelProperty(value = ["用户邮箱"])
    var email: String? = null,

    /**
     * 手机号码
     */
    @ExcelProperty(value = ["手机号码"])
    var phoneNumber: String? = null,

    /**
     * 用户性别（0男 1女 2未知）
     */
    @ExcelProperty(value = ["用户性别"], converter = ExcelDictConvert::class)
    @ExcelDictFormat(dictType = "sys_user_gender")
    var gender: String? = null,

    /**
     * 账号状态（0正常 1停用）
     */
    @ExcelProperty(value = ["账号状态"], converter = ExcelDictConvert::class)
    @ExcelDictFormat(dictType = "sys_normal_disable")
    var status: String? = null,
) : Serializable
