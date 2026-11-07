package com.soy.system.domain

import com.baomidou.mybatisplus.annotation.IdType
import com.baomidou.mybatisplus.annotation.TableId
import com.baomidou.mybatisplus.annotation.TableName
import io.quarkus.runtime.annotations.RegisterForReflection
import java.io.Serializable
import java.time.LocalDateTime

@RegisterForReflection
@TableName("sys_oper_log")
class SysOperLog(
    @TableId(value = "oper_id", type = IdType.ASSIGN_ID)
    var operId: Long? = null,
    var title: String? = null,
    var businessType: Int? = null,
    var method: String? = null,
    var requestMethod: String? = null,
    var operatorType: Int? = null,
    var operName: String? = null,
    var userId: Long? = null,
    var deptId: Long? = null,
    var deptName: String? = null,
    var clientKey: String? = null,
    var deviceType: String? = null,
    var browser: String? = null,
    var os: String? = null,
    var operUrl: String? = null,
    var operIp: String? = null,
    var operLocation: String? = null,
    var operParam: String? = null,
    var jsonResult: String? = null,
    var status: Int? = null,
    var errorMsg: String? = null,
    var operTime: LocalDateTime? = null,
    var costTime: Long? = null,
) : Serializable {
    companion object {
        private const val serialVersionUID = 1L
    }
}