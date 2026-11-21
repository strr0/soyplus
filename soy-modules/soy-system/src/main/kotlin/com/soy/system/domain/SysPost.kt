package com.soy.system.domain

import com.baomidou.mybatisplus.annotation.IdType
import com.baomidou.mybatisplus.annotation.TableField
import com.baomidou.mybatisplus.annotation.TableId
import com.baomidou.mybatisplus.annotation.TableLogic
import com.baomidou.mybatisplus.annotation.TableName
import com.soy.common.mybatis.core.domain.BaseEntity
import io.quarkus.runtime.annotations.RegisterForReflection

/**
 * 岗位表 sys_post
 */
@RegisterForReflection
@TableName("sys_post")
class SysPost(
    /**
     * 岗位序号
     */
    @TableId(value = "post_id", type = IdType.ASSIGN_ID)
    var postId: Long? = null,

    /**
     * 部门id
     */
    @TableField("dept_id")
    var deptId: Long? = null,

    /**
     * 岗位编码
     */
    @TableField("post_code")
    var postCode: String = "",

    /**
     * 岗位名称
     */
    @TableField("post_category")
    var postCategory: String? = null,

    /**
     * 岗位类别编码
     */
    @TableField("post_name")
    var postName: String = "",

    /**
     * 岗位排序
     */
    @TableField("post_sort")
    var postSort: Int = 0,

    /**
     * 状态（0正常 1停用）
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