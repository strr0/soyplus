package com.soy.system.service.impl

import com.baomidou.mybatisplus.extension.kotlin.KtQueryWrapper
import com.baomidou.mybatisplus.extension.kotlin.KtUpdateWrapper
import com.soy.system.domain.SysUser
import com.soy.system.domain.bo.SysUserProfileBo
import com.soy.system.domain.vo.SysRoleVo
import com.soy.system.domain.vo.SysUserVo
import com.soy.system.mapper.SysPostMapper
import com.soy.system.mapper.SysRoleMapper
import com.soy.system.mapper.SysUserMapper
import com.soy.system.service.ISysUserService
import jakarta.enterprise.context.ApplicationScoped

/**
 * 用户业务层（对齐 RuoYi SysUserServiceImpl 的 getInfo 与个人中心部分）。
 */
@ApplicationScoped
class SysUserServiceImpl(
    private val userMapper: SysUserMapper,
    private val roleMapper: SysRoleMapper,
    private val postMapper: SysPostMapper,
) : ISysUserService {

    /**
     * 通过用户ID查询用户信息（含角色列表）。
     */
    override fun selectUserById(userId: Long): SysUserVo? {
        val vo = userMapper.selectVoById(userId, SysUserVo::class.java) ?: return null
        vo.roles = roleMapper.selectRolesByUserId(userId).map {
            SysRoleVo(
                roleId = it.roleId,
                roleName = it.roleName,
                roleKey = it.roleKey,
                roleSort = it.roleSort,
                dataScope = it.dataScope,
                status = it.status,
            )
        }
        return vo
    }

    /**
     * 查询用户所属角色组（角色名以逗号拼接，无角色返回空串）。
     */
    override fun selectUserRoleGroup(userId: Long): String =
        roleMapper.selectRolesByUserId(userId).joinToString(",") { it.roleName }

    /**
     * 查询用户所属岗位组（岗位名以逗号拼接，无岗位返回空串）。
     */
    override fun selectUserPostGroup(userId: Long): String =
        postMapper.selectPostsByUserId(userId).joinToString(",") { it.postName }

    /**
     * 校验手机号是否唯一（排除自身 userId）。
     */
    override fun checkPhoneUnique(userId: Long?, phoneNumber: String?): Boolean {
        val wrapper = KtQueryWrapper(SysUser::class.java).eq(SysUser::phoneNumber, phoneNumber)
        if (userId != null) {
            wrapper.ne(SysUser::userId, userId)
        }
        return userMapper.selectCount(wrapper) == 0L
    }

    /**
     * 校验邮箱是否唯一（排除自身 userId）。
     */
    override fun checkEmailUnique(userId: Long?, email: String?): Boolean {
        val wrapper = KtQueryWrapper(SysUser::class.java).eq(SysUser::email, email)
        if (userId != null) {
            wrapper.ne(SysUser::userId, userId)
        }
        return userMapper.selectCount(wrapper) == 0L
    }

    /**
     * 修改用户个人信息（仅更新非空字段，对齐 RuoYi setIfPresent 语义）。
     */
    override fun updateUserProfile(userId: Long, profile: SysUserProfileBo): Int {
        val wrapper = KtUpdateWrapper(SysUser::class.java).eq(SysUser::userId, userId)
        profile.nickName?.let { wrapper.set(SysUser::nickName, it) }
        profile.avatar?.let { wrapper.set(SysUser::avatar, it) }
        profile.phoneNumber?.let { wrapper.set(SysUser::phoneNumber, it) }
        profile.email?.let { wrapper.set(SysUser::email, it) }
        profile.gender?.let { wrapper.set(SysUser::gender, it) }
        return userMapper.update(null, wrapper)
    }

    /**
     * 重置用户密码（仅更新密码列）。
     */
    override fun resetUserPwd(userId: Long, password: String): Int {
        val wrapper = KtUpdateWrapper(SysUser::class.java)
            .set(SysUser::password, password)
            .eq(SysUser::userId, userId)
        return userMapper.update(null, wrapper)
    }
}