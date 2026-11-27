package com.soy.system.service.impl

import cn.hutool.core.collection.CollUtil
import cn.hutool.core.util.ObjectUtil
import com.baomidou.mybatisplus.core.conditions.Wrapper
import com.baomidou.mybatisplus.extension.kotlin.KtQueryWrapper
import com.baomidou.mybatisplus.extension.plugins.pagination.Page
import com.fasterxml.jackson.databind.ObjectMapper
import com.soy.common.core.constant.SystemConstants
import com.soy.common.core.domain.PageResult
import com.soy.common.core.exception.ServiceException
import com.soy.common.core.utils.StringUtils
import com.soy.common.mybatis.annotation.DataColumn
import com.soy.common.mybatis.annotation.DataPermission
import com.soy.common.mybatis.core.page.PageQuery
import com.soy.common.mybatis.helper.DataPermissionHelper
import com.soy.system.api.PostService
import com.soy.system.domain.SysPost
import com.soy.system.domain.SysUserPost
import com.soy.system.domain.bo.SysPostBo
import com.soy.system.domain.vo.SysPostVo
import com.soy.system.mapper.SysDeptMapper
import com.soy.system.mapper.SysPostMapper
import com.soy.system.mapper.SysUserPostMapper
import com.soy.system.service.ISysDeptService
import com.soy.system.service.ISysPostService
import jakarta.enterprise.context.ApplicationScoped
import jakarta.transaction.Transactional

/**
 * 岗位信息 服务层处理
 */
