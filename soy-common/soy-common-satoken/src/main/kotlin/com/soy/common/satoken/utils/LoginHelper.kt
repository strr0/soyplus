package com.soy.common.satoken.utils

import cn.dev33.satoken.context.SaHolder
import cn.dev33.satoken.context.model.SaRequest
import cn.dev33.satoken.exception.SaTokenException
import cn.dev33.satoken.session.SaSession
import cn.dev33.satoken.stp.StpUtil
import cn.dev33.satoken.stp.parameter.SaLoginParameter
import com.soy.common.core.constant.SystemConstants
import com.soy.common.core.enums.UserType
import com.soy.common.core.utils.StringUtils
import com.soy.system.api.model.LoginUser

/**
 * 登录鉴权助手（对齐 RuoYi LoginHelper）。
 *
 * userType 与 deviceType 组合实现多用户体系、多设备类型的权限控制。
 * 登录态经 Sa-Token TokenSession 持久化到 Redis。
 */
object LoginHelper {

    const val LOGIN_USER_KEY = "loginUser"
    const val USER_KEY = "userId"
    const val USER_NAME_KEY = "userName"
    const val DEPT_KEY = "deptId"
    const val DEPT_NAME_KEY = "deptName"
    const val DEPT_CATEGORY_KEY = "deptCategory"
    const val CLIENT_KEY = "clientid"
    const val CLIENT_ACCESS_PATH_KEY = "clientAccessPath"
    const val CLIENT_IP_WHITELIST_KEY = "clientIpWhitelist"

    /**
     * 登录系统，基于设备类型。
     */
    @JvmStatic
    @JvmOverloads
    fun login(loginUser: LoginUser, model: SaLoginParameter? = null) {
        val parameter = model ?: SaLoginParameter()
        fillRequestContext(loginUser, parameter)
        StpUtil.login(
            loginUser.getLoginId(),
            parameter.setExtra(USER_KEY, loginUser.userId)
                .setExtra(USER_NAME_KEY, loginUser.username)
                .setExtra(DEPT_KEY, loginUser.deptId)
                .setExtra(DEPT_NAME_KEY, loginUser.deptName)
                .setExtra(DEPT_CATEGORY_KEY, loginUser.deptCategory)
        )
        StpUtil.getTokenSession().set(LOGIN_USER_KEY, loginUser)
    }

    /**
     * 登录时补充请求上下文（IP、设备类型）。
     * 浏览器/OS 解析与 IP 归属地在监控模块实现时补充。
     */
    private fun fillRequestContext(loginUser: LoginUser, model: SaLoginParameter) {
        val request = try {
            SaHolder.getRequest()
        } catch (e: Exception) {
            return
        } ?: return
        if (StringUtils.isBlank(loginUser.ipaddr)) {
            loginUser.ipaddr = getClientIP(request)
        }
        if (StringUtils.isBlank(loginUser.deviceType) && StringUtils.isNotBlank(model.deviceType)) {
            loginUser.deviceType = model.deviceType
        }
    }

    /**
     * 获取当前请求的客户端 IP，非请求上下文返回 null。
     */
    @JvmStatic
    fun getClientIP(): String? {
        val request = try {
            SaHolder.getRequest()
        } catch (e: Exception) {
            null
        } ?: return null
        return getClientIP(request)
    }

    /**
     * 获取客户端 IP（对齐 RuoYi ServletUtils.getClientIP 的代理头探测顺序）。
     */
    private fun getClientIP(request: SaRequest): String? {
        val headers = arrayOf("X-Forwarded-For", "X-Real-IP", "Proxy-Client-IP", "WL-Proxy-Client-IP", "HTTP_CLIENT_IP", "HTTP_X_FORWARDED_FOR")
        for (header in headers) {
            val ip = request.getHeader(header)
            if (StringUtils.isNotBlank(ip) && !"unknown".equals(ip, ignoreCase = true)) {
                val comma = ip!!.indexOf(',')
                return if (comma > 0) ip.substring(0, comma).trim() else ip.trim()
            }
        }
        return null
    }

    /**
     * 获取当前 Token 对应的登录用户信息，未登录返回 null。
     * 匿名请求无 token，直接走 token 重载的空值分支，避免 getTokenSession 抛 SaTokenException。
     */
    @JvmStatic
    fun <T : LoginUser> getLoginUser(): T? = getLoginUser(currentToken())

    private fun currentToken(): String? = try {
        StpUtil.getTokenValue()
    } catch (e: Exception) {
        null
    }

    /**
     * 根据指定 Token 获取登录用户信息。
     */
    @JvmStatic
    fun <T : LoginUser> getLoginUser(token: String?): T? {
        if (StringUtils.isBlank(token)) {
            return null
        }
        val session = try {
            StpUtil.getTokenSessionByToken(token)
        } catch (e: SaTokenException) {
            return null
        }
        return getLoginUser(session)
    }

    @Suppress("UNCHECKED_CAST")
    private fun <T : LoginUser> getLoginUser(session: SaSession?): T? =
        session?.get(LOGIN_USER_KEY) as T?

    /** 获取当前登录用户 ID。 */
    @JvmStatic
    fun getUserId(): Long? = toLong(getExtra(USER_KEY))

    /** 获取当前登录用户 ID 字符串。 */
    @JvmStatic
    fun getUserIdStr(): String? = getExtra(USER_KEY)?.toString()

    /** 获取当前登录用户名。 */
    @JvmStatic
    fun getUsername(): String? = getExtra(USER_NAME_KEY)?.toString()

    /** 获取当前登录用户部门 ID。 */
    @JvmStatic
    fun getDeptId(): Long? = toLong(getExtra(DEPT_KEY))

    /** 获取当前登录用户部门名称。 */
    @JvmStatic
    fun getDeptName(): String? = getExtra(DEPT_NAME_KEY)?.toString()

    /** 获取当前登录用户部门类别编码。 */
    @JvmStatic
    fun getDeptCategory(): String? = getExtra(DEPT_CATEGORY_KEY)?.toString()

    private fun getExtra(key: String): Any? = try {
        StpUtil.getExtra(key)
    } catch (e: Exception) {
        null
    }

    /** 获取当前登录用户类型。 */
    @JvmStatic
    fun getUserType(): UserType = UserType.getUserType(StpUtil.getLoginIdAsString())

    /** 是否为超级管理员。 */
    @JvmStatic
    fun isSuperAdmin(userId: Long?): Boolean = SystemConstants.SUPER_ADMIN_USER_ID == userId

    /** 是否为超级管理员。 */
    @JvmStatic
    fun isSuperAdmin(): Boolean = isSuperAdmin(getUserId())

    /** 检查当前用户是否已登录。 */
    @JvmStatic
    fun isLogin(): Boolean = StpUtil.isLogin()

    private fun toLong(value: Any?): Long? = when (value) {
        null -> null
        is Number -> value.toLong()
        else -> value.toString().takeIf { StringUtils.isNotBlank(it) }?.toLong()
    }
}