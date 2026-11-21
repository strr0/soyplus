package com.soy.system.mapper

import com.soy.common.mybatis.core.mapper.BaseMapperPlus
import com.soy.system.domain.SysClient
import com.soy.system.domain.vo.SysClientVo
import org.apache.ibatis.annotations.Mapper

/**
 * 授权管理Mapper接口
 */
@Mapper
interface SysClientMapper : BaseMapperPlus<SysClient, SysClientVo>