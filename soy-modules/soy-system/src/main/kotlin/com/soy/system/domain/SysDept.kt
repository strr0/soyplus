package com.soy.system.domain

import com.baomidou.mybatisplus.annotation.IdType
import com.baomidou.mybatisplus.annotation.TableField
import com.baomidou.mybatisplus.annotation.TableId
import com.baomidou.mybatisplus.annotation.TableLogic
import com.baomidou.mybatisplus.annotation.TableName
import com.soy.common.mybatis.core.domain.BaseEntity
import io.quarkus.runtime.annotations.RegisterForReflection

/**
 * 部门表 sys_dept
 */
@RegisterForReflection
@TableName("sys_dept")
class SysDept(
    /**
     * 部门ID
     */
    @TableId(value = "dept_id", type = IdType.ASSIGN_ID)
    var deptId: Long? = null,

    /**
     * 父部门ID
     */
    @TableField("parent_id")
    var parentId: Long = 0,

    /**
     * 祖级列表
     */
    var ancestors: String? = null,

    /**
     * 部门名称
     */
    @TableField("dept_name")
    var deptName: String = "",

    /**
     * 部门类别编码
     */
    @TableField("dept_category")
    var deptCategory: String? = null,

    /**
     * 显示顺序
     */
    @TableField("order_num")
    var orderNum: Int = 0,

    /**
     * 负责人
     */
    var leader: Long? = null,

    /**
     * 联系电话
     */
    var phone: String? = null,

    /**
     * 邮箱
     */
    var email: String? = null,

    /**
     * 部门状态:0正常,1停用
     */
    var status: String = "0",

    /**
     * 删除标志（0代表存在 1代表删除）
     */
    @TableLogic
    @TableField("del_flag")
    var delFlag: String = "0",
) : BaseEntity()