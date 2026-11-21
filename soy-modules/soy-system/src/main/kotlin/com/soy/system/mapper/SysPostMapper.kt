package com.soy.system.mapper

import com.baomidou.mybatisplus.core.conditions.Wrapper
import com.baomidou.mybatisplus.extension.kotlin.KtQueryWrapper
import com.baomidou.mybatisplus.extension.plugins.pagination.Page
import com.soy.common.mybatis.core.mapper.BaseMapperPlus
import com.soy.system.domain.SysPost
import com.soy.system.domain.vo.SysPostVo
import org.apache.ibatis.annotations.Mapper
import org.apache.ibatis.annotations.Param
import org.apache.ibatis.annotations.Select

/**
 * 岗位信息 数据层
 */
@Mapper
interface SysPostMapper : BaseMapperPlus<SysPost, SysPostVo> {
    /**
     * 分页查询岗位列表
     */
    fun selectPagePostList(page: Page<SysPost>, queryWrapper: Wrapper<SysPost>): Page<SysPostVo> {
        return this.selectVoPage(page, queryWrapper)
    }

    /**
     * 查询岗位列表
     */
    fun selectPostList(queryWrapper: Wrapper<SysPost>): List<SysPostVo> {
        return this.selectVoList(queryWrapper)
    }

    /**
     * 根据岗位ID集合查询岗位数量
     */
    fun selectPostCount(postIds: List<Long>): Long {
        return this.selectCount(KtQueryWrapper(SysPost::class.java).`in`(SysPost::postId, postIds))
    }

    /**
     * 根据用户ID查询其关联的岗位列表
     */
    @Select(
        "select p.* from sys_post p " +
            "left join sys_user_post sup on sup.post_id = p.post_id " +
            "where sup.user_id = #{userId} and p.del_flag = '0'"
    )
    fun selectPostsByUserId(@Param("userId") userId: Long): List<SysPostVo>
}