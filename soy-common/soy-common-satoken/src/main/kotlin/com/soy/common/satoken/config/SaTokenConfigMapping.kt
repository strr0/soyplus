package com.soy.common.satoken.config

import io.smallrye.config.ConfigMapping
import io.smallrye.config.WithDefault
import java.util.Optional

/**
 * sa-token 配置映射，属性前缀与 RuoYi 的 sa-token.* 保持一致。
 */
@ConfigMapping(prefix = "sa-token")
interface SaTokenConfigMapping {

    @WithDefault("satoken")
    fun tokenName(): String

    @WithDefault("2592000")
    fun timeout(): Long

    @WithDefault("-1")
    fun activeTimeout(): Long

    @WithDefault("true")
    fun isConcurrent(): Boolean

    @WithDefault("true")
    fun isShare(): Boolean

    @WithDefault("12")
    fun maxLoginCount(): Int

    @WithDefault("true")
    fun isReadBody(): Boolean

    @WithDefault("true")
    fun isReadHeader(): Boolean

    @WithDefault("true")
    fun isReadCookie(): Boolean

    @WithDefault("uuid")
    fun tokenStyle(): String

    fun tokenPrefix(): Optional<String>

    @WithDefault("true")
    fun autoRenew(): Boolean

    @WithDefault("true")
    fun tokenSessionCheckLogin(): Boolean

    fun jwtSecretKey(): Optional<String>

    @WithDefault("false")
    fun isLog(): Boolean

    @WithDefault("false")
    fun isPrint(): Boolean

    fun currDomain(): Optional<String>

    @WithDefault("30")
    fun dataRefreshPeriod(): Int

    fun cookie(): Cookie

    interface Cookie {
        fun domain(): Optional<String>

        fun path(): Optional<String>

        @WithDefault("false")
        fun secure(): Boolean

        @WithDefault("false")
        fun httpOnly(): Boolean

        fun sameSite(): Optional<String>
    }
}