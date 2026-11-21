package com.soy.system.mapper

import com.soy.common.mybatis.core.mapper.BaseMapperPlus
import org.apache.ibatis.annotations.Mapper
import com.soy.system.domain.SysOss
import com.soy.system.domain.vo.SysOssVo

/**
 * 文件上传 数据层
 */
@Mapper
interface SysOssMapper : BaseMapperPlus<SysOss, SysOssVo>
