package com.soy.system.domain.vo

import com.soy.common.excel.annotation.ExcelDictFormat
import com.soy.common.excel.convert.ExcelDictConvert
import org.apache.fesod.sheet.annotation.ExcelProperty
import java.time.LocalDateTime

/**
 * 系统访问记录视图对象 sys_login_info
 */
data class SysLoginInfoVo(
    /**
     * 访问ID
     */
    @ExcelProperty(value = ["序号"])
    var infoId: Long? = null,

    /**
     * 用户账号
     */
    @ExcelProperty(value = ["用户账号"])
    var userName: String? = null,

    /**
     * 客户端
     */
    @ExcelProperty(value = ["客户端"])
    var clientKey: String? = null,

    /**
     * 设备类型
     */
    @ExcelProperty(value = ["设备类型"], converter = ExcelDictConvert::class)
    @ExcelDictFormat(dictType = "sys_device_type")
    var deviceType: String? = null,

    /**
     * 登录状态（0成功 1失败）
     */
    @ExcelProperty(value = ["登录状态"], converter = ExcelDictConvert::class)
    @ExcelDictFormat(dictType = "sys_common_status")
    var status: String? = null,

    /**
     * 登录IP地址
     */
    @ExcelProperty(value = ["登录地址"])
    var ipaddr: String? = null,

    /**
     * 登录地点
     */
    @ExcelProperty(value = ["登录地点"])
    var loginLocation: String? = null,

    /**
     * 浏览器类型
     */
    @ExcelProperty(value = ["浏览器"])
    var browser: String? = null,

    /**
     * 操作系统
     */
    @ExcelProperty(value = ["操作系统"])
    var os: String? = null,


    /**
     * 提示消息
     */
    @ExcelProperty(value = ["提示消息"])
    var msg: String? = null,

    /**
     * 访问时间
     */
    @ExcelProperty(value = ["访问时间"])
    var loginTime: LocalDateTime? = null,
)
