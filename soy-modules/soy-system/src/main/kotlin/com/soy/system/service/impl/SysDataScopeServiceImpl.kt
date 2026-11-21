package com.soy.system.service.impl

import cn.hutool.core.collection.CollUtil
import cn.hutool.core.util.ObjectUtil
import com.baomidou.mybatisplus.extension.kotlin.KtQueryWrapper
import com.soy.common.core.constant.CacheNames
import com.soy.common.core.utils.StringUtils
import com.soy.system.domain.SysRoleDept
import com.soy.system.mapper.SysDeptMapper
import com.soy.system.mapper.SysRoleDeptMapper
import com.soy.system.service.ISysDataScopeService
import io.quarkus.cache.CacheResult
import jakarta.enterprise.context.ApplicationScoped

/**
 * 数据权限 实现
 */
@ApplicationScoped
class SysDataScopeServiceImpl(
    private val roleDeptMapper: SysRoleDeptMapper,
    private val deptMapper: SysDeptMapper,
) : ISysDataScopeService {
    /**
     * 获取角色自定义权限
     *
     * @param roleId 角色Id
     * @return 逗号分隔的部门 id 字符串，未配置时返回 `-1`
     */
    @CacheResult(cacheName = CacheNames.SYS_ROLE_CUSTOM)
    override fun getRoleCustom(roleId: Long): String {
        if (ObjectUtil.isNull(roleId)) {
            return "-1"
        }
        val list: List<SysRoleDept> = roleDeptMapper.selectList(KtQueryWrapper(SysRoleDept::class.java).eq(SysRoleDept::roleId, roleId))
        if (CollUtil.isNotEmpty(list)) {
            return list.map { it.deptId }.joinToString(StringUtils.SEPARATOR)
        }
        return "-1"
    }

    /**
     * 获取部门及以下权限
     *
     * @param deptId 部门Id
     * @return 当前部门及其子部门的逗号分隔 id 字符串，未查询到时返回 `-1`
     */
    @CacheResult(cacheName = CacheNames.SYS_DEPT_AND_CHILD)
    override fun getDeptAndChild(deptId: Long): String {
        if (ObjectUtil.isNull(deptId)) {
            return "-1"
        }
        val deptIds: List<Long> = deptMapper.selectDeptAndChildById(deptId)
        return if (CollUtil.isNotEmpty(deptIds)) deptIds.map { it.toString() }.joinToString(StringUtils.SEPARATOR) else "-1"
    }
}
