package com.soy.system.mapper

import com.soy.common.mybatis.core.mapper.BaseMapperPlus
import org.apache.ibatis.annotations.Mapper
import com.soy.system.domain.SysSocial
import com.soy.system.domain.vo.SysSocialVo

/**
 * 社会化关系Mapper接口
 */
@Mapper
interface SysSocialMapper : BaseMapperPlus<SysSocial, SysSocialVo>
