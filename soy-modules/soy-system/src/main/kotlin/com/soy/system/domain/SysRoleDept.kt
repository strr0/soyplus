package com.soy.system.domain

import com.baomidou.mybatisplus.annotation.IdType
import com.baomidou.mybatisplus.annotation.TableId
import com.baomidou.mybatisplus.annotation.TableName

/**
 * 角色和部门关联 sys_role_dept
 */
@TableName("sys_role_dept")
class SysRoleDept(
    /**
     * 角色ID
     */
    @TableId(type = IdType.INPUT)
    var roleId: Long? = null,

    /**
     * 部门ID
     */
    var deptId: Long? = null,
)
