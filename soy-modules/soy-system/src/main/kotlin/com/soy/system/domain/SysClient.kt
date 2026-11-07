package com.soy.system.domain

import com.baomidou.mybatisplus.annotation.IdType
import com.baomidou.mybatisplus.annotation.TableField
import com.baomidou.mybatisplus.annotation.TableId
import com.baomidou.mybatisplus.annotation.TableLogic
import com.baomidou.mybatisplus.annotation.TableName
import com.soy.common.mybatis.core.domain.BaseEntity
import io.quarkus.runtime.annotations.RegisterForReflection

@RegisterForReflection
@TableName("sys_client")
class SysClient(
    @TableId(value = "id", type = IdType.ASSIGN_ID)
    var id: Long? = null,
    @TableField("client_id")
    var clientId: String = "",
    @TableField("client_key")
    var clientKey: String = "",
    @TableField("client_secret")
    var clientSecret: String? = null,
    @TableField("grant_type")
    var grantType: String? = null,
    @TableField("device_type")
    var deviceType: String? = null,
    @TableField("access_path")
    var accessPath: String? = null,
    @TableField("ip_whitelist")
    var ipWhitelist: String? = null,
    @TableField("active_timeout")
    var activeTimeout: Int = 1800,
    var timeout: Int = 604800,
    var status: String = "0",
    @TableLogic
    @TableField("del_flag")
    var delFlag: String = "0",
) : BaseEntity()