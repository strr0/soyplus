package com.soy.system.domain

import com.baomidou.mybatisplus.annotation.IdType
import com.baomidou.mybatisplus.annotation.TableField
import com.baomidou.mybatisplus.annotation.TableId
import com.baomidou.mybatisplus.annotation.TableLogic
import com.baomidou.mybatisplus.annotation.TableName
import com.soy.common.mybatis.core.domain.BaseEntity
import io.quarkus.runtime.annotations.RegisterForReflection

@RegisterForReflection
@TableName("sys_post")
class SysPost(
    @TableId(value = "post_id", type = IdType.ASSIGN_ID)
    var postId: Long? = null,
    @TableField("dept_id")
    var deptId: Long? = null,
    @TableField("post_code")
    var postCode: String = "",
    @TableField("post_category")
    var postCategory: String? = null,
    @TableField("post_name")
    var postName: String = "",
    @TableField("post_sort")
    var postSort: Int = 0,
    var status: String = "0",
    @TableLogic
    @TableField("del_flag")
    var delFlag: String = "0",
    var remark: String? = null,
) : BaseEntity()