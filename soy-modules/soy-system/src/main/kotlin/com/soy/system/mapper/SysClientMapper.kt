package com.soy.system.mapper

import com.soy.common.mybatis.core.mapper.BaseMapperPlus
import com.soy.system.domain.SysClient
import org.apache.ibatis.annotations.Mapper

@Mapper
interface SysClientMapper : BaseMapperPlus<SysClient, SysClient>