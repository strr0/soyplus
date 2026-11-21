package com.soy.system.domain

import com.baomidou.mybatisplus.annotation.*
import com.soy.common.mybatis.core.domain.BaseEntity
import io.quarkus.runtime.annotations.RegisterForReflection

/**
 * 角色表 sys_role
 */
@RegisterForReflection
@TableName("sys_role")
class SysRole(
    /**
     * 角色ID
     */
    @TableId(value = "role_id", type = IdType.ASSIGN_ID)
    var roleId: Long? = null,

    /**
     * 角色名称
     */
    @TableField("role_name")
    var roleName: String = "",

    /**
     * 角色权限
     */
    @TableField("role_key")
    var roleKey: String = "",

    /**
     * 角色排序
     */
    @TableField("role_sort")
    var roleSort: Int = 0,

    /**
     * 数据范围（1：全部数据权限 2：自定数据权限 3：本部门数据权限 4：本部门及以下数据权限 5：仅本人数据权限 6：部门及以下或本人数据权限）
     */
    @TableField("data_scope")
    var dataScope: String = "1",

    /**
     * 菜单树选择项是否关联显示（ 0：父子不互相关联显示 1：父子互相关联显示）
     */
    var menuCheckStrictly: Boolean? = null,

    /**
     * 部门树选择项是否关联显示（0：父子不互相关联显示 1：父子互相关联显示 ）
     */
    var deptCheckStrictly: Boolean? = null,

    /**
     * 角色状态（0正常 1停用）
     */
    var status: String = "0",

    /**
     * 删除标志（0代表存在 1代表删除）
     */
    @TableLogic
    @TableField("del_flag")
    var delFlag: String = "0",

    /**
     * 备注
     */
    var remark: String? = null,
) : BaseEntity()