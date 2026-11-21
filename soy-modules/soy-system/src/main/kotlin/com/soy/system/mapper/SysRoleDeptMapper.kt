package com.soy.system.mapper

import com.soy.common.mybatis.core.mapper.BaseMapperPlus
import org.apache.ibatis.annotations.Mapper
import com.soy.system.domain.SysRoleDept

/**
 * 角色与部门关联表 数据层
 */
@Mapper
interface SysRoleDeptMapper : BaseMapperPlus<SysRoleDept, SysRoleDept>
