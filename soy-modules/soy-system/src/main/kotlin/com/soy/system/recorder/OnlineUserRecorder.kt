package com.soy.system.recorder

import cn.dev33.satoken.context.SaHolder
import cn.dev33.satoken.listener.SaTokenListener
import cn.dev33.satoken.stp.parameter.SaLoginParameter
import cn.hutool.http.useragent.UserAgentUtil
import com.soy.common.core.constant.CacheNames
import com.soy.common.redis.utils.RedisUtils
import com.soy.common.satoken.utils.LoginHelper
import com.soy.system.domain.vo.SysUserOnlineVo
import jakarta.enterprise.context.ApplicationScoped
import java.time.Duration

/**
 * 在线会话缓存与 Sa-Token 登录、注销事件同步
 */
@ApplicationScoped
open class OnlineUserRecorder : SaTokenListener {

    override fun doLogin(loginType: String, loginId: Any, tokenValue: String, loginParameter: SaLoginParameter) {
        val request = try {
            LoginHelper.getClientIP()
        } catch (e: Exception) {
            null
        }
        val userAgent = try {
            SaHolder.getRequest().getHeader("User-Agent")
        } catch (e: Exception) {
            null
        }
        val agent = UserAgentUtil.parse(userAgent)
        val online = SysUserOnlineVo(
            tokenId = tokenValue,
            deptName = loginParameter.getExtra(LoginHelper.DEPT_NAME_KEY)?.toString(),
            userName = loginParameter.getExtra(LoginHelper.USER_NAME_KEY)?.toString(),
            clientKey = loginParameter.getExtra(LoginHelper.CLIENT_KEY)?.toString(),
            deviceType = loginParameter.deviceType,
            ipaddr = request,
            loginLocation = null,
            browser = agent.browser?.name,
            os = agent.os?.name,
            loginTime = System.currentTimeMillis(),
        )
        val key = CacheNames.ONLINE_TOKEN_KEY + tokenValue
        if (loginParameter.timeout == -1L) {
            RedisUtils.setCacheObject(key, online)
        } else {
            RedisUtils.setCacheObject(key, online, Duration.ofSeconds(loginParameter.timeout))
        }
    }

    override fun doLogout(loginType: String, loginId: Any, tokenValue: String) {
        RedisUtils.deleteObject(CacheNames.ONLINE_TOKEN_KEY + tokenValue)
    }

    override fun doKickout(loginType: String, loginId: Any, tokenValue: String) {
        RedisUtils.deleteObject(CacheNames.ONLINE_TOKEN_KEY + tokenValue)
    }

    override fun doReplaced(loginType: String, loginId: Any, tokenValue: String) {
        RedisUtils.deleteObject(CacheNames.ONLINE_TOKEN_KEY + tokenValue)
    }

    override fun doDisable(loginType: String, loginId: Any, service: String, level: Int, disableTime: Long) {
    }

    override fun doUntieDisable(loginType: String, loginId: Any, service: String) {
    }

    override fun doOpenSafe(loginType: String, tokenValue: String, service: String, safeTime: Long) {
    }

    override fun doCloseSafe(loginType: String, tokenValue: String, service: String) {
    }

    override fun doCreateSession(id: String) {
    }

    override fun doLogoutSession(id: String) {
    }

    override fun doRenewTimeout(loginType: String, loginId: Any, tokenValue: String, timeout: Long) {
    }
}