@ApplicationScoped
class SysPostServiceImpl(
    private val postMapper: SysPostMapper,
    private val deptMapper: SysDeptMapper,
    private val userPostMapper: SysUserPostMapper,
    private val deptService: ISysDeptService,
    private val objectMapper: ObjectMapper,
) : ISysPostService, PostService {

    /**
     * 分页查询岗位列表
     */
    @DataPermission(
        DataColumn(key = ["deptName"], value = ["dept_id"]),
        DataColumn(key = ["userName"], value = ["create_by"]),
    )
    override fun selectPagePostList(post: SysPostBo, pageQuery: PageQuery): PageResult<SysPostVo> {
        val page: Page<SysPostVo> = postMapper.selectPagePostList(pageQuery.build<SysPost>(), buildQueryWrapper(post))
        return PageResult.build<SysPostVo>(page.getRecords(), page.getTotal())
    }

    /**
     * 查询岗位信息集合
     */
    @DataPermission(
        DataColumn(key = ["deptName"], value = ["dept_id"]),
        DataColumn(key = ["userName"], value = ["create_by"]),
    )
    override fun selectPostList(post: SysPostBo): List<SysPostVo> {
        return postMapper.selectVoList(buildQueryWrapper(post))
    }

    /**
     * 查询用户所属岗位组
     */
    override fun selectPostsByUserId(userId: Long): List<SysPostVo> {
        return postMapper.selectPostsByUserId(userId)
    }

    /**
     * 根据查询条件构建查询包装器
     */
    private fun buildQueryWrapper(bo: SysPostBo): Wrapper<SysPost> {
        val wrapper = KtQueryWrapper(SysPost::class.java)
            .like(StringUtils.isNotEmpty(bo.postCode), SysPost::postCode, bo.postCode)
            .like(StringUtils.isNotEmpty(bo.postCategory), SysPost::postCategory, bo.postCategory)
            .like(StringUtils.isNotEmpty(bo.postName), SysPost::postName, bo.postName)
            .eq(StringUtils.isNotEmpty(bo.status), SysPost::status, bo.status)
            .ge(StringUtils.isNotEmpty(bo.beginTime), SysPost::createTime, bo.beginTime)
            .le(StringUtils.isNotEmpty(bo.endTime), SysPost::createTime, bo.endTime)
            .orderByAsc(SysPost::postSort)
        if (ObjectUtil.isNotNull(bo.deptId)) {
            //优先单部门搜索
            wrapper.eq(SysPost::deptId, bo.deptId)
        } else if (ObjectUtil.isNotNull(bo.belongDeptId)) {
            //部门树搜索
            wrapper.and({ x ->
                val deptIds: List<Long> = DataPermissionHelper.ignore {
                    deptMapper.selectDeptAndChildById(bo.belongDeptId!!)
                }
                x.`in`(SysPost::deptId, deptIds)
            })
        }
        return wrapper
    }

    /**
     * 查询所有岗位
     */
    @DataPermission(
        DataColumn(key = ["deptName"], value = ["dept_id"]),
        DataColumn(key = ["userName"], value = ["create_by"]),
    )
    override fun selectPostAll(): List<SysPostVo> {
        return postMapper.selectVoList()
    }

    /**
     * 通过岗位ID查询岗位信息
     */
    @DataPermission(
        DataColumn(key = ["deptName"], value = ["dept_id"]),
        DataColumn(key = ["userName"], value = ["create_by"]),
    )
    override fun selectPostById(postId: Long): SysPostVo? {
        return postMapper.selectVoById(postId)
    }

    /**
     * 根据用户ID获取岗位选择框列表
     */
    override fun selectPostListByUserId(userId: Long): List<Long> {
        val list: List<SysPostVo> = postMapper.selectPostsByUserId(userId)
        return list.map { it.postId!! }
    }

    /**
     * 通过岗位ID串查询岗位
     */
    @DataPermission(
        DataColumn(key = ["deptName"], value = ["dept_id"]),
        DataColumn(key = ["userName"], value = ["create_by"]),
    )
    override fun selectPostByIds(postIds: List<Long>): List<SysPostVo> {
        return postMapper.selectVoList(KtQueryWrapper(SysPost::class.java)
            .eq(SysPost::status, SystemConstants.NORMAL)
            .`in`(CollUtil.isNotEmpty(postIds), SysPost::postId, postIds))
    }

    /**
     * 校验岗位名称是否唯一
     */
    override fun checkPostNameUnique(post: SysPostBo): Boolean {
        val exist: Boolean = postMapper.exists(KtQueryWrapper(SysPost::class.java)
            .eq(SysPost::postName, post.postName)
            .eq(SysPost::deptId, post.deptId)
            .ne(post.postId != null, SysPost::postId, post.postId))
        return !exist
    }

    /**
     * 校验岗位编码是否唯一
     */
    override fun checkPostCodeUnique(post: SysPostBo): Boolean {
        val exist: Boolean = postMapper.exists(KtQueryWrapper(SysPost::class.java)
            .eq(SysPost::postCode, post.postCode)
            .ne(post.postId != null, SysPost::postId, post.postId))
        return !exist
    }

    /**
     * 通过岗位ID查询岗位使用数量
     */
    override fun countUserPostById(postId: Long): Long {
        return userPostMapper.selectCount(KtQueryWrapper(SysUserPost()).eq(SysUserPost::postId, postId))
    }

    /**
     * 通过部门ID查询岗位使用数量
     */
    override fun countPostByDeptId(deptId: Long): Long {
        return postMapper.selectCount(KtQueryWrapper(SysPost::class.java).eq(SysPost::deptId, deptId))
    }

    /**
     * 删除岗位信息
     */
    @DataPermission(
        DataColumn(key = ["deptName"], value = ["dept_id"]),
        DataColumn(key = ["userName"], value = ["create_by"]),
    )
    override fun deletePostById(postId: Long): Int {
        val rows = postMapper.deleteById(postId)
        if (rows == 0) {
            throw ServiceException("没有权限访问岗位数据！")
        }
        return rows
    }

    /**
     * 批量删除岗位信息
     */
    @DataPermission(
        DataColumn(key = ["deptName"], value = ["dept_id"]),
        DataColumn(key = ["userName"], value = ["create_by"]),
    )
    @Transactional
    override fun deletePostByIds(postIds: List<Long>): Int {
        val distinctPostIds = postIds.distinct()
        val list: MutableList<SysPost> = postMapper.selectByIds(distinctPostIds)
        if (list.size != distinctPostIds.size) {
            throw ServiceException("没有权限访问部分岗位数据！")
        }
        for (post in list) {
            if (DataPermissionHelper.ignore { countUserPostById(post.postId!!) } > 0) {
                throw ServiceException("{}已分配，不能删除!", post.postName)
            }
        }
        val rows = postMapper.deleteByIds(distinctPostIds)
        if (rows != distinctPostIds.size) {
            throw ServiceException("没有权限访问部分岗位数据！")
        }
        return rows
    }

    /**
     * 新增保存岗位信息
     */
    @DataPermission(
        DataColumn(key = ["deptName"], value = ["dept_id"]),
        DataColumn(key = ["userName"], value = ["create_by"]),
    )
    override fun insertPost(bo: SysPostBo): Int {
        deptService.checkDeptDataScope(bo.deptId)
        val post: SysPost = objectMapper.convertValue(bo, SysPost::class.java)
        return postMapper.insert(post)
    }

    /**
     * 修改保存岗位信息
     */
    @DataPermission(
        DataColumn(key = ["deptName"], value = ["dept_id"]),
        DataColumn(key = ["userName"], value = ["create_by"]),
    )
    override fun updatePost(bo: SysPostBo): Int {
        deptService.checkDeptDataScope(bo.deptId)
        val post: SysPost = objectMapper.convertValue(bo, SysPost::class.java)
        val rows = postMapper.updateById(post)
        if (rows == 0) {
            throw ServiceException("没有权限访问岗位数据！")
        }
        return rows
    }

    /**
     * 根据岗位 ID 列表查询岗位名称映射关系
     */
    override fun selectPostNamesByIds(postIds: List<Long>): Map<Long, String> {
        if (CollUtil.isEmpty(postIds)) {
            return mapOf<Long, String>()
        }
        val list: List<SysPost> = postMapper.selectList(KtQueryWrapper(SysPost::class.java)
            .`in`(SysPost::postId, postIds))
        return list.associate { it.postId!! to it.postName }
    }
}
