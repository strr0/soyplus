package com.soy.system.domain.bo

import com.soy.common.core.constant.SystemConstants
import io.quarkus.runtime.annotations.RegisterForReflection
import jakarta.validation.constraints.NotBlank
import jakarta.validation.constraints.NotNull
import jakarta.validation.constraints.Size

/**
 * 角色信息业务对象 sys_role
 */
@RegisterForReflection
class SysRoleBo(
    /**
     * 角色ID
     */
    var roleId: Long? = null,

    /**
     * 角色名称
     */
    @field:NotBlank(message = "角色名称不能为空")
    @field:Size(min = 0, max = 30, message = "角色名称长度不能超过{max}个字符")
    var roleName: String? = null,

    /**
     * 角色权限字符串
     */
    @field:NotBlank(message = "角色权限字符串不能为空")
    @field:Size(min = 0, max = 100, message = "权限字符长度不能超过{max}个字符")
    var roleKey: String? = null,

    /**
     * 显示顺序
     */
    @field:NotNull(message = "显示顺序不能为空")
    var roleSort: Int? = null,

    /**
     * 数据范围（1：全部数据权限 2：自定数据权限 3：本部门数据权限 4：本部门及以下数据权限 5：仅本人数据权限 6：部门及以下或本人数据权限）
     */
    var dataScope: String? = null,

    /**
     * 菜单树选择项是否关联显示
     */
    var menuCheckStrictly: Boolean? = null,

    /**
     * 部门树选择项是否关联显示
     */
    var deptCheckStrictly: Boolean? = null,

    /**
     * 角色状态（0正常 1停用）
     */
    var status: String? = null,

    /**
     * 备注
     */
    var remark: String? = null,

    /**
     * 菜单组
     */
    var menuIds: Array<Long>? = arrayOf(),

    /**
     * 部门组（数据权限）
     */
    var deptIds: Array<Long>? = arrayOf(),

    /**
     * 开始时间
     */
    var beginTime: String? = null,

    /**
     * 结束时间
     */
    var endTime: String? = null,
) {
    /**
     * 判断当前角色是否为超级管理员角色。
     */
    val isSuperAdmin: Boolean get() = SystemConstants.SUPER_ADMIN_ROLE_ID.equals(this.roleId)
}
