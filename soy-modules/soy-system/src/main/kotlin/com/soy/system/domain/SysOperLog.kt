package com.soy.system.domain

import com.baomidou.mybatisplus.annotation.IdType
import com.baomidou.mybatisplus.annotation.TableId
import com.baomidou.mybatisplus.annotation.TableName
import io.quarkus.runtime.annotations.RegisterForReflection
import java.io.Serializable
import java.time.LocalDateTime

/**
 * 操作日志记录表 oper_log
 */
@RegisterForReflection
@TableName("sys_oper_log")
class SysOperLog(
    /**
     * 日志主键
     */
    @TableId(value = "oper_id", type = IdType.ASSIGN_ID)
    var operId: Long? = null,

    /**
     * 操作模块
     */
    var title: String? = null,

    /**
     * 业务类型（0其它 1新增 2修改 3删除）
     */
    var businessType: Int? = null,

    /**
     * 请求方法
     */
    var method: String? = null,

    /**
     * 请求方式
     */
    var requestMethod: String? = null,

    /**
     * 操作类别（0其它 1后台用户 2手机端用户）
     */
    var operatorType: Int? = null,

    /**
     * 操作人员
     */
    var operName: String? = null,

    /**
     * 操作用户ID
     */
    var userId: Long? = null,

    /**
     * 操作部门ID
     */
    var deptId: Long? = null,

    /**
     * 部门名称
     */
    var deptName: String? = null,

    /**
     * 客户端
     */
    var clientKey: String? = null,

    /**
     * 设备类型
     */
    var deviceType: String? = null,

    /**
     * 浏览器类型
     */
    var browser: String? = null,

    /**
     * 操作系统
     */
    var os: String? = null,

    /**
     * 请求url
     */
    var operUrl: String? = null,

    /**
     * 操作地址
     */
    var operIp: String? = null,

    /**
     * 操作地点
     */
    var operLocation: String? = null,

    /**
     * 请求参数
     */
    var operParam: String? = null,

    /**
     * 返回参数
     */
    var jsonResult: String? = null,

    /**
     * 操作状态（0正常 1异常）
     */
    var status: Int? = null,

    /**
     * 错误消息
     */
    var errorMsg: String? = null,

    /**
     * 操作时间
     */
    var operTime: LocalDateTime? = null,

    /**
     * 消耗时间
     */
    var costTime: Long? = null,
) : Serializable {
    companion object {
        private const val serialVersionUID = 1L
    }
}