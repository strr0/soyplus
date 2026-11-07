package com.soy.system.domain

import com.baomidou.mybatisplus.annotation.IdType
import com.baomidou.mybatisplus.annotation.TableId
import com.baomidou.mybatisplus.annotation.TableName
import com.soy.common.mybatis.core.domain.BaseEntity
import io.quarkus.runtime.annotations.RegisterForReflection

@RegisterForReflection
@TableName("sys_dict_type")
class SysDictType(
    @TableId(value = "dict_id", type = IdType.ASSIGN_ID)
    var dictId: Long? = null,
    var dictName: String = "",
    var dictType: String = "",
    var remark: String? = null,
) : BaseEntity()