package com.soy.system.mapper

import com.soy.common.mybatis.core.mapper.BaseMapperPlus
import org.apache.ibatis.annotations.Mapper
import com.soy.system.domain.SysOssConfig
import com.soy.system.domain.vo.SysOssConfigVo

/**
 * 对象存储配置Mapper接口
 */
@Mapper
interface SysOssConfigMapper : BaseMapperPlus<SysOssConfig, SysOssConfigVo>
