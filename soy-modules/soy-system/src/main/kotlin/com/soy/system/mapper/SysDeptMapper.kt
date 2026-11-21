package com.soy.system.mapper

import com.baomidou.mybatisplus.core.conditions.Wrapper
import com.baomidou.mybatisplus.extension.kotlin.KtQueryWrapper
import com.baomidou.mybatisplus.extension.plugins.pagination.Page
import com.soy.common.mybatis.core.mapper.BaseMapperPlus
import com.soy.system.domain.SysDept
import com.soy.system.domain.vo.SysDeptVo
import org.apache.ibatis.annotations.Mapper
import org.apache.ibatis.annotations.Select

/**
 * 部门管理 数据层
 */
@Mapper
interface SysDeptMapper : BaseMapperPlus<SysDept, SysDeptVo> {
    /**
     * 查询部门管理数据
     */
    fun selectDeptList(queryWrapper: Wrapper<SysDept>): List<SysDeptVo> {
        return this.selectVoList(queryWrapper)
    }

    /**
     * 分页查询部门管理数据
     */
    fun selectPageDeptList(page: Page<SysDept>, queryWrapper: Wrapper<SysDept>): Page<SysDeptVo> {
        return this.selectVoPage(page, queryWrapper)
    }

    /**
     * 统计指定部门ID的部门数量
     */
    fun countDeptById(deptId: Long): Long =
        selectCount(KtQueryWrapper(SysDept::class.java).eq(SysDept::deptId, deptId))

    /**
     * 根据父部门ID查询其所有子部门的列表
     */
    fun selectListByParentId(parentId: Long): List<SysDept> {
        val kqw = KtQueryWrapper<SysDept>(SysDept::class.java)
        kqw.apply("find_in_set({0}, ancestors)", parentId)
        return this.selectList(kqw)
    }

    /**
     * 查询某个部门及其所有子部门ID（含自身）
     */
    fun selectDeptAndChildById(parentId: Long): List<Long> {
        val children = selectList(
            KtQueryWrapper(SysDept::class.java).apply("FIND_IN_SET({0}, ancestors)", parentId)
        )
        return children.mapNotNull { it.deptId } + parentId
    }

    /**
     * 根据角色ID查询部门树信息
     */
    @Select(
        """
        SELECT DISTINCT d.dept_id
        FROM sys_dept d
        JOIN sys_role_dept rd ON d.dept_id = rd.dept_id
        WHERE rd.role_id = #{roleId}
        ORDER BY d.dept_id
        """
    )
    fun selectDeptListByRoleId(roleId: Long, deptCheckStrictly: Boolean): List<Long>
}