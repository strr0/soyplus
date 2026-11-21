package com.soy.system.mapper

import com.baomidou.mybatisplus.core.conditions.Wrapper
import com.baomidou.mybatisplus.extension.kotlin.KtQueryWrapper
import com.baomidou.mybatisplus.extension.plugins.pagination.Page
import com.soy.common.mybatis.core.mapper.BaseMapperPlus
import com.soy.system.domain.SysRole
import com.soy.system.domain.vo.SysRoleVo
import org.apache.ibatis.annotations.Mapper
import org.apache.ibatis.annotations.Param
import org.apache.ibatis.annotations.Select

/**
 * 角色表 数据层
 */
@Mapper
interface SysRoleMapper : BaseMapperPlus<SysRole, SysRoleVo> {
    /**
     * 分页查询角色列表
     */
    fun selectPageRoleList(page: Page<SysRole>, wrapper: Wrapper<SysRole>): Page<SysRoleVo> {
        return this.selectVoPage(page, wrapper)
    }

    /**
     * 根据条件查询角色数据
     */
    fun selectRoleList(wrapper: Wrapper<SysRole>): List<SysRoleVo> {
        return this.selectVoList(wrapper)
    }

    /**
     * 根据角色ID集合查询角色数量
     */
    fun selectRoleCount(roleIds: List<Long>): Long {
        return this.selectCount(KtQueryWrapper(SysRole::class.java).`in`(SysRole::roleId, roleIds))
    }

    /**
     * 根据角色ID查询角色信息
     */
    fun selectRoleById(roleId: Long): SysRoleVo? {
        return this.selectVoById(roleId)
    }

    /**
     * 根据用户ID查询角色
     */
    @Select(
        "select r.role_id, r.role_name, r.role_key, r.role_sort, r.data_scope, r.status " +
            "from sys_role r " +
            "left join sys_user_role sur on sur.role_id = r.role_id " +
            "where sur.user_id = #{userId} and r.del_flag = '0'"
    )
    fun selectRolesByUserId(@Param("userId") userId: Long): List<SysRoleVo>
}