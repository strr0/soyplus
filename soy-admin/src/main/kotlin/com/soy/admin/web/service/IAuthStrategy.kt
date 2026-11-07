package com.soy.admin.web.service

import cn.dev33.satoken.stp.parameter.SaLoginParameter
import com.soy.admin.web.domain.vo.LoginVo
import com.soy.common.core.exception.ServiceException
import com.soy.common.satoken.utils.LoginHelper
import com.soy.system.domain.SysClient
import io.quarkus.arc.Arc

interface IAuthStrategy {

    fun login(body: String, client: SysClient): LoginVo

    companion object {
        const val BASE_NAME: String = "AuthStrategy"

        fun login(body: String, client: SysClient, grantType: String): LoginVo {
            val beanName: String = grantType + BASE_NAME
            val instance = Arc.container().instance<IAuthStrategy>(beanName)
            if (!instance.isAvailable) {
                throw ServiceException("授权类型不正确!")
            }
            return instance.get().login(body, client)
        }

        fun buildLoginParameter(client: SysClient): SaLoginParameter = buildLoginParameter(client, null)

        fun buildLoginParameter(client: SysClient, customizer: ((SaLoginParameter) -> Unit)?): SaLoginParameter {
            var model = SaLoginParameter()
                .setDeviceType(client.deviceType)
                .setTimeout(client.timeout.toLong())
                .setActiveTimeout(client.activeTimeout.toLong())
                .setExtra(LoginHelper.CLIENT_KEY, client.clientId)
                .setExtra(LoginHelper.CLIENT_ACCESS_PATH_KEY, client.accessPath)
                .setExtra(LoginHelper.CLIENT_IP_WHITELIST_KEY, client.ipWhitelist)
            if (customizer != null) {
                customizer(model)
            }
            return model
        }
    }
}