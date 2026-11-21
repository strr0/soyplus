package com.soy.system.domain.bo

import io.quarkus.runtime.annotations.RegisterForReflection
import jakarta.validation.constraints.Email
import jakarta.validation.constraints.NotBlank
import jakarta.validation.constraints.NotNull
import jakarta.validation.constraints.Size

/**
 * 部门业务对象 sys_dept
 */
@RegisterForReflection
class SysDeptBo(
    /**
     * 部门id
     */
    var deptId: Long? = null,

    /**
     * 父部门ID
     */
    var parentId: Long? = null,

    /**
     * 部门名称
     */
    @field:NotBlank(message = "部门名称不能为空")
    @field:Size(max = 30, message = "部门名称长度不能超过{max}个字符")
    var deptName: String? = null,

    /**
     * 部门类别编码
     */
    @field:Size(max = 100, message = "部门类别编码长度不能超过{max}个字符")
    var deptCategory: String? = null,

    /**
     * 显示顺序
     */
    @field:NotNull(message = "显示顺序不能为空")
    var orderNum: Int? = null,

    /**
     * 负责人
     */
    var leader: Long? = null,

    /**
     * 联系电话
     */
    @field:Size(max = 11, message = "联系电话长度不能超过{max}个字符")
    var phone: String? = null,

    /**
     * 邮箱
     */
    @field:Email(message = "邮箱格式不正确")
    @field:Size(max = 50, message = "邮箱长度不能超过{max}个字符")
    var email: String? = null,

    /**
     * 部门状态（0正常 1停用）
     */
    var status: String? = null,

    /**
     * 归属部门id（部门树）
     */
    var belongDeptId: Long? = null,

    /**
     * 开始时间
     */
    var beginTime: String? = null,

    /**
     * 结束时间
     */
    var endTime: String? = null,
)