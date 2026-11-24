package com.soy.common.satoken.runtime

import cn.dev33.satoken.SaManager
import cn.dev33.satoken.config.SaCookieConfig
import cn.dev33.satoken.config.SaTokenConfig
import cn.dev33.satoken.jwt.StpLogicJwtForSimple
import cn.dev33.satoken.listener.SaTokenEventCenter
import cn.dev33.satoken.listener.SaTokenListener
import cn.dev33.satoken.stp.StpInterface
import cn.dev33.satoken.stp.StpUtil
import com.fasterxml.jackson.databind.ObjectMapper
import com.soy.common.satoken.config.SaTokenConfigMapping
import com.soy.common.satoken.context.SaTokenContextForQuarkus
import com.soy.common.satoken.dao.SaTokenDaoRedisJackson
import com.soy.common.satoken.json.SaJsonTemplateForJackson
import io.quarkus.runtime.StartupEvent
import jakarta.enterprise.context.ApplicationScoped
import jakarta.enterprise.event.Observes
import jakarta.enterprise.inject.Instance
import jakarta.inject.Inject

/**
 * 启动时将 CDI Bean 装配进 SaManager（替代上游扩展的部署期注册）。
 */
@ApplicationScoped
open class SaTokenSetup {

    @Inject
    lateinit var mapping: SaTokenConfigMapping

    @Inject
    lateinit var dao: SaTokenDaoRedisJackson

    @Inject
    lateinit var objectMapper: ObjectMapper

    @Inject
    lateinit var stpInterface: Instance<StpInterface>

    @Inject
    lateinit var tokenListeners: Instance<SaTokenListener>

    open fun onStart(@Observes event: StartupEvent) {
        val config = SaTokenConfig()
        config.tokenName = mapping.tokenName()
        config.timeout = mapping.timeout()
        config.activeTimeout = mapping.activeTimeout()
        config.setIsConcurrent(mapping.isConcurrent())
        config.setIsShare(mapping.isShare())
        config.maxLoginCount = mapping.maxLoginCount()
        config.setIsReadBody(mapping.isReadBody())
        config.setIsReadHeader(mapping.isReadHeader())
        config.setIsReadCookie(mapping.isReadCookie())
        config.tokenStyle = mapping.tokenStyle()
        mapping.tokenPrefix().ifPresent { config.tokenPrefix = it }
        config.autoRenew = mapping.autoRenew()
        config.tokenSessionCheckLogin = mapping.tokenSessionCheckLogin()
        mapping.jwtSecretKey().ifPresent { config.jwtSecretKey = it }
        config.setIsLog(mapping.isLog())
        config.setIsPrint(mapping.isPrint())
        mapping.currDomain().ifPresent { config.currDomain = it }
        config.dataRefreshPeriod = mapping.dataRefreshPeriod()

        val cookie = SaCookieConfig()
        mapping.cookie().domain().ifPresent { cookie.domain = it }
        mapping.cookie().path().ifPresent { cookie.path = it }
        cookie.secure = mapping.cookie().secure()
        cookie.httpOnly = mapping.cookie().httpOnly()
        mapping.cookie().sameSite().ifPresent { cookie.sameSite = it }
        config.cookie = cookie

        SaManager.setConfig(config)
        // 与 RuoYi 一致采用 JWT 简单模式：token 为 JWT（携带 extra），会话仍存 Redis。
        StpUtil.setStpLogic(StpLogicJwtForSimple())
        SaManager.setSaTokenContext(SaTokenContextForQuarkus())
        SaManager.setSaTokenDao(dao)
        SaManager.setSaJsonTemplate(SaJsonTemplateForJackson(objectMapper))
        if (stpInterface.isResolvable) {
            SaManager.setStpInterface(stpInterface.get())
        }
        tokenListeners.forEach { listener ->
            if (!SaTokenEventCenter.hasListener(listener.javaClass)) {
                SaTokenEventCenter.registerListener(listener)
            }
        }
    }
}
