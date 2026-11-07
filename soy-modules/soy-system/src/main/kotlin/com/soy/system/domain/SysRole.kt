package com.soy.system.domain

import com.baomidou.mybatisplus.annotation.IdType
import com.baomidou.mybatisplus.annotation.TableField
import com.baomidou.mybatisplus.annotation.TableId
import com.baomidou.mybatisplus.annotation.TableLogic
import com.baomidou.mybatisplus.annotation.TableName
import com.soy.common.mybatis.core.domain.BaseEntity
import io.quarkus.runtime.annotations.RegisterForReflection

@RegisterForReflection
@TableName("sys_role")
class SysRole(
    @TableId(value = "role_id", type = IdType.ASSIGN_ID)
    var roleId: Long? = null,
    @TableField("role_name")
    var roleName: String = "",
    @TableField("role_key")
    var roleKey: String = "",
    @TableField("role_sort")
    var roleSort: Int = 0,
    @TableField("data_scope")
    var dataScope: String = "1",
    var status: String = "0",
    @TableLogic
    @TableField("del_flag")
    var delFlag: String = "0",
    var remark: String? = null,
) : BaseEntity()