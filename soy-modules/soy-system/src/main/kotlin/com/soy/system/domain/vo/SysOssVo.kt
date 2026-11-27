package com.soy.system.domain.vo

import io.quarkus.runtime.annotations.RegisterForReflection
import java.time.LocalDateTime

/**
 * OSS对象存储视图对象 sys_oss
 */
@RegisterForReflection
data class SysOssVo(
    /**
     * 对象存储主键
     */
    var ossId: Long? = null,

    /**
     * 文件名
     */
    var fileName: String? = null,

    /**
     * 原名
     */
    var originalName: String? = null,

    /**
     * 文件后缀名
     */
    var fileSuffix: String? = null,

    /**
     * URL地址
     */
    var url: String? = null,

    /**
     * 扩展字段
     */
    var ext1: String? = null,

    /**
     * 创建时间
     */
    var createTime: LocalDateTime? = null,

    /**
     * 上传人
     */
    var createBy: Long? = null,

    /**
     * 上传人名称
     */
//    @Translation(type = TransConstant.USER_ID_TO_NAME, mapper = "createBy")
    var createByName: String? = null,

    /**
     * 服务商
     */
    var service: String? = null,
)
