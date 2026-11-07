package com.soy.system.mapper

import com.soy.common.mybatis.core.mapper.BaseMapperPlus
import com.soy.system.domain.SysLoginInfo
import org.apache.ibatis.annotations.Mapper

@Mapper
interface SysLoginInfoMapper : BaseMapperPlus<SysLoginInfo, SysLoginInfo>