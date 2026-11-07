package com.soy.system.domain

import com.baomidou.mybatisplus.annotation.IdType
import com.baomidou.mybatisplus.annotation.TableId
import com.baomidou.mybatisplus.annotation.TableLogic
import com.baomidou.mybatisplus.annotation.TableName
import com.soy.common.mybatis.core.domain.BaseEntity
import io.quarkus.runtime.annotations.RegisterForReflection
import java.time.LocalDateTime

@RegisterForReflection
@TableName("sys_user")
class SysUser(
    @TableId(value = "user_id", type = IdType.ASSIGN_ID)
    var userId: Long? = null,
    var deptId: Long? = null,
    var userName: String = "",
    var nickName: String = "",
    var userType: String? = "sys_user",
    var email: String? = null,
    var phoneNumber: String? = null,
    var gender: String? = "0",
    var avatar: Long? = null,
    var password: String = "",
    var status: String = "0",
    @TableLogic
    var delFlag: String = "0",
    var loginIp: String? = null,
    var loginDate: LocalDateTime? = null,
    var remark: String? = null,
) : BaseEntity()