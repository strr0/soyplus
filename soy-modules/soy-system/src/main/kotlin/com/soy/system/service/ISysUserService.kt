package com.soy.system.service

import com.soy.common.core.domain.PageResult
import com.soy.common.mybatis.core.page.PageQuery
import com.soy.system.domain.bo.SysUserBo
import com.soy.system.domain.vo.SysUserExportVo
import com.soy.system.domain.vo.SysUserVo

/**
 * 用户 业务层
 *
 * @author Lion Li
 */
interface ISysUserService {
    /**
     * 根据条件分页查询用户列表
     */
    fun selectPageUserList(user: SysUserBo, pageQuery: PageQuery): PageResult<SysUserVo>

    /**
     * 导出用户列表
     */
    fun selectUserExportList(user: SysUserBo): List<SysUserExportVo>

    /**
     * 根据条件分页查询已分配用户角色列表
     */
    fun selectAllocatedList(user: SysUserBo, pageQuery: PageQuery): PageResult<SysUserVo>

    /**
     * 根据条件分页查询未分配用户角色列表
     */
    fun selectUnallocatedList(user: SysUserBo, pageQuery: PageQuery): PageResult<SysUserVo>

    /**
     * 通过用户名查询用户
     */
    fun selectUserByUserName(userName: String): SysUserVo?

    /**
     * 通过手机号查询用户
     */
    fun selectUserByPhoneNumber(phoneNumber: String): SysUserVo?

    /**
     * 通过用户ID查询用户
     */
    fun selectUserById(userId: Long): SysUserVo?

    /**
     * 通过用户ID串查询用户
     */
    fun selectUserByIds(userIds: List<Long>, deptId: Long?): List<SysUserVo>

    /**
     * 根据用户ID查询用户所属角色组
     */
    fun selectUserRoleGroup(userId: Long): String

    /**
     * 根据用户ID查询用户所属岗位组
     */
    fun selectUserPostGroup(userId: Long): String

    /**
     * 校验用户账号是否唯一
     */
    fun checkUserNameUnique(user: SysUserBo): Boolean

    /**
     * 校验手机号码是否唯一
     */
    fun checkPhoneUnique(user: SysUserBo): Boolean

    /**
     * 校验email是否唯一
     */
    fun checkEmailUnique(user: SysUserBo): Boolean

    /**
     * 校验用户是否允许操作
     */
    fun checkUserAllowed(userId: Long)

    /**
     * 校验用户是否有数据权限
     */
    fun checkUserDataScope(userId: Long)

    /**
     * 新增用户信息
     */
    fun insertUser(user: SysUserBo): Int

    /**
     * 注册用户信息
     */
    fun registerUser(user: SysUserBo): Boolean

    /**
     * 修改用户信息
     */
    fun updateUser(user: SysUserBo): Int

    /**
     * 修改用户导入信息（保留角色与岗位关联）
     */
    fun updateUserImport(user: SysUserBo): Int

    /**
     * 用户授权角色
     */
    fun insertUserAuth(userId: Long, roleIds: Array<Long>)

    /**
     * 修改用户状态
     */
    fun updateUserStatus(userId: Long, status: String): Int

    /**
     * 修改用户基本信息
     */
    fun updateUserProfile(user: SysUserBo): Int

    /**
     * 重置用户密码
     */
    fun resetUserPwd(userId: Long, password: String): Int

    /**
     * 通过用户ID删除用户
     */
    fun deleteUserById(userId: Long): Int

    /**
     * 批量删除用户信息
     */
    fun deleteUserByIds(userIds: Array<Long>): Int

    /**
     * 通过部门id查询当前部门所有用户
     */
    fun selectUserListByDept(deptId: Long): List<SysUserVo>
}
