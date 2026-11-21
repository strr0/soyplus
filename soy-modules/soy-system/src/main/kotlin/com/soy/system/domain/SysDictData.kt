package com.soy.system.domain

import com.baomidou.mybatisplus.annotation.IdType
import com.baomidou.mybatisplus.annotation.TableId
import com.baomidou.mybatisplus.annotation.TableName
import com.soy.common.mybatis.core.domain.BaseEntity
import io.quarkus.runtime.annotations.RegisterForReflection

/**
 * 字典数据表 sys_dict_data
 */
@RegisterForReflection
@TableName("sys_dict_data")
class SysDictData(
    /**
     * 字典编码
     */
    @TableId(value = "dict_code", type = IdType.ASSIGN_ID)
    var dictCode: Long? = null,

    /**
     * 字典排序
     */
    var dictSort: Int? = null,

    /**
     * 字典标签
     */
    var dictLabel: String? = null,

    /**
     * 字典键值
     */
    var dictValue: String? = null,

    /**
     * 字典类型
     */
    var dictType: String? = null,

    /**
     * 样式属性（其他样式扩展）
     */
    var cssClass: String? = null,

    /**
     * 表格字典样式
     */
    var listClass: String? = null,

    /**
     * 是否默认（Y是 N否）
     */
    var isDefault: String? = null,

    /**
     * 备注
     */
    var remark: String? = null,
) : BaseEntity()