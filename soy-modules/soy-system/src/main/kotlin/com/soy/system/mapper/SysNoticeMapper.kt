package com.soy.system.mapper

import com.soy.common.mybatis.core.mapper.BaseMapperPlus
import org.apache.ibatis.annotations.Mapper
import com.soy.system.domain.SysNotice
import com.soy.system.domain.vo.SysNoticeVo

/**
 * 通知公告表 数据层
 */
@Mapper
interface SysNoticeMapper : BaseMapperPlus<SysNotice, SysNoticeVo>
