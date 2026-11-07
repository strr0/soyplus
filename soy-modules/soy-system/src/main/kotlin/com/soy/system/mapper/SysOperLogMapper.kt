package com.soy.system.mapper

import com.soy.common.mybatis.core.mapper.BaseMapperPlus
import com.soy.system.domain.SysOperLog
import org.apache.ibatis.annotations.Mapper

@Mapper
interface SysOperLogMapper : BaseMapperPlus<SysOperLog, SysOperLog>