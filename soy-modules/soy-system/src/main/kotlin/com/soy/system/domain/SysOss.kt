package com.soy.system.domain

import com.baomidou.mybatisplus.annotation.TableId
import com.baomidou.mybatisplus.annotation.TableName
import com.soy.common.mybatis.core.domain.BaseEntity
import io.quarkus.runtime.annotations.RegisterForReflection

/**
 * OSS对象存储对象
 */
@RegisterForReflection
@TableName("sys_oss")
class SysOss(
    /**
     * 对象存储主键
     */
    @TableId(value = "oss_id")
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
) : BaseEntity()
