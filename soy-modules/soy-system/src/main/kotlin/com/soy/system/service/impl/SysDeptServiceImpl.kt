package com.soy.system.service.impl

import cn.hutool.core.bean.BeanUtil
import cn.hutool.core.collection.CollUtil
import cn.hutool.core.convert.Convert
import cn.hutool.core.lang.tree.Tree
import cn.hutool.core.util.ObjectUtil
import com.baomidou.mybatisplus.extension.kotlin.KtQueryWrapper
import com.baomidou.mybatisplus.extension.kotlin.KtUpdateWrapper
import com.baomidou.mybatisplus.extension.plugins.pagination.Page
import com.fasterxml.jackson.databind.ObjectMapper
import com.soy.common.core.constant.CacheNames
import com.soy.common.core.constant.SystemConstants
import com.soy.common.core.domain.PageResult
import com.soy.common.core.exception.ServiceException
import com.soy.common.core.utils.StringUtils
import com.soy.common.core.utils.TreeBuildUtils
import com.soy.common.mybatis.annotation.DataColumn
import com.soy.common.mybatis.annotation.DataPermission
import com.soy.common.mybatis.core.page.PageQuery
import com.soy.common.mybatis.helper.DataPermissionHelper
import com.soy.common.satoken.utils.LoginHelper
import com.soy.system.api.DeptService
import com.soy.system.api.domain.DeptDTO
import com.soy.system.domain.SysDept
import com.soy.system.domain.SysRole
import com.soy.system.domain.SysUser
import com.soy.system.domain.bo.SysDeptBo
import com.soy.system.domain.vo.SysDeptVo
import com.soy.system.mapper.SysDeptMapper
import com.soy.system.mapper.SysRoleMapper
import com.soy.system.mapper.SysUserMapper
import com.soy.system.service.ISysDeptService
import io.quarkus.cache.CacheInvalidateAll
import io.quarkus.cache.CacheResult
import jakarta.enterprise.context.ApplicationScoped
import jakarta.transaction.Transactional

/**
 * 部门管理 服务实现
 */
