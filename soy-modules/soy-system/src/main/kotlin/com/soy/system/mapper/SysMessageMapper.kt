package com.soy.system.mapper

import com.soy.common.mybatis.core.mapper.BaseMapperPlus
import org.apache.ibatis.annotations.Mapper
import com.soy.system.domain.SysMessage
import com.soy.system.domain.vo.SysMessageVo

/**
 * 消息记录Mapper接口
 */
@Mapper
interface SysMessageMapper : BaseMapperPlus<SysMessage, SysMessageVo>
