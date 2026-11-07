package com.soy.system.mapper

import com.soy.common.mybatis.core.mapper.BaseMapperPlus
import com.soy.system.domain.SysDictType
import org.apache.ibatis.annotations.Mapper

@Mapper
interface SysDictTypeMapper : BaseMapperPlus<SysDictType, SysDictType>