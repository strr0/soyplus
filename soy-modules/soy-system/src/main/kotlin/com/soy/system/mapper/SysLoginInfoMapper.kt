package com.soy.system.mapper

import com.soy.common.mybatis.core.mapper.BaseMapperPlus
import com.soy.system.domain.SysLoginInfo
import com.soy.system.domain.vo.SysLoginInfoVo
import org.apache.ibatis.annotations.Mapper

/**
 * 系统访问日志情况信息 数据层
 */
@Mapper
interface SysLoginInfoMapper : BaseMapperPlus<SysLoginInfo, SysLoginInfoVo>