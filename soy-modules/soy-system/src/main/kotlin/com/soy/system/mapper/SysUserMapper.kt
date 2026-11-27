package com.soy.system.mapper

import com.baomidou.mybatisplus.core.conditions.Wrapper
import com.baomidou.mybatisplus.core.toolkit.Constants
import com.baomidou.mybatisplus.extension.kotlin.KtQueryWrapper
import com.baomidou.mybatisplus.extension.plugins.pagination.Page
import com.soy.common.mybatis.core.mapper.BaseMapperPlus
import com.soy.system.domain.SysUser
import com.soy.system.domain.bo.SysUserBo
import com.soy.system.domain.vo.SysUserExportVo
import com.soy.system.domain.vo.SysUserVo
import org.apache.ibatis.annotations.Mapper
import org.apache.ibatis.annotations.Param
import org.apache.ibatis.annotations.Select

/**
 * 用户表 数据层
 */
@Mapper
interface SysUserMapper : BaseMapperPlus<SysUser, SysUserVo> {
    /**
     * 分页查询用户列表，并进行数据权限控制
     */
    fun selectPageUserList(page: Page<SysUser>, wrapper: Wrapper<SysUser>): Page<SysUserVo> {
        return this.selectVoPage(page, wrapper)
    }

    /**
     * 查询用户列表，并进行数据权限控制
     */
    fun selectUserList(wrapper: Wrapper<SysUser>): List<SysUserVo> {
        return this.selectVoList(wrapper)
    }

    /**
     * 根据条件分页查询用户列表
     */
    @Select(
        """
        <script>
        SELECT u.user_id, u.user_name, u.dept_id, u.nick_name, u.email, u.phone_number,
               u.gender, u.status, u.login_ip, u.login_date, leader.user_name AS leader_name
        FROM sys_user u
        LEFT JOIN sys_dept d ON d.dept_id = u.dept_id
        LEFT JOIN sys_user leader ON leader.user_id = d.leader
        WHERE u.del_flag = '0'
        <if test="user.userName != null and user.userName != ''">
            AND u.user_name LIKE CONCAT('%', #{user.userName}, '%')
        </if>
        <if test="user.nickName != null and user.nickName != ''">
            AND u.nick_name LIKE CONCAT('%', #{user.nickName}, '%')
        </if>
        <if test="user.status != null and user.status != ''">
            AND u.status = #{user.status}
        </if>
        <if test="user.phoneNumber != null and user.phoneNumber != ''">
            AND u.phone_number LIKE CONCAT('%', #{user.phoneNumber}, '%')
        </if>
        <if test="user.beginTime != null and user.beginTime != ''">
            AND u.create_time &gt;= #{user.beginTime}
        </if>
        <if test="user.endTime != null and user.endTime != ''">
            AND u.create_time &lt;= #{user.endTime}
        </if>
        <if test="deptIds != null and deptIds.size() > 0">
            AND u.dept_id IN
            <foreach collection="deptIds" item="deptId" open="(" separator="," close=")">
                #{deptId}
            </foreach>
        </if>
        ORDER BY u.user_id
        </script>
        """
    )
    fun selectUserExportList(@Param("user") user: SysUserBo, @Param("deptIds") deptIds: List<Long>): List<SysUserExportVo>

    /**
     * 根据条件分页查询已配用户角色列表
     */
    fun selectAllocatedList(page: Page<SysUser>, user: SysUserBo): Page<SysUserVo> {
        val wrapper = KtQueryWrapper(SysUser::class.java)
            .like(!user.userName.isNullOrBlank(), SysUser::userName, user.userName)
            .eq(!user.status.isNullOrBlank(), SysUser::status, user.status)
            .like(!user.phoneNumber.isNullOrBlank(), SysUser::phoneNumber, user.phoneNumber)
        wrapper.apply("user_id IN (SELECT user_id FROM sys_user_role WHERE role_id = {0})", user.roleId!!)
        wrapper.orderByAsc(SysUser::userId)
        return selectVoPage(page, wrapper)
    }

    /**
     * 根据条件分页查询未分配用户角色列表
     */
    fun selectUnallocatedList(page: Page<SysUser>, user: SysUserBo, userIds: List<Long>): Page<SysUserVo> {
        val wrapper = KtQueryWrapper(SysUser::class.java)
            .like(!user.userName.isNullOrBlank(), SysUser::userName, user.userName)
            .eq(!user.status.isNullOrBlank(), SysUser::status, user.status)
            .like(!user.phoneNumber.isNullOrBlank(), SysUser::phoneNumber, user.phoneNumber)
        if (userIds.isNotEmpty()) {
            wrapper.notIn(SysUser::userId, userIds)
        }
        wrapper.orderByAsc(SysUser::userId)
        return selectVoPage(page, wrapper)
    }

    /**
     * 根据用户ID统计用户数量
     */
    fun countUserById(userId: Long): Long {
        return this.selectCount(KtQueryWrapper(SysUser::class.java).eq(SysUser::userId, userId))
    }

    override fun update(
        @Param(Constants.ENTITY) user: SysUser,
        @Param(Constants.WRAPPER) updateWrapper: Wrapper<SysUser>,
    ): Int

    override fun updateById(@Param(Constants.ENTITY) user: SysUser): Int
}