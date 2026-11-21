package com.soy.system.domain

import com.baomidou.mybatisplus.annotation.IdType
import com.baomidou.mybatisplus.annotation.TableId
import com.baomidou.mybatisplus.annotation.TableName
import com.soy.common.mybatis.core.domain.BaseEntity
import io.quarkus.runtime.annotations.RegisterForReflection

/**
 * 参数配置表 sys_config
 */
@RegisterForReflection
@TableName("sys_config")
class SysConfig(
    /**
     * 参数主键
     */
    @TableId(value = "config_id", type = IdType.ASSIGN_ID)
    var configId: Long? = null,

    /**
     * 参数名称
     */
    var configName: String? = null,

    /**
     * 参数键名
     */
    var configKey: String? = null,

    /**
     * 参数键值
     */
    var configValue: String? = null,

    /**
     * 系统内置（Y是 N否）
     */
    var configType: String? = null,

    /**
     * 备注
     */
    var remark: String? = null,
) : BaseEntity()