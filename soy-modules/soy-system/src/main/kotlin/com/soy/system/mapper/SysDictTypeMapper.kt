package com.soy.system.mapper

import com.soy.common.mybatis.core.mapper.BaseMapperPlus
import com.soy.system.domain.SysDictType
import com.soy.system.domain.vo.SysDictTypeVo
import org.apache.ibatis.annotations.Mapper

/**
 * 字典表 数据层
 */
@Mapper
interface SysDictTypeMapper : BaseMapperPlus<SysDictType, SysDictTypeVo>