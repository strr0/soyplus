package com.soy.system.domain

import com.baomidou.mybatisplus.annotation.IdType
import com.baomidou.mybatisplus.annotation.TableField
import com.baomidou.mybatisplus.annotation.TableId
import com.baomidou.mybatisplus.annotation.TableLogic
import com.baomidou.mybatisplus.annotation.TableName
import com.soy.common.mybatis.core.domain.BaseEntity
import io.quarkus.runtime.annotations.RegisterForReflection

@RegisterForReflection
@TableName("sys_dept")
class SysDept(
    @TableId(value = "dept_id", type = IdType.ASSIGN_ID)
    var deptId: Long? = null,
    @TableField("parent_id")
    var parentId: Long = 0,
    var ancestors: String? = null,
    @TableField("dept_name")
    var deptName: String = "",
    @TableField("dept_category")
    var deptCategory: String? = null,
    @TableField("order_num")
    var orderNum: Int = 0,
    var leader: String? = null,
    var phone: String? = null,
    var email: String? = null,
    var status: String = "0",
    @TableLogic
    @TableField("del_flag")
    var delFlag: String = "0",
) : BaseEntity()