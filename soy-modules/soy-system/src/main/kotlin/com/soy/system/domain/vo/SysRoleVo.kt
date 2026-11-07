package com.soy.system.domain.vo

import io.quarkus.runtime.annotations.RegisterForReflection
import java.time.LocalDateTime

/**
 * 角色信息视图对象（对齐 RuoYi SysRoleVo，仅保留 getInfo 所需字段）。
 */
@RegisterForReflection
data class SysRoleVo(
    var roleId: Long? = null,
    var roleName: String? = null,
    var roleKey: String? = null,
    var roleSort: Int? = null,
    var dataScope: String? = null,
    var status: String? = null,
    var remark: String? = null,
    var createTime: LocalDateTime? = null,
    var flag: Boolean = false,
)