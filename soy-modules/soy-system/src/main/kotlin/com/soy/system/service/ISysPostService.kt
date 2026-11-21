package com.soy.system.service

import com.soy.common.core.domain.PageResult
import com.soy.common.mybatis.core.page.PageQuery
import com.soy.system.domain.bo.SysPostBo
import com.soy.system.domain.vo.SysPostVo

/**
 * 岗位信息 服务层
 */
interface ISysPostService {
    /**
     * 分页查询岗位列表
     */
    fun selectPagePostList(post: SysPostBo, pageQuery: PageQuery): PageResult<SysPostVo>

    /**
     * 查询岗位信息集合
     */
    fun selectPostList(post: SysPostBo): List<SysPostVo>

    /**
     * 查询用户所属岗位组
     */
    fun selectPostsByUserId(userId: Long): List<SysPostVo>

    /**
     * 查询所有岗位
     */
    fun selectPostAll(): List<SysPostVo>

    /**
     * 通过岗位ID查询岗位信息
     */
    fun selectPostById(postId: Long): SysPostVo?

    /**
     * 根据用户ID获取岗位选择框列表
     */
    fun selectPostListByUserId(userId: Long): List<Long>

    /**
     * 通过岗位ID串查询岗位
     */
    fun selectPostByIds(postIds: List<Long>): List<SysPostVo>

    /**
     * 校验岗位名称
     */
    fun checkPostNameUnique(post: SysPostBo): Boolean

    /**
     * 校验岗位编码
     */
    fun checkPostCodeUnique(post: SysPostBo): Boolean

    /**
     * 通过岗位ID查询岗位使用数量
     */
    fun countUserPostById(postId: Long): Long

    /**
     * 通过部门ID查询岗位使用数量
     */
    fun countPostByDeptId(deptId: Long): Long

    /**
     * 删除岗位信息
     */
    fun deletePostById(postId: Long): Int

    /**
     * 批量删除岗位信息
     */
    fun deletePostByIds(postIds: List<Long>): Int

    /**
     * 新增保存岗位信息
     */
    fun insertPost(bo: SysPostBo): Int

    /**
     * 修改保存岗位信息
     */
    fun updatePost(bo: SysPostBo): Int
}
