package com.soy.system.domain

import com.baomidou.mybatisplus.annotation.IdType
import com.baomidou.mybatisplus.annotation.TableField
import com.baomidou.mybatisplus.annotation.TableId
import com.baomidou.mybatisplus.annotation.TableName
import io.quarkus.runtime.annotations.RegisterForReflection
import java.io.Serializable
import java.time.LocalDateTime

@RegisterForReflection
@TableName("sys_login_info")
class SysLoginInfo(
    @TableId(value = "info_id", type = IdType.ASSIGN_ID)
    var infoId: Long? = null,
    @TableField("user_name")
    var userName: String? = null,
    @TableField("client_key")
    var clientKey: String? = null,
    @TableField("device_type")
    var deviceType: String? = null,
    var ipaddr: String? = null,
    @TableField("login_location")
    var loginLocation: String? = null,
    var browser: String? = null,
    var os: String? = null,
    var status: String? = null,
    var msg: String? = null,
    @TableField("login_time")
    var loginTime: LocalDateTime? = null,
) : Serializable