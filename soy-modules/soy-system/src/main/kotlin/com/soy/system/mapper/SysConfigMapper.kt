package com.soy.system.mapper

import com.soy.common.mybatis.core.mapper.BaseMapperPlus
import com.soy.system.domain.SysConfig
import com.soy.system.domain.vo.SysConfigVo
import org.apache.ibatis.annotations.Mapper

/**
 * 参数配置 数据层
 */
@Mapper
interface SysConfigMapper : BaseMapperPlus<SysConfig, SysConfigVo>