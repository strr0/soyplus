package com.soy.system.domain.vo

import com.soy.common.excel.annotation.ExcelDictFormat
import com.soy.common.excel.convert.ExcelDictConvert
import org.apache.fesod.sheet.annotation.ExcelProperty
import java.time.LocalDateTime

/**
 * 操作日志记录视图对象 sys_oper_log
 */
data class SysOperLogVo(
    /**
     * 日志主键
     */
    @ExcelProperty(value = ["日志主键"])
    var operId: Long? = null,

    /**
     * 模块标题
     */
    @ExcelProperty(value = ["操作模块"])
    var title: String? = null,

    /**
     * 业务类型（0其它 1新增 2修改 3删除）
     */
    @ExcelProperty(value = ["业务类型"], converter = ExcelDictConvert::class)
    @ExcelDictFormat(dictType = "sys_oper_type")
    var businessType: Int? = null,

    /**
     * 业务类型数组
     */
    var businessTypes: Array<Int>? = null,

    /**
     * 方法名称
     */
    @ExcelProperty(value = ["请求方法"])
    var method: String? = null,

    /**
     * 请求方式
     */
    @ExcelProperty(value = ["请求方式"])
    var requestMethod: String? = null,

    /**
     * 操作类别（0其它 1后台用户 2手机端用户）
     */
    @ExcelProperty(value = ["操作类别"], converter = ExcelDictConvert::class)
    @ExcelDictFormat(readConverterExp = "0=其它,1=后台用户,2=手机端用户")
    var operatorType: Int? = null,

    /**
     * 操作人员
     */
    @ExcelProperty(value = ["操作人员"])
    var operName: String? = null,

    /**
     * 操作用户ID
     */
    @ExcelProperty(value = ["操作用户ID"])
    var userId: Long? = null,

    /**
     * 操作部门ID
     */
    @ExcelProperty(value = ["操作部门ID"])
    var deptId: Long? = null,

    /**
     * 部门名称
     */
    @ExcelProperty(value = ["部门名称"])
    var deptName: String? = null,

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
     * 请求URL
     */
    @ExcelProperty(value = ["请求地址"])
    var operUrl: String? = null,

    /**
     * 主机地址
     */
    @ExcelProperty(value = ["操作地址"])
    var operIp: String? = null,

    /**
     * 操作地点
     */
    @ExcelProperty(value = ["操作地点"])
    var operLocation: String? = null,

    /**
     * 请求参数
     */
    @ExcelProperty(value = ["请求参数"])
    var operParam: String? = null,

    /**
     * 返回参数
     */
    @ExcelProperty(value = ["返回参数"])
    var jsonResult: String? = null,

    /**
     * 操作状态（0正常 1异常）
     */
    @ExcelProperty(value = ["状态"], converter = ExcelDictConvert::class)
    @ExcelDictFormat(dictType = "sys_common_status")
    var status: Int? = null,

    /**
     * 错误消息
     */
    @ExcelProperty(value = ["错误消息"])
    var errorMsg: String? = null,

    /**
     * 操作时间
     */
    @ExcelProperty(value = ["操作时间"])
    var operTime: LocalDateTime? = null,

    /**
     * 消耗时间
     */
    @ExcelProperty(value = ["消耗时间"])
    var costTime: Long? = null,
)