@ApplicationScoped
class SysDeptServiceImpl(
    private val deptMapper: SysDeptMapper,
    private val roleMapper: SysRoleMapper,
    private val userMapper: SysUserMapper,
    private val objectMapper: ObjectMapper,
) : ISysDeptService, DeptService {

    /**
     * 分页查询部门管理数据
     */
    @DataPermission(DataColumn(key = ["deptName"], value = ["dept_id"]))
    override fun selectPageDeptList(dept: SysDeptBo, pageQuery: PageQuery): PageResult<SysDeptVo> {
        val page: Page<SysDeptVo> = deptMapper.selectPageDeptList(pageQuery.build<SysDept>(), buildQueryWrapper(dept))
        return PageResult.build<SysDeptVo>(page.getRecords(), page.getTotal())
    }

    /**
     * 查询部门管理数据
     */
    @DataPermission(DataColumn(key = ["deptName"], value = ["dept_id"]))
    override fun selectDeptList(dept: SysDeptBo): List<SysDeptVo> {
        val kqw: KtQueryWrapper<SysDept> = buildQueryWrapper(dept)
        return deptMapper.selectVoList(kqw)
    }

    /**
     * 查询部门树结构信息
     */
    @DataPermission(DataColumn(key = ["deptName"], value = ["dept_id"]))
    override fun selectDeptTreeList(bo: SysDeptBo): List<Tree<Long>> {
        val kqw: KtQueryWrapper<SysDept> = buildQueryWrapper(bo)
        val depts: List<SysDeptVo> = deptMapper.selectVoList(kqw)
        return buildDeptTreeSelect(depts)
    }

    /**
     * 构造部门列表查询条件。
     */
    private fun buildQueryWrapper(bo: SysDeptBo): KtQueryWrapper<SysDept> {
        val wrapper = KtQueryWrapper(SysDept::class.java)
        wrapper.eq(bo.deptId != null, SysDept::deptId, bo.deptId)
        wrapper.eq(bo.parentId != null, SysDept::parentId, bo.parentId)
        wrapper.like(StringUtils.isNotBlank(bo.deptName), SysDept::deptName, bo.deptName)
        wrapper.like(StringUtils.isNotBlank(bo.deptCategory), SysDept::deptCategory, bo.deptCategory)
        wrapper.eq(StringUtils.isNotBlank(bo.status), SysDept::status, bo.status)
        wrapper.ge(StringUtils.isNotBlank(bo.beginTime), SysDept::createTime, bo.beginTime)
        wrapper.le(StringUtils.isNotBlank(bo.endTime), SysDept::createTime, bo.endTime)
        if (bo.belongDeptId != null) {
            val deptIds = DataPermissionHelper.ignore { deptMapper.selectDeptAndChildById(bo.belongDeptId!!) }
            wrapper.`in`(SysDept::deptId, deptIds)
        }
        wrapper.orderByAsc(SysDept::ancestors, SysDept::parentId, SysDept::orderNum, SysDept::deptId)
        return wrapper
    }

    /**
     * 构建前端所需要下拉树结构
     */
    override fun buildDeptTreeSelect(depts: List<SysDeptVo>): List<Tree<Long>> {
        if (CollUtil.isEmpty(depts)) {
            return CollUtil.newArrayList<Tree<Long>>()
        }
        return TreeBuildUtils.buildMultiRoot<SysDeptVo, Long>(
            depts,
            { it.deptId!! },
            { it.parentId!! },
            { node, treeNode ->
                treeNode
                    .setId(node.deptId!!)
                    .setParentId(node.parentId!!)
                    .setName(node.deptName)
                    .setWeight(node.orderNum)
                    .putExtra("disabled", SystemConstants.DISABLE == node.status)
            },
        )
    }

    /**
     * 根据角色ID查询部门树信息
     */
    override fun selectDeptListByRoleId(roleId: Long): List<Long> {
        val role: SysRole = roleMapper.selectById(roleId)
        return deptMapper.selectDeptListByRoleId(roleId, role.deptCheckStrictly!!)
    }

    /**
     * 根据部门ID查询信息
     */
    @CacheResult(cacheName = CacheNames.SYS_DEPT)
    override fun selectDeptById(deptId: Long): SysDeptVo? {
        val dept: SysDeptVo? = deptMapper.selectVoById(deptId)
        if (ObjectUtil.isNull(dept)) {
            return null
        }
        val parentDept: SysDeptVo? = deptMapper.selectVoOne(KtQueryWrapper(SysDept::class.java).eq(SysDept::deptId, dept?.parentId))
        dept?.parentName = parentDept?.deptName
        return dept
    }

    /**
     * 按部门主键集合查询部门基础信息。
     */
    @DataPermission(DataColumn(key = ["deptName"], value = ["dept_id"]))
    override fun selectDeptByIds(deptIds: List<Long>): List<SysDeptVo> {
        return deptMapper.selectVoList(KtQueryWrapper(SysDept::class.java)
            .eq(SysDept::status, SystemConstants.NORMAL)
            .`in`(SysDept::deptId, deptIds)
            .orderByAsc(SysDept::ancestors, SysDept::parentId, SysDept::orderNum, SysDept::deptId)
        )
    }

    /**
     * 通过部门ID查询部门名称
     */
    override fun selectDeptNameByIds(deptIds: String): String {
        val ids = StringUtils.str2List(deptIds, StringUtils.SEPARATOR, true, true).mapNotNull { Convert.toLong(it) }
        return ids.mapNotNull { selectDeptById(it)?.deptName }.joinToString(StringUtils.SEPARATOR)
    }

    /**
     * 根据部门ID查询部门负责人
     */
    override fun selectDeptLeaderById(deptId: Long): Long {
        return selectDeptById(deptId)?.leader ?: 0L
    }

    /**
     * 查询部门
     */
    override fun selectDeptsByList(): List<DeptDTO> {
        val list: List<SysDeptVo> = deptMapper.selectVoList(KtQueryWrapper(SysDept::class.java)
            .eq(SysDept::status, SystemConstants.NORMAL)
        )
        return BeanUtil.copyToList<DeptDTO>(list, DeptDTO::class.java)
    }

    /**
     * 根据ID查询所有子部门数（正常状态）
     */
    override fun selectNormalChildrenDeptById(deptId: Long): Long {
        return deptMapper.selectCount(KtQueryWrapper(SysDept::class.java)
            .eq(SysDept::status, SystemConstants.NORMAL)
            .apply("find_in_set({0}, ancestors)", deptId))
    }

    /**
     * 是否存在子节点
     */
    override fun hasChildByDeptId(deptId: Long): Boolean {
        return deptMapper.exists(KtQueryWrapper(SysDept::class.java).eq(SysDept::parentId, deptId))
    }

    /**
     * 查询部门是否存在用户
     */
    override fun checkDeptExistUser(deptId: Long): Boolean {
        return userMapper.exists(KtQueryWrapper(SysUser::class.java).eq(SysUser::deptId, deptId))
    }

    /**
     * 校验部门名称是否唯一
     */
    override fun checkDeptNameUnique(dept: SysDeptBo): Boolean {
        val exist: Boolean = deptMapper.exists(KtQueryWrapper(SysDept::class.java)
            .eq(SysDept::deptName, dept.deptName)
            .eq(SysDept::parentId, dept.parentId)
            .ne(dept.deptId != null, SysDept::deptId, dept.deptId))
        return !exist
    }

    /**
     * 校验部门是否有数据权限
     */
    @DataPermission(DataColumn(key = ["deptName"], value = ["dept_id"]))
    override fun checkDeptDataScope(deptId: Long?) {
        if (deptId == null) {
            return
        }
        if (LoginHelper.isSuperAdmin()) {
            return
        }
        if (deptMapper.countDeptById(deptId) == 0L) {
            throw ServiceException("没有权限访问部门数据！")
        }
    }

    /**
     * 新增保存部门信息
     */
    @DataPermission(DataColumn(key = ["deptName"], value = ["dept_id"]))
    @CacheInvalidateAll(cacheName = CacheNames.SYS_DEPT_AND_CHILD)
    override fun insertDept(bo: SysDeptBo): Int {
        checkDeptDataScope(bo.parentId)
        val info: SysDept? = deptMapper.selectById(bo.parentId)
        // 如果父节点不存在或不为正常状态,则不允许新增子节点
        if (info == null) {
            throw ServiceException("父部门不存在")
        }
        if (SystemConstants.NORMAL != info.status) {
            throw ServiceException("部门停用，不允许新增")
        }
        val dept: SysDept = objectMapper.convertValue(bo, SysDept::class.java)
        dept.ancestors = info.ancestors + StringUtils.SEPARATOR + dept.parentId
        return deptMapper.insert(dept)
    }

    /**
     * 修改保存部门信息
     */
    @DataPermission(DataColumn(key = ["deptName"], value = ["dept_id"]))
    @CacheInvalidateAll(cacheName = CacheNames.SYS_DEPT)
    @CacheInvalidateAll(cacheName = CacheNames.SYS_DEPT_AND_CHILD)
    @Transactional
    override fun updateDept(bo: SysDeptBo): Int {
        val dept: SysDept = objectMapper.convertValue(bo, SysDept::class.java)
        val oldDept: SysDept? = deptMapper.selectById(dept.deptId)
        if (oldDept == null) {
            throw ServiceException("部门不存在，无法修改")
        }
        var oldAncestors: String? = null
        if (!oldDept.parentId.equals(dept.parentId)) {
            checkDeptDataScope(dept.parentId)
            val newParentDept: SysDept? = deptMapper.selectById(dept.parentId)
            if (newParentDept == null) {
                throw ServiceException("父部门不存在")
            }
            val parentAncestors = StringUtils.str2List(newParentDept.ancestors, StringUtils.SEPARATOR, true, true)
                .mapNotNull(Convert::toLong)
            if (dept.parentId == dept.deptId || parentAncestors.contains(dept.deptId)) {
                throw ServiceException("上级部门不能是自身或其下级部门")
            }
            val newAncestors: String = newParentDept.ancestors + StringUtils.SEPARATOR + newParentDept.deptId
            oldAncestors = oldDept.ancestors
            dept.ancestors = newAncestors
        } else {
            dept.ancestors = oldDept.ancestors
        }
        val result = deptMapper.updateById(dept)
        if (result == 0) {
            throw ServiceException("没有权限访问部门数据！")
        }
        if (oldAncestors != null) {
            updateDeptChildren(dept.deptId!!, dept.ancestors!!, oldAncestors)
        }
        if (SystemConstants.NORMAL == dept.status
            && StringUtils.isNotEmpty(dept.ancestors)
            && !SystemConstants.ROOT_DEPT_ANCESTORS.equals(dept.ancestors)
        ) {
            updateParentDeptStatusNormal(dept)
        }
        return result
    }

    /**
     * 修改该部门的父级部门状态
     */
    private fun updateParentDeptStatusNormal(dept: SysDept) {
        val deptIds = StringUtils.str2List(dept.ancestors, StringUtils.SEPARATOR, true, true)
            .mapNotNull { Convert.toLong(it) }
            .distinct()
        val wrapper = KtQueryWrapper(SysDept::class.java)
            .eq(SysDept::status, SystemConstants.DISABLE)
            .`in`(SysDept::deptId, deptIds)
        val disabledAncestors = deptMapper.selectList(wrapper)
        val disabledCount = DataPermissionHelper.ignore { deptMapper.selectCount(wrapper) }
        if (disabledAncestors.size.toLong() != disabledCount) {
            throw ServiceException("没有权限访问部分上级部门数据！")
        }
        if (disabledAncestors.isEmpty()) {
            return
        }
        val rows = deptMapper.update(KtUpdateWrapper(SysDept::class.java)
            .set(SysDept::status, SystemConstants.NORMAL)
            .`in`(SysDept::deptId, disabledAncestors.map { it.deptId }))
        if (rows != disabledAncestors.size) {
            throw ServiceException("没有权限访问部分上级部门数据！")
        }
    }

    /**
     * 修改子元素关系
     */
    private fun updateDeptChildren(deptId: Long, newAncestors: String, oldAncestors: String?) {
        val children = DataPermissionHelper.ignore {
            deptMapper.selectList(KtQueryWrapper(SysDept::class.java)
                .apply("find_in_set({0}, ancestors)", deptId))
        }
        for (child in children) {
            val newChildAncestors = if (oldAncestors != null) child.ancestors?.replaceFirst(oldAncestors, newAncestors) else child.ancestors
            val rows = deptMapper.update(KtUpdateWrapper(SysDept::class.java)
                .set(SysDept::ancestors, newChildAncestors)
                .eq(SysDept::deptId, child.deptId))
            if (rows == 0) {
                throw ServiceException("没有权限访问部分下级部门数据！")
            }
        }
    }

    /**
     * 删除部门管理信息
     */
    @DataPermission(DataColumn(key = ["deptName"], value = ["dept_id"]))
    @CacheInvalidateAll(cacheName = CacheNames.SYS_DEPT)
    @CacheInvalidateAll(cacheName = CacheNames.SYS_DEPT_AND_CHILD)
    override fun deleteDeptById(deptId: Long): Int {
        val rows = deptMapper.deleteById(deptId)
        if (rows == 0) {
            throw ServiceException("没有权限访问部门数据！")
        }
        return rows
    }


    /**
     * 根据部门 ID 列表查询部门名称映射关系
     */
    override fun selectDeptNamesByIds(deptIds: List<Long>): Map<Long, String> {
        if (CollUtil.isEmpty(deptIds)) {
            return emptyMap()
        }
        val list: List<SysDept> = deptMapper.selectList(KtQueryWrapper(SysDept::class.java).`in`(SysDept::deptId, deptIds))
        return list.associate { it.deptId!! to it.deptName }
    }
}
