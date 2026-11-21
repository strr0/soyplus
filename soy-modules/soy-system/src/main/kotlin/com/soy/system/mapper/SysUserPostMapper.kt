package com.soy.system.mapper

import com.soy.common.mybatis.core.mapper.BaseMapperPlus
import org.apache.ibatis.annotations.Mapper
import com.soy.system.domain.SysUserPost

/**
 * 用户与岗位关联表 数据层
 */
@Mapper
interface SysUserPostMapper : BaseMapperPlus<SysUserPost, SysUserPost>
