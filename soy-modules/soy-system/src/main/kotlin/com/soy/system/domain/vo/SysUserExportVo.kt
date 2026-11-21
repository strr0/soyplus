package com.soy.system.domain.vo

import com.soy.common.excel.annotation.ExcelDictFormat
import com.soy.common.excel.convert.ExcelDictConvert
import com.soy.system.listener.DeptExcelConverter
import org.apache.fesod.sheet.annotation.ExcelProperty
import java.io.Serializable
import java.time.LocalDateTime

/**
 * 用户对象导出VO
 */
class SysUserExportVo(
    /**
     * 用户ID
     */
    @ExcelProperty(value = ["用户序号"])
    var userId: Long? = null,

    /**
     * 用户账号
     */
    @ExcelProperty(value = ["用户账号"])
    var userName: String? = null,

    /**
     * 部门ID
     */
    @ExcelProperty(value = ["部门名称"], converter = DeptExcelConverter::class)
    var deptId: Long? = null,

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

    /**
     * 最后登录IP
     */
    @ExcelProperty(value = ["最后登录IP"])
    var loginIp: String? = null,

    /**
     * 最后登录时间
     */
    @ExcelProperty(value = ["最后登录时间"])
    var loginDate: LocalDateTime? = null,

    /**
     * 负责人
     */
    @ExcelProperty(value = ["部门负责人"])
    var leaderName: String? = null,
) : Serializable
