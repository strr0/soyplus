package com.soy.system.mapper

import com.soy.common.mybatis.core.mapper.BaseMapperPlus
import com.soy.system.domain.SysPost
import org.apache.ibatis.annotations.Mapper
import org.apache.ibatis.annotations.Param
import org.apache.ibatis.annotations.Select

@Mapper
interface SysPostMapper : BaseMapperPlus<SysPost, SysPost> {

    @Select(
        "select p.* from sys_post p " +
            "left join sys_user_post sup on sup.post_id = p.post_id " +
            "where sup.user_id = #{userId} and p.del_flag = '0'"
    )
    fun selectPostsByUserId(@Param("userId") userId: Long): List<SysPost>
}