package com.soy.system.domain

import com.baomidou.mybatisplus.annotation.IdType
import com.baomidou.mybatisplus.annotation.TableId
import com.baomidou.mybatisplus.annotation.TableName
import com.soy.common.mybatis.core.domain.BaseEntity
import io.quarkus.runtime.annotations.RegisterForReflection

/**
 * 字典类型表 sys_dict_type
 */
@RegisterForReflection
@TableName("sys_dict_type")
class SysDictType(
    /**
     * 字典主键
     */
    @TableId(value = "dict_id", type = IdType.ASSIGN_ID)
    var dictId: Long? = null,

    /**
     * 字典名称
     */
    var dictName: String = "",

    /**
     * 字典类型
     */
    var dictType: String = "",

    /**
     * 备注
     */
    var remark: String? = null,
) : BaseEntity()