package com.soy.system.recorder

import com.baomidou.mybatisplus.extension.kotlin.KtQueryWrapper
import com.soy.common.core.constant.Constants
import com.soy.common.core.utils.StringUtils
import com.soy.common.log.event.LoginInfoEvent
import com.soy.system.domain.SysClient
import com.soy.system.domain.SysLoginInfo
import com.soy.system.mapper.SysClientMapper
import com.soy.system.mapper.SysLoginInfoMapper
import jakarta.enterprise.context.ApplicationScoped
import jakarta.enterprise.event.ObservesAsync
import org.jboss.logging.Logger
import java.time.LocalDateTime

/**
 * 登录日志异步落库（对齐 RuoYi SysLoginInfoServiceImpl.recordLoginInfo）。
 * 登录地点（IP 归属地）与浏览器/OS 解析随监控模块补充。
 */
@ApplicationScoped
open class SysLoginInfoRecorder(
    private val loginInfoMapper: SysLoginInfoMapper,
    private val clientMapper: SysClientMapper,
) {

    fun record(@ObservesAsync event: LoginInfoEvent) {
        try {
            val loginInfo = SysLoginInfo()
            loginInfo.userName = event.username
            val clientId = event.clientId
            if (StringUtils.isNotBlank(clientId)) {
                val client = clientMapper.selectOne(
                    KtQueryWrapper(SysClient::class.java).eq(SysClient::clientId, clientId)
                )
                if (client != null) {
                    loginInfo.clientKey = client.clientKey
                    loginInfo.deviceType = client.deviceType
                }
            }
            loginInfo.ipaddr = event.ip
            loginInfo.msg = event.message
            loginInfo.status = when (event.status) {
                Constants.LOGIN_SUCCESS, Constants.LOGOUT, Constants.REGISTER -> Constants.SUCCESS
                Constants.LOGIN_FAIL -> Constants.FAIL
                else -> null
            }
            loginInfo.loginTime = LocalDateTime.now()
            loginInfoMapper.insert(loginInfo)
        } catch (e: Exception) {
            LOG.error("登录日志落库失败", e)
        }
    }

    companion object {
        private val LOG: Logger = Logger.getLogger(SysLoginInfoRecorder::class.java)
    }
}