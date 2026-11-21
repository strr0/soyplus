package com.soy.system.domain

import com.baomidou.mybatisplus.annotation.IdType
import com.baomidou.mybatisplus.annotation.TableField
import com.baomidou.mybatisplus.annotation.TableId
import com.baomidou.mybatisplus.annotation.TableName
import io.quarkus.runtime.annotations.RegisterForReflection
import java.io.Serializable
import java.time.LocalDateTime

/**
 * 系统访问记录表 sys_login_info
 */
@RegisterForReflection
@TableName("sys_login_info")
class SysLoginInfo(
    /**
     * ID
     */
    @TableId(value = "info_id", type = IdType.ASSIGN_ID)
    var infoId: Long? = null,

    /**
     * 用户账号
     */
    @TableField("user_name")
    var userName: String? = null,

    /**
     * 客户端
     */
    @TableField("client_key")
    var clientKey: String? = null,

    /**
     * 设备类型
     */
    @TableField("device_type")
    var deviceType: String? = null,

    /**
     * 登录IP地址
     */
    var ipaddr: String? = null,

    /**
     * 登录地点
     */
    @TableField("login_location")
    var loginLocation: String? = null,

    /**
     * 浏览器类型
     */
    var browser: String? = null,

    /**
     * 操作系统
     */
    var os: String? = null,

    /**
     * 登录状态 0成功 1失败
     */
    var status: String? = null,

    /**
     * 提示消息
     */
    var msg: String? = null,

    /**
     * 访问时间
     */
    @TableField("login_time")
    var loginTime: LocalDateTime? = null,
) : Serializable