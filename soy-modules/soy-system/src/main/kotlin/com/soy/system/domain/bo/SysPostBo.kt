package com.soy.system.domain.bo

import io.quarkus.runtime.annotations.RegisterForReflection
import jakarta.validation.constraints.NotBlank
import jakarta.validation.constraints.NotNull
import jakarta.validation.constraints.Size

/**
 * 岗位信息业务对象 sys_post
 */
@RegisterForReflection
class SysPostBo(
    /**
     * 岗位ID
     */
    var postId: Long? = null,

    /**
     * 部门id（单部门）
     */
    @field:NotNull(message = "部门id不能为空")
    var deptId: Long? = null,

    /**
     * 归属部门id（部门树）
     */
    var belongDeptId: Long? = null,

    /**
     * 岗位编码
     */
    @field:NotBlank(message = "岗位编码不能为空")
    @field:Size(max = 64, message = "岗位编码长度不能超过{max}个字符")
    var postCode: String? = null,

    /**
     * 岗位名称
     */
    @field:NotBlank(message = "岗位名称不能为空")
    @field:Size(max = 50, message = "岗位名称长度不能超过{max}个字符")
    var postName: String? = null,

    /**
     * 岗位类别编码
     */
    @field:Size(max = 100, message = "类别编码长度不能超过{max}个字符")
    var postCategory: String? = null,

    /**
     * 显示顺序
     */
    @field:NotNull(message = "显示顺序不能为空")
    var postSort: Int? = null,

    /**
     * 状态（0正常 1停用）
     */
    var status: String? = null,

    /**
     * 备注
     */
    var remark: String? = null,

    /**
     * 开始时间
     */
    var beginTime: String? = null,

    /**
     * 结束时间
     */
    var endTime: String? = null,
)