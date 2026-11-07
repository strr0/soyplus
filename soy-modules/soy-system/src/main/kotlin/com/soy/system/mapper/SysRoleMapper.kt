package com.soy.system.mapper

import com.soy.common.mybatis.core.mapper.BaseMapperPlus
import com.soy.system.domain.SysRole
import org.apache.ibatis.annotations.Mapper
import org.apache.ibatis.annotations.Param
import org.apache.ibatis.annotations.Select

@Mapper
interface SysRoleMapper : BaseMapperPlus<SysRole, SysRole> {

    @Select(
        "select r.role_id, r.role_name, r.role_key, r.role_sort, r.data_scope, r.status " +
            "from sys_role r " +
            "left join sys_user_role sur on sur.role_id = r.role_id " +
            "where sur.user_id = #{userId} and r.del_flag = '0'"
    )
    fun selectRolesByUserId(@Param("userId") userId: Long): List<SysRole>
}