package com.soy.system.domain

import com.baomidou.mybatisplus.annotation.IdType
import com.baomidou.mybatisplus.annotation.TableField
import com.baomidou.mybatisplus.annotation.TableId
import com.baomidou.mybatisplus.annotation.TableLogic
import com.baomidou.mybatisplus.annotation.TableName
import com.soy.common.mybatis.core.domain.BaseEntity
import io.quarkus.runtime.annotations.RegisterForReflection

/**
 * 授权管理对象 sys_client
 */
@RegisterForReflection
@TableName("sys_client")
class SysClient(
    /**
     * id
     */
    @TableId(value = "id", type = IdType.ASSIGN_ID)
    var id: Long? = null,

    /**
     * 客户端id
     */
    @TableField("client_id")
    var clientId: String = "",

    /**
     * 客户端key
     */
    @TableField("client_key")
    var clientKey: String = "",

    /**
     * 客户端秘钥
     */
    @TableField("client_secret")
    var clientSecret: String? = null,

    /**
     * 授权类型
     */
    @TableField("grant_type")
    var grantType: String? = null,

    /**
     * 设备类型
     */
    @TableField("device_type")
    var deviceType: String? = null,

    /**
     * 允许访问路径
     */
    @TableField("access_path")
    var accessPath: String? = null,

    /**
     * IP白名单
     */
    @TableField("ip_whitelist")
    var ipWhitelist: String? = null,

    /**
     * token活跃超时时间
     */
    @TableField("active_timeout")
    var activeTimeout: Int = 1800,

    /**
     * token固定超时时间
     */
    var timeout: Int = 604800,

    /**
     * 状态（0正常 1停用）
     */
    var status: String = "0",

    /**
     * 删除标志（0代表存在 1代表删除）
     */
    @TableLogic
    @TableField("del_flag")
    var delFlag: String = "0",
) : BaseEntity()