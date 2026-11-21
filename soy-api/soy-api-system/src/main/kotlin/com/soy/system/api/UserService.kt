package com.soy.system.api

import com.soy.system.api.domain.UserDTO

/**
 * 通用 用户服务
 */
interface UserService {
    /**
     * 通过用户ID查询用户账户
     */
    fun selectUserNameById(userId: Long): String?

    /**
     * 通过用户ID查询用户昵称
     */
    fun selectNicknameById(userId: Long): String?

    /**
     * 通过用户ID查询用户昵称
     */
    fun selectNicknameByIds(userIds: String): String?

    /**
     * 通过用户ID查询用户手机号
     */
    fun selectPhonenumberById(userId: Long): String?

    /**
     * 通过用户ID查询用户邮箱
     */
    fun selectEmailById(userId: Long): String?

    /**
     * 通过用户ID查询用户
     */
    fun selectById(userId: Long): UserDTO

    /**
     * 通过用户ID查询用户列表
     */
    fun selectListByIds(userIds: List<Long>): List<UserDTO>

    /**
     * 通过角色ID查询用户ID
     */
    fun selectUserIdsByRoleIds(roleIds: List<Long>): List<Long>

    /**
     * 通过角色ID查询用户
     */
    fun selectUsersByRoleIds(roleIds: List<Long>): List<UserDTO>

    /**
     * 通过部门ID查询用户
     */
    fun selectUsersByDeptIds(deptIds: List<Long>): List<UserDTO>

    /**
     * 通过部门ID查询用户ID
     */
    fun selectUserIdsByDeptIds(deptIds: List<Long>): List<Long>

    /**
     * 通过岗位ID查询用户
     */
    fun selectUsersByPostIds(postIds: List<Long>): List<UserDTO>

    /**
     * 通过岗位ID查询用户ID
     */
    fun selectUserIdsByPostIds(postIds: List<Long>): List<Long>

    /**
     * 根据用户 ID 列表查询用户昵称映射关系
     */
    fun selectUserNicksByIds(userIds: List<Long>): Map<Long, String>
}
