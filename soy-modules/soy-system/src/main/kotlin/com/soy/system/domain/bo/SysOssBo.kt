package com.soy.system.domain.bo

import io.quarkus.runtime.annotations.RegisterForReflection

/**
 * OSS对象存储分页查询对象 sys_oss
 */
@RegisterForReflection
class SysOssBo(
    /**
     * ossId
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
     * 服务商
     */
    var service: String? = null,

    /**
     * 创建者
     */
    var createBy: Long? = null,

    /**
     * 开始时间
     */
    val beginTime: String? = null,

    /**
     * 结束时间
     */
    val endTime: String? = null,
)
