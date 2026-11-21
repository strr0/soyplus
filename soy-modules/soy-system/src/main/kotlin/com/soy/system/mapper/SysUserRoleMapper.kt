package com.soy.system.mapper

import com.baomidou.mybatisplus.extension.kotlin.KtQueryWrapper
import com.soy.common.mybatis.core.mapper.BaseMapperPlus
import com.soy.system.domain.SysUserRole
import org.apache.ibatis.annotations.Mapper

/**
 * 用户与角色关联表 数据层
 */
@Mapper
interface SysUserRoleMapper : BaseMapperPlus<SysUserRole, SysUserRole> {
    /**
     * 根据角色ID查询关联的用户ID列表
     */
    fun selectUserIdsByRoleId(roleId: Long): List<Long> {
        return this.selectList(KtQueryWrapper(SysUserRole::class.java).eq(SysUserRole::roleId, roleId))
            .map { it.userId!! }
    }
}
