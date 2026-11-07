package com.soy.system.service

import com.soy.system.domain.bo.SysUserProfileBo
import com.soy.system.domain.vo.SysUserVo

interface ISysUserService {
    fun selectUserById(userId: Long): SysUserVo?

    fun selectUserRoleGroup(userId: Long): String

    fun selectUserPostGroup(userId: Long): String

    fun checkPhoneUnique(userId: Long?, phoneNumber: String?): Boolean

    fun checkEmailUnique(userId: Long?, email: String?): Boolean

    fun updateUserProfile(userId: Long, profile: SysUserProfileBo): Int

    fun resetUserPwd(userId: Long, password: String): Int
}