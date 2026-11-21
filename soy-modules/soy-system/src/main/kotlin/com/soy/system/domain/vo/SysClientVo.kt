package com.soy.system.domain.vo

import com.soy.common.excel.annotation.ExcelDictFormat
import com.soy.common.excel.convert.ExcelDictConvert
import io.quarkus.runtime.annotations.RegisterForReflection
import org.apache.fesod.sheet.annotation.ExcelProperty

/**
 * 授权管理视图对象 sys_client
 */
@RegisterForReflection
class SysClientVo(
    /**
     * id
     */
    @ExcelProperty(value = ["id"])
    var id: Long? = null,

    /**
     * 客户端id
     */
    @ExcelProperty(value = ["客户端id"])
    var clientId: String? = null,

    /**
     * 客户端key
     */
    @ExcelProperty(value = ["客户端key"])
    var clientKey: String? = null,

    /**
     * 客户端秘钥
     */
    @ExcelProperty(value = ["客户端秘钥"])
    var clientSecret: String? = null,

    /**
     * 授权类型
     */
    var grantTypeList: List<String>? = null,

    /**
     * 授权类型
     */
    @ExcelProperty(value = ["授权类型"])
    var grantType: String? = null,

    /**
     * 设备类型
     */
    var deviceType: String? = null,

    /**
     * 允许访问路径
     */
    @ExcelProperty(value = ["允许访问路径"])
    var accessPath: String? = null,

    /**
     * 允许访问路径列表
     */
    var accessPathList: List<String>? = null,

    /**
     * IP白名单
     */
    @ExcelProperty(value = ["IP白名单"])
    var ipWhitelist: String? = null,

    /**
     * IP白名单列表
     */
    var ipWhitelistList: List<String?>? = null,

    /**
     * token活跃超时时间
     */
    @ExcelProperty(value = ["token活跃超时时间"])
    var activeTimeout: Long? = null,

    /**
     * token固定超时时间
     */
    @ExcelProperty(value = ["token固定超时时间"])
    var timeout: Long? = null,

    /**
     * 状态（0正常 1停用）
     */
    @ExcelProperty(value = ["状态"], converter = ExcelDictConvert::class)
    @ExcelDictFormat(readConverterExp = "0=正常,1=停用")
    var status: String? = null,
)
