package com.soy.system.service.impl

import cn.hutool.core.bean.BeanUtil
import cn.hutool.core.collection.CollUtil
import cn.hutool.core.convert.Convert
import cn.hutool.core.util.ArrayUtil
import cn.hutool.core.util.ObjectUtil
import com.baomidou.mybatisplus.core.conditions.Wrapper
import com.baomidou.mybatisplus.extension.kotlin.KtQueryWrapper
import com.baomidou.mybatisplus.extension.kotlin.KtUpdateWrapper
import com.baomidou.mybatisplus.extension.plugins.pagination.Page
import com.fasterxml.jackson.databind.ObjectMapper
import com.soy.common.core.constant.CacheNames
import com.soy.common.core.constant.SystemConstants
import com.soy.common.core.domain.PageResult
import com.soy.common.core.exception.ServiceException
import com.soy.common.core.utils.StringUtils
import com.soy.common.mybatis.annotation.DataColumn
import com.soy.common.mybatis.annotation.DataPermission
import com.soy.common.mybatis.core.page.PageQuery
import com.soy.common.mybatis.helper.DataPermissionHelper
import com.soy.common.satoken.utils.LoginHelper
import com.soy.system.api.UserService
import com.soy.system.api.domain.UserDTO
import com.soy.system.domain.SysUser
import com.soy.system.domain.SysUserPost
import com.soy.system.domain.SysUserRole
import com.soy.system.domain.bo.SysUserBo
import com.soy.system.domain.vo.SysPostVo
import com.soy.system.domain.vo.SysRoleVo
import com.soy.system.domain.vo.SysUserExportVo
import com.soy.system.domain.vo.SysUserVo
import com.soy.system.mapper.SysDeptMapper
import com.soy.system.mapper.SysPostMapper
import com.soy.system.mapper.SysRoleMapper
import com.soy.system.mapper.SysUserMapper
import com.soy.system.mapper.SysUserPostMapper
import com.soy.system.mapper.SysUserRoleMapper
import com.soy.system.service.ISysDeptService
import com.soy.system.service.ISysUserService
import io.quarkus.cache.CacheResult
import jakarta.enterprise.context.ApplicationScoped
import jakarta.transaction.Transactional
import java.util.Arrays

/**
 * 用户 业务层处理
 */
@ApplicationScoped
class SysUserServiceImpl(
    private val userMapper: SysUserMapper,
    private val deptMapper: SysDeptMapper,
    private val roleMapper: SysRoleMapper,
    private val postMapper: SysPostMapper,
    private val userRoleMapper: SysUserRoleMapper,
    private val userPostMapper: SysUserPostMapper,
    private val deptService: ISysDeptService,
    private val objectMapper: ObjectMapper,
) : ISysUserService, UserService {

    /**
     * 分页查询用户列表。
     */
    @DataPermission(
        DataColumn(key = ["deptName"], value = ["dept_id"]),
        DataColumn(key = ["userName"], value = ["create_by"]),
    )
    override fun selectPageUserList(user: SysUserBo, pageQuery: PageQuery): PageResult<SysUserVo> {
        val page: Page<SysUserVo> = userMapper.selectPageUserList(
            pageQuery.build<SysUser>(),
            DataPermissionHelper.ignore { buildQueryWrapper(user) },
        )
        DataPermissionHelper.ignore { fillDeptNames(page.records) }
        return PageResult.build<SysUserVo>(page.records, page.total)
    }

    /**
     * 根据条件分页查询用户列表
     */
    @DataPermission(
        DataColumn(key = ["deptName"], value = ["d.dept_id"]),
        DataColumn(key = ["userName"], value = ["u.create_by"]),
    )
    override fun selectUserExportList(user: SysUserBo): List<SysUserExportVo> {
        val deptIds = DataPermissionHelper.ignore {
            user.deptId?.let { deptMapper.selectDeptAndChildById(it) } ?: emptyList()
        }
        return userMapper.selectUserExportList(user, deptIds)
    }

    private fun fillDeptNames(users: List<SysUserVo>) {
        val deptIds = users.mapNotNull { it.deptId }.distinct()
        if (deptIds.isEmpty()) {
            return
        }
        val deptNames = deptMapper.selectByIds(deptIds).associate { it.deptId to it.deptName }
        users.forEach { it.deptName = deptNames[it.deptId] }
    }

    /**
     * 构造用户列表查询条件。
     */
    private fun buildQueryWrapper(user: SysUserBo): Wrapper<SysUser> {
        val wrapper: KtQueryWrapper<SysUser> = KtQueryWrapper(SysUser::class.java)
            .eq(user.userId != null, SysUser::userId, user.userId)
            .`in`(
                StringUtils.isNotBlank(user.userIds),
                SysUser::userId,
                StringUtils.splitTo(user.userIds, Convert::toLong)
            )
            .like(StringUtils.isNotEmpty(user.userName), SysUser::userName, user.userName)
            .like(StringUtils.isNotEmpty(user.nickName), SysUser::nickName, user.nickName)
            .eq(StringUtils.isNotEmpty(user.status), SysUser::status, user.status)
            .like(StringUtils.isNotEmpty(user.phoneNumber), SysUser::phoneNumber, user.phoneNumber)
            .ge(StringUtils.isNotEmpty(user.beginTime), SysUser::createTime, user.beginTime)
            .le(StringUtils.isNotEmpty(user.endTime), SysUser::createTime, user.endTime)
            .and(ObjectUtil.isNotNull(user.deptId), { w ->
                val ids: List<Long> = deptMapper.selectDeptAndChildById(user.deptId!!)
                w.`in`(SysUser::deptId, ids)
            })
            .orderByAsc(SysUser::userId)
        if (StringUtils.isNotBlank(user.excludeUserIds)) {
            wrapper.notIn(SysUser::userId, StringUtils.splitTo(user.excludeUserIds, Convert::toLong))
        }
        return wrapper
    }

    /**
     * 根据条件分页查询已分配用户角色列表
     */
    @DataPermission(
        DataColumn(key = ["deptName"], value = ["dept_id"]),
        DataColumn(key = ["userName"], value = ["create_by"]),
    )
    override fun selectAllocatedList(user: SysUserBo, pageQuery: PageQuery): PageResult<SysUserVo> {
        val page: Page<SysUserVo> = userMapper.selectAllocatedList(pageQuery.build<SysUser>(), user)
        DataPermissionHelper.ignore { fillDeptNames(page.records) }
        return PageResult.build<SysUserVo>(page.records, page.total)
    }

    /**
     * 根据条件分页查询未分配用户角色列表
     */
    @DataPermission(
        DataColumn(key = ["deptName"], value = ["dept_id"]),
        DataColumn(key = ["userName"], value = ["create_by"]),
    )
    override fun selectUnallocatedList(user: SysUserBo, pageQuery: PageQuery): PageResult<SysUserVo> {
        val userIds: List<Long> = DataPermissionHelper.ignore {
            userRoleMapper.selectUserIdsByRoleId(user.roleId!!)
        }
        val page: Page<SysUserVo> = userMapper.selectUnallocatedList(pageQuery.build<SysUser>(), user, userIds)
        DataPermissionHelper.ignore { fillDeptNames(page.records) }
        return PageResult.build<SysUserVo>(page.records, page.total)
    }

    /**
     * 通过用户名查询用户
     */
    override fun selectUserByUserName(userName: String): SysUserVo? {
        return userMapper.selectVoOne(KtQueryWrapper(SysUser::class.java).eq(SysUser::userName, userName))
    }

    /**
     * 通过手机号查询用户
     */
    override fun selectUserByPhoneNumber(phoneNumber: String): SysUserVo? {
        return userMapper.selectVoOne(KtQueryWrapper(SysUser::class.java).eq(SysUser::phoneNumber, phoneNumber))
    }

    /**
     * 通过用户ID查询用户
     */
    override fun selectUserById(userId: Long): SysUserVo? {
        val user: SysUserVo? = userMapper.selectVoById(userId)
        if (user == null) {
            return user
        }
        user.roles = roleMapper.selectRolesByUserId(user.userId!!)
        fillDeptNames(listOf(user))
        return user
    }

    /**
     * 通过用户ID串查询用户
     */
    @DataPermission(
        DataColumn(key = ["deptName"], value = ["dept_id"]),
        DataColumn(key = ["userName"], value = ["create_by"]),
    )
    override fun selectUserByIds(userIds: List<Long>, deptId: Long?): List<SysUserVo> {
        val users = userMapper.selectUserList(KtQueryWrapper(SysUser::class.java)
            .eq(SysUser::status, SystemConstants.NORMAL)
            .eq(deptId != null, SysUser::deptId, deptId)
            .`in`(CollUtil.isNotEmpty(userIds), SysUser::userId, userIds)
        )
        DataPermissionHelper.ignore { fillDeptNames(users) }
        return users
    }

    /**
     * 查询用户所属角色组
     */
    override fun selectUserRoleGroup(userId: Long): String {
        val list: List<SysRoleVo> = roleMapper.selectRolesByUserId(userId)
        if (CollUtil.isEmpty(list)) {
            return ""
        }
        return list.map { it.roleName }.joinToString(StringUtils.SEPARATOR)
    }

    /**
     * 查询用户所属岗位组
     */
    override fun selectUserPostGroup(userId: Long): String {
        val list: List<SysPostVo> = postMapper.selectPostsByUserId(userId)
        if (CollUtil.isEmpty(list)) {
            return ""
        }
        return list.map { it.postName }.joinToString(StringUtils.SEPARATOR)
    }

    /**
     * 校验用户账号是否唯一
     */
    override fun checkUserNameUnique(user: SysUserBo): Boolean {
        val exist: Boolean = userMapper.exists(KtQueryWrapper(SysUser::class.java)
            .eq(SysUser::userName, user.userName)
            .ne(user.userId != null, SysUser::userId, user.userId))
        return !exist
    }

    /**
     * 校验手机号码是否唯一
     */
    override fun checkPhoneUnique(user: SysUserBo): Boolean {
        val exist: Boolean = userMapper.exists(KtQueryWrapper(SysUser::class.java)
            .eq(SysUser::phoneNumber, user.phoneNumber)
            .ne(user.userId != null, SysUser::userId, user.userId))
        return !exist
    }

    /**
     * 校验email是否唯一
     */
    override fun checkEmailUnique(user: SysUserBo): Boolean {
        val exist: Boolean = userMapper.exists(KtQueryWrapper(SysUser::class.java)
            .eq(SysUser::email, user.email)
            .ne(user.userId != null, SysUser::userId, user.userId))
        return !exist
    }

    /**
     * 校验用户是否允许操作
     */
    override fun checkUserAllowed(userId: Long) {
        if (ObjectUtil.isNotNull(userId) && LoginHelper.isSuperAdmin(userId)) {
            throw ServiceException("不允许操作超级管理员用户")
        }
    }

    /**
     * 校验用户是否有数据权限
     */
    @DataPermission(
        DataColumn(key = ["deptName"], value = ["dept_id"]),
        DataColumn(key = ["userName"], value = ["create_by"]),
    )
    override fun checkUserDataScope(userId: Long) {
        if (ObjectUtil.isNull(userId)) {
            return
        }
        if (LoginHelper.isSuperAdmin()) {
            return
        }
        if (userMapper.countUserById(userId) == 0L) {
            throw ServiceException("没有权限访问用户数据！")
        }
    }

    /**
     * 新增保存用户信息
     */
    @DataPermission(
        DataColumn(key = ["deptName"], value = ["dept_id"]),
        DataColumn(key = ["userName"], value = ["create_by"]),
    )
    @Transactional
    override fun insertUser(user: SysUserBo): Int {
        deptService.checkDeptDataScope(user.deptId)
        val sysUser: SysUser = objectMapper.convertValue(user, SysUser::class.java)
        val rows: Int = userMapper.insert(sysUser)
        user.userId = sysUser.userId
        insertUserPost(user, false)
        insertUserRole(user, false)
        return rows
    }

    /**
     * 注册用户信息
     */
    override fun registerUser(user: SysUserBo): Boolean {
        user.createBy = 0L
        user.updateBy = 0L
        val sysUser: SysUser = objectMapper.convertValue(user, SysUser::class.java)
        return userMapper.insert(sysUser) > 0
    }

    /**
     * 修改保存用户信息
     */
    @DataPermission(
        DataColumn(key = ["deptName"], value = ["dept_id"]),
        DataColumn(key = ["userName"], value = ["create_by"]),
    )
    @Transactional
    override fun updateUser(user: SysUserBo): Int {
        deptService.checkDeptDataScope(user.deptId)
        val sysUser: SysUser = objectMapper.convertValue(user, SysUser::class.java)
        val flag = userMapper.updateById(sysUser)
        if (flag < 1) {
            throw ServiceException("没有权限访问用户数据！")
        }
        insertUserRole(user, true)
        insertUserPost(user, true)
        return flag
    }

    /**
     * 修改用户导入信息（保留角色与岗位关联）。
     */
    @DataPermission(
        DataColumn(key = ["deptName"], value = ["dept_id"]),
        DataColumn(key = ["userName"], value = ["create_by"]),
    )
    @Transactional
    override fun updateUserImport(user: SysUserBo): Int {
        deptService.checkDeptDataScope(user.deptId)
        val sysUser: SysUser = objectMapper.convertValue(user, SysUser::class.java)
        val rows = userMapper.updateById(sysUser)
        if (rows == 0) {
            throw ServiceException("没有权限访问用户数据！")
        }
        return rows
    }

    /**
     * 用户授权角色
     */
    @DataPermission(
        DataColumn(key = ["deptName"], value = ["dept_id"]),
        DataColumn(key = ["userName"], value = ["create_by"]),
    )
    @Transactional
    override fun insertUserAuth(userId: Long, roleIds: Array<Long>) {
        checkUserDataScope(userId)
        insertUserRole(userId, roleIds, true)
    }

    /**
     * 修改用户状态
     */
    @DataPermission(
        DataColumn(key = ["deptName"], value = ["dept_id"]),
        DataColumn(key = ["userName"], value = ["create_by"]),
    )
    override fun updateUserStatus(userId: Long, status: String): Int {
        val rows = userMapper.update(KtUpdateWrapper(SysUser::class.java)
            .set(SysUser::status, status)
            .eq(SysUser::userId, userId))
        if (rows == 0) {
            throw ServiceException("没有权限访问用户数据！")
        }
        return rows
    }

    /**
     * 修改用户基本信息
     */
//    @CacheEvict(cacheNames = CacheNames.SYS_NICKNAME, key = "#user.userId")
    override fun updateUserProfile(user: SysUserBo): Int = DataPermissionHelper.ignore {
        userMapper.update(KtUpdateWrapper(SysUser::class.java)
            .set(StringUtils.isNotBlank(user.nickName), SysUser::nickName, user.nickName)
            .set(user.avatar != null, SysUser::avatar, user.avatar)
            .set(StringUtils.isNotBlank(user.phoneNumber), SysUser::phoneNumber, user.phoneNumber)
            .set(StringUtils.isNotBlank(user.email), SysUser::email, user.email)
            .set(StringUtils.isNotBlank(user.gender), SysUser::gender, user.gender)
            .eq(SysUser::userId, user.userId))
    }

    /**
     * 重置用户密码
     */
    @DataPermission(
        DataColumn(key = ["deptName"], value = ["dept_id"]),
        DataColumn(key = ["userName"], value = ["create_by"]),
    )
    override fun resetUserPwd(userId: Long, password: String): Int {
        val rows = userMapper.update(KtUpdateWrapper(SysUser::class.java)
            .set(SysUser::password, password)
            .eq(SysUser::userId, userId))
        if (rows == 0) {
            throw ServiceException("没有权限访问用户数据！")
        }
        return rows
    }

    /**
     * 新增用户角色信息
     */
    private fun insertUserRole(user: SysUserBo, clear: Boolean) {
        val roleIds = user.roleIds ?: return
        this.insertUserRole(user.userId!!, roleIds, clear)
    }

    /**
     * 新增用户岗位信息
     */
    private fun insertUserPost(user: SysUserBo, clear: Boolean) {
        val postIdArr: Array<Long> = user.postIds ?: emptyArray()
        if (ArrayUtil.isEmpty<Long>(postIdArr)) {
            return
        }
        val postIds = Arrays.asList<Long>(*postIdArr)

        // 校验是否有权限操作这些岗位（含数据权限控制）
        if (postMapper.selectPostCount(postIds) != postIds.size.toLong()) {
            throw ServiceException("没有权限访问岗位的数据")
        }

        DataPermissionHelper.ignore {
            if (clear) {
                userPostMapper.delete(KtQueryWrapper(SysUserPost::class.java).eq(SysUserPost::userId, user.userId))
            }
            val list: List<SysUserPost> = postIds.map {
                val up: SysUserPost = SysUserPost()
                up.userId = user.userId
                up.postId = it
                up
            }
            userPostMapper.insertBatch(list)
        }
    }

    /**
     * 新增用户角色信息
     */
    private fun insertUserRole(userId: Long, roleIds: Array<Long>, clear: Boolean) {
        val roleList = roleIds.distinct().toMutableList()
        if (roleList.isEmpty()) {
            if (clear) {
                DataPermissionHelper.ignore {
                    userRoleMapper.delete(KtQueryWrapper(SysUserRole::class.java).eq(SysUserRole::userId, userId))
                }
            }
            return
        }

        // 非超级管理员，禁止包含超级管理员角色
        if (!LoginHelper.isSuperAdmin(userId)) {
            roleList.remove(SystemConstants.SUPER_ADMIN_ROLE_ID)
        }

        // 移除超管角色后若无剩余角色，说明仅选了超管角色且不允许分配，显式报错
        if (roleList.isEmpty()) {
            throw ServiceException("不允许为普通用户分配超级管理员角色，请至少选择一个其他角色")
        }

        // 校验是否有权限访问这些角色（含数据权限控制）
        if (roleMapper.selectRoleCount(roleList) != roleList.size.toLong()) {
            throw ServiceException("没有权限访问角色的数据")
        }

        DataPermissionHelper.ignore {
            if (clear) {
                userRoleMapper.delete(KtQueryWrapper(SysUserRole::class.java).eq(SysUserRole::userId, userId))
            }
            val list: List<SysUserRole> = roleList.map {
                val ur: SysUserRole = SysUserRole()
                ur.userId = userId
                ur.roleId = it
                ur
            }
            userRoleMapper.insertBatch(list)
        }
    }

    /**
     * 通过用户ID删除用户
     */
    @DataPermission(
        DataColumn(key = ["deptName"], value = ["dept_id"]),
        DataColumn(key = ["userName"], value = ["create_by"]),
    )
    @Transactional
    override fun deleteUserById(userId: Long): Int {
        checkUserAllowed(userId)
        val flag = userMapper.deleteById(userId)
        if (flag < 1) {
            throw ServiceException("没有权限访问用户数据！")
        }
        DataPermissionHelper.ignore {
            userRoleMapper.delete(KtQueryWrapper(SysUserRole::class.java).eq(SysUserRole::userId, userId))
            userPostMapper.delete(KtQueryWrapper(SysUserPost::class.java).eq(SysUserPost::userId, userId))
        }
        return flag
    }

    /**
     * 批量删除用户信息
     */
    @DataPermission(
        DataColumn(key = ["deptName"], value = ["dept_id"]),
        DataColumn(key = ["userName"], value = ["create_by"]),
    )
    @Transactional
    override fun deleteUserByIds(userIds: Array<Long>): Int {
        val ids = userIds.distinct()
        ids.forEach { checkUserAllowed(it) }
        val flag = userMapper.deleteByIds(ids)
        if (flag != ids.size) {
            throw ServiceException("没有权限访问部分用户数据！")
        }
        DataPermissionHelper.ignore {
            userRoleMapper.delete(KtQueryWrapper(SysUserRole::class.java).`in`(SysUserRole::userId, ids))
            userPostMapper.delete(KtQueryWrapper(SysUserPost::class.java).`in`(SysUserPost::userId, ids))
        }
        return flag
    }

    /**
     * 通过部门id查询当前部门所有用户
     */
    @DataPermission(
        DataColumn(key = ["deptName"], value = ["dept_id"]),
        DataColumn(key = ["userName"], value = ["create_by"]),
    )
    override fun selectUserListByDept(deptId: Long): List<SysUserVo> {
        val users = userMapper.selectUserList(KtQueryWrapper(SysUser::class.java)
            .eq(SysUser::deptId, deptId)
            .orderByAsc(SysUser::userId)
        )
        DataPermissionHelper.ignore { fillDeptNames(users) }
        return users
    }

    /**
     * 通过用户ID查询用户账户
     */
    @CacheResult(cacheName = CacheNames.SYS_USER_NAME)
    override fun selectUserNameById(userId: Long): String? {
        val sysUser: SysUser? = userMapper.selectOne(KtQueryWrapper(SysUser::class.java)
            .eq(SysUser::userId, userId))
        return sysUser?.userName
    }

    /**
     * 通过用户ID查询用户昵称
     */
    @CacheResult(cacheName = CacheNames.SYS_NICKNAME)
    override fun selectNicknameById(userId: Long): String? {
        val sysUser: SysUser? = userMapper.selectOne(KtQueryWrapper(SysUser::class.java)
            .eq(SysUser::userId, userId))
        return sysUser?.nickName
    }

    /**
     * 通过用户ID查询用户昵称
     */
    override fun selectNicknameByIds(userIds: String): String? {
        val list: MutableList<String?> = ArrayList<String?>()
        for (id in StringUtils.splitTo(userIds, Convert::toLong)) {
            val nickname: String? = this.selectNicknameById(id)  // SpringUtils.getAopProxy(this).selectNicknameById(id)
            if (StringUtils.isNotBlank(nickname)) {
                list.add(nickname)
            }
        }
        return list.joinToString(StringUtils.SEPARATOR)
    }

    /**
     * 通过用户ID查询用户手机号
     */
    override fun selectPhonenumberById(userId: Long): String? {
        val sysUser: SysUser? = userMapper.selectOne(KtQueryWrapper(SysUser::class.java)
            .eq(SysUser::userId, userId))
        return sysUser?.phoneNumber
    }

    /**
     * 通过用户ID查询用户邮箱
     */
    override fun selectEmailById(userId: Long): String? {
        val sysUser: SysUser? = userMapper.selectOne(KtQueryWrapper(SysUser::class.java)
            .eq(SysUser::userId, userId))
        return sysUser?.email
    }

    /**
     * 通过用户ID查询用户
     */
    override fun selectById(userId: Long): UserDTO {
        val vo: SysUserVo? = userMapper.selectVoOne(KtQueryWrapper(SysUser::class.java)
            .eq(SysUser::status, SystemConstants.NORMAL)
            .eq(SysUser::userId, userId))
        return objectMapper.convertValue(vo, UserDTO::class.java)
    }

    /**
     * 通过用户ID查询用户列表
     */
    override fun selectListByIds(userIds: List<Long>): List<UserDTO> {
        if (CollUtil.isEmpty(userIds)) {
            return mutableListOf<UserDTO>()
        }
        val list: List<SysUserVo> = userMapper.selectVoList(KtQueryWrapper(SysUser::class.java)
            .eq(SysUser::status, SystemConstants.NORMAL)
            .`in`(SysUser::userId, userIds))
        return BeanUtil.copyToList<UserDTO>(list, UserDTO::class.java)
    }

    /**
     * 通过角色ID查询用户ID
     */
    override fun selectUserIdsByRoleIds(roleIds: List<Long>): List<Long> {
        if (CollUtil.isEmpty(roleIds)) {
            return listOf<Long>()
        }
        val userRoles: List<SysUserRole> = userRoleMapper.selectList(KtQueryWrapper(SysUserRole::class.java)
            .`in`(SysUserRole::roleId, roleIds))
        val userIds: Set<Long> = userRoles.map { it.userId!! }.toSet()
        return ArrayList<Long>(userIds)
    }

    /**
     * 通过角色ID查询用户
     */
    override fun selectUsersByRoleIds(roleIds: List<Long>): List<UserDTO> {
        val userIds = this.selectUserIdsByRoleIds(roleIds)
        return this.selectListByIds(userIds)
    }

    /**
     * 通过部门ID查询用户
     */
    override fun selectUsersByDeptIds(deptIds: List<Long>): List<UserDTO> {
        if (CollUtil.isEmpty(deptIds)) {
            return listOf<UserDTO>()
        }
        val list: List<SysUser> = userMapper.selectList(KtQueryWrapper(SysUser::class.java)
            .eq(SysUser::status, SystemConstants.NORMAL)
            .`in`(SysUser::deptId, deptIds))
        return BeanUtil.copyToList<UserDTO>(list, UserDTO::class.java)
    }

    /**
     * 通过部门ID查询用户ID
     */
    override fun selectUserIdsByDeptIds(deptIds: List<Long>): List<Long> {
        if (CollUtil.isEmpty(deptIds)) {
            return listOf<Long>()
        }
        val list: List<SysUser> = userMapper.selectList(KtQueryWrapper(SysUser::class.java)
            .eq(SysUser::status, SystemConstants.NORMAL)
            .`in`(SysUser::deptId, deptIds))
        return list.map { it.userId!! }
    }

    /**
     * 通过岗位ID查询用户
     */
    override fun selectUsersByPostIds(postIds: List<Long>): List<UserDTO> {
        val userIds = this.selectUserIdsByPostIds(postIds)
        return this.selectListByIds(userIds)
    }

    /**
     * 通过岗位ID查询用户ID
     */
    override fun selectUserIdsByPostIds(postIds: List<Long>): List<Long> {
        if (CollUtil.isEmpty(postIds)) {
            return listOf<Long>()
        }
        val userPosts: List<SysUserPost> = userPostMapper.selectList(KtQueryWrapper(SysUserPost::class.java)
            .`in`(SysUserPost::postId, postIds))
        val userIds: Set<Long> = userPosts.map { it.userId!! }.toSet()
        return ArrayList<Long>(userIds)
    }

    /**
     * 根据用户 ID 列表查询用户昵称映射关系
     */
    override fun selectUserNicksByIds(userIds: List<Long>): Map<Long, String> {
        if (CollUtil.isEmpty(userIds)) {
            return mapOf<Long, String>()
        }
        val list: List<SysUser> = userMapper.selectList(KtQueryWrapper(SysUser::class.java)
            .`in`(SysUser::userId, userIds))
        return list.associate { it.userId!! to it.nickName }
    }
}
