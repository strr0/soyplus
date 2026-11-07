package com.soy.admin.web.service

import cn.dev33.satoken.context.SaHolder
import cn.dev33.satoken.exception.NotLoginException
import cn.dev33.satoken.stp.StpUtil
import com.baomidou.mybatisplus.extension.kotlin.KtUpdateWrapper
import com.soy.common.core.constant.CacheNames
import com.soy.common.core.constant.Constants
import com.soy.common.core.exception.ServiceException
import com.soy.common.log.event.LoginInfoEvent
import com.soy.common.redis.utils.RedisUtils
import com.soy.common.satoken.utils.LoginHelper
import com.soy.system.api.domain.PostDTO
import com.soy.system.api.domain.RoleDTO
import com.soy.system.api.model.LoginUser
import com.soy.system.domain.SysUser
import com.soy.system.mapper.SysUserMapper
import com.soy.system.service.ISysDeptService
import com.soy.system.service.ISysPermissionService
import com.soy.system.service.ISysPostService
import com.soy.system.service.ISysRoleService
import jakarta.enterprise.context.ApplicationScoped
import jakarta.enterprise.event.Event
import org.eclipse.microprofile.config.inject.ConfigProperty
import java.time.Duration
import java.time.LocalDateTime

/**
 * 登录校验方法（对齐 RuoYi SysLoginService，仅密码登录闭环；社交/在线用户/欢迎推送随后续模块补充）。
 */
@ApplicationScoped
class SysLoginService(
    private val userMapper: SysUserMapper,
    private val deptService: ISysDeptService,
    private val roleService: ISysRoleService,
    private val postService: ISysPostService,
    private val permissionService: ISysPermissionService,
    private val loginInfoEvents: Event<LoginInfoEvent>,
    @ConfigProperty(name = "user.password.max-retry-count", defaultValue = "5") private val maxRetryCount: Int,
    @ConfigProperty(name = "user.password.lock-time", defaultValue = "10") private val lockTime: Int,
) {

    /**
     * 退出登录：记录退出日志并注销会话。
     */
    fun logout() {
        val loginUser = LoginHelper.getLoginUser<LoginUser>()
        if (loginUser != null) {
            recordLoginInfo(loginUser.username, Constants.LOGOUT, "退出成功")
        }
        try {
            StpUtil.logout()
        } catch (e: NotLoginException) {
            // 未登录态注销忽略
        }
    }

    /**
     * 记录登录信息（请求线程采集上下文，异步落库）。
     */
    fun recordLoginInfo(username: String?, status: String, message: String) {
        val event = LoginInfoEvent(username = username, status = status, message = message)
        val request = try {
            SaHolder.getRequest()
        } catch (e: Exception) {
            null
        }
        if (request != null) {
            event.ip = LoginHelper.getClientIP()
            event.userAgent = request.getHeader("User-Agent")
            event.clientId = request.getHeader(LoginHelper.CLIENT_KEY)
        }
        loginInfoEvents.fireAsync(event)
    }

    /**
     * 根据用户实体组装登录态上下文（部门、角色、岗位与权限）。
     */
    fun buildLoginUser(user: SysUser): LoginUser {
        val loginUser = LoginUser()
        val userId = user.userId ?: throw IllegalArgumentException("用户ID不能为空")
        loginUser.userId = userId
        loginUser.deptId = user.deptId
        loginUser.username = user.userName
        loginUser.nickname = user.nickName
        loginUser.userType = user.userType
        val deptId = user.deptId
        if (deptId != null) {
            val dept = deptService.selectDeptById(deptId)
            loginUser.deptName = dept?.deptName ?: ""
            loginUser.deptCategory = dept?.deptCategory ?: ""
        }
        loginUser.menuPermission = permissionService.getMenuPermission(userId)
        loginUser.rolePermission = permissionService.getRolePermission(userId)
        val roles = roleService.selectRolesByUserId(userId).map {
            RoleDTO(roleId = it.roleId, roleName = it.roleName, roleKey = it.roleKey, dataScope = it.dataScope)
        }
        loginUser.roles = roles
        loginUser.dataScopeRoleMap = permissionService.getDataScopeRoleMap(roles)
        loginUser.posts = postService.selectPostsByUserId(userId).map {
            PostDTO(postId = it.postId, deptId = it.deptId, postCode = it.postCode, postName = it.postName, postCategory = it.postCategory)
        }
        return loginUser
    }

    /**
     * 更新用户最近一次登录IP与登录时间（仅更新指定列，避免实体默认值覆盖）。
     */
    fun updateLastLoginInfo(userId: Long, ip: String?) {
        val now = LocalDateTime.now()
        val wrapper = KtUpdateWrapper(SysUser::class.java)
            .eq(SysUser::userId, userId)
            .set(SysUser::loginIp, ip)
            .set(SysUser::loginDate, now)
            .set(SysUser::updateBy, userId)
            .set(SysUser::updateTime, now)
        userMapper.update(null, wrapper)
    }

    /**
     * 登录失败次数校验，成功后清空失败计数（authenticate 返回 true 表示本次认证失败）。
     */
    fun checkLogin(username: String, authenticate: () -> Boolean) {
        val errorKey = CacheNames.PWD_ERR_CNT_KEY + username
        var errorNumber = RedisUtils.getCacheObject<Int>(errorKey) ?: 0
        if (errorNumber >= maxRetryCount) {
            val msg = "密码输入错误${maxRetryCount}次，账户锁定${lockTime}分钟"
            recordLoginInfo(username, Constants.LOGIN_FAIL, msg)
            throw ServiceException(msg)
        }
        if (authenticate()) {
            errorNumber++
            RedisUtils.setCacheObject(errorKey, errorNumber, Duration.ofMinutes(lockTime.toLong()))
            if (errorNumber >= maxRetryCount) {
                val msg = "密码输入错误${maxRetryCount}次，账户锁定${lockTime}分钟"
                recordLoginInfo(username, Constants.LOGIN_FAIL, msg)
                throw ServiceException(msg)
            }
            val msg = "密码输入错误${errorNumber}次"
            recordLoginInfo(username, Constants.LOGIN_FAIL, msg)
            throw ServiceException(msg)
        }
        RedisUtils.deleteObject(errorKey)
    }
}