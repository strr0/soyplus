package com.soy.system.mapper

import com.soy.common.mybatis.core.mapper.BaseMapperPlus
import com.soy.system.domain.SysOperLog
import com.soy.system.domain.vo.SysOperLogVo
import org.apache.ibatis.annotations.Mapper

/**
 * 操作日志 数据层
 */
@Mapper
interface SysOperLogMapper : BaseMapperPlus<SysOperLog, SysOperLogVo>