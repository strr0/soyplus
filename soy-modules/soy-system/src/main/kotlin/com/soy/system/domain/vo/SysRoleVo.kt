package com.soy.system.domain.vo

import com.soy.common.core.constant.SystemConstants
import com.soy.common.excel.annotation.ExcelDictFormat
import com.soy.common.excel.convert.ExcelDictConvert
import io.quarkus.runtime.annotations.RegisterForReflection
import org.apache.fesod.sheet.annotation.ExcelProperty
import java.time.LocalDateTime

/**
 * 角色信息视图对象 sys_role
 */
@RegisterForReflection
data class SysRoleVo(
    /**
     * 角色ID
     */
    @ExcelProperty(value = ["角色序号"])
    var roleId: Long? = null,

    /**
     * 角色名称
     */
    @ExcelProperty(value = ["角色名称"])
    var roleName: String? = null,

    /**
     * 角色权限字符串
     */
    @ExcelProperty(value = ["角色权限"])
    var roleKey: String? = null,

    /**
     * 显示顺序
     */
    @ExcelProperty(value = ["角色排序"])
    var roleSort: Int? = null,

    /**
     * 数据范围（1：全部数据权限 2：自定数据权限 3：本部门数据权限 4：本部门及以下数据权限 5：仅本人数据权限 6：部门及以下或本人数据权限）
     */
    @ExcelProperty(value = ["数据范围"], converter = ExcelDictConvert::class)
    @ExcelDictFormat(readConverterExp = "1=全部数据权限,2=自定义数据权限,3=本部门数据权限,4=本部门及以下数据权限,5=仅本人数据权限,6=部门及以下或本人数据权限")
    var dataScope: String? = null,

    /**
     * 菜单树选择项是否关联显示
     */
    @ExcelProperty(value = ["菜单树选择项是否关联显示"])
    var menuCheckStrictly: Boolean? = null,

    /**
     * 部门树选择项是否关联显示
     */
    @ExcelProperty(value = ["部门树选择项是否关联显示"])
    var deptCheckStrictly: Boolean? = null,

    /**
     * 角色状态（0正常 1停用）
     */
    @ExcelProperty(value = ["角色状态"], converter = ExcelDictConvert::class)
    @ExcelDictFormat(dictType = "sys_normal_disable")
    var status: String? = null,

    /**
     * 备注
     */
    @ExcelProperty(value = ["备注"])
    var remark: String? = null,

    /**
     * 创建时间
     */
    @ExcelProperty(value = ["创建时间"])
    var createTime: LocalDateTime? = null,

    /**
     * 用户是否存在此角色标识 默认不存在
     */
    var flag: Boolean = false,
) {
    /**
     * 判断当前角色是否为超级管理员角色。
     */
    fun isSuperAdmin(): Boolean {
        return SystemConstants.SUPER_ADMIN_ROLE_ID.equals(this.roleId)
    }
}