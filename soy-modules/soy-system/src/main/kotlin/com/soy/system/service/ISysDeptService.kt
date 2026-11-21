package com.soy.system.service

import cn.hutool.core.lang.tree.Tree
import com.soy.common.core.domain.PageResult
import com.soy.common.mybatis.core.page.PageQuery
import com.soy.system.domain.bo.SysDeptBo
import com.soy.system.domain.vo.SysDeptVo

/**
 * 部门管理 服务层
 */
interface ISysDeptService {
    /**
     * 分页查询部门管理数据
     */
    fun selectPageDeptList(bo: SysDeptBo, pageQuery: PageQuery): PageResult<SysDeptVo>

    /**
     * 查询部门管理数据
     */
    fun selectDeptList(bo: SysDeptBo): List<SysDeptVo>

    /**
     * 查询部门树结构信息
     */
    fun selectDeptTreeList(bo: SysDeptBo): List<Tree<Long>>

    /**
     * 构建前端所需要下拉树结构
     */
    fun buildDeptTreeSelect(depts: List<SysDeptVo>): List<Tree<Long>>

    /**
     * 根据角色ID查询部门树信息
     */
    fun selectDeptListByRoleId(roleId: Long): List<Long>

    /**
     * 根据部门ID查询信息
     */
    fun selectDeptById(deptId: Long): SysDeptVo?

    /**
     * 通过部门ID串查询部门
     */
    fun selectDeptByIds(deptIds: List<Long>): List<SysDeptVo>

    /**
     * 根据ID查询所有子部门数（正常状态）
     */
    fun selectNormalChildrenDeptById(deptId: Long): Long

    /**
     * 是否存在部门子节点
     */
    fun hasChildByDeptId(deptId: Long): Boolean

    /**
     * 查询部门是否存在用户
     */
    fun checkDeptExistUser(deptId: Long): Boolean

    /**
     * 校验部门名称是否唯一
     */
    fun checkDeptNameUnique(bo: SysDeptBo): Boolean

    /**
     * 校验部门是否有数据权限
     */
    fun checkDeptDataScope(deptId: Long?)

    /**
     * 新增保存部门信息
     */
    fun insertDept(bo: SysDeptBo): Int

    /**
     * 修改保存部门信息
     */
    fun updateDept(bo: SysDeptBo): Int

    /**
     * 删除部门管理信息
     */
    fun deleteDeptById(deptId: Long): Int
}