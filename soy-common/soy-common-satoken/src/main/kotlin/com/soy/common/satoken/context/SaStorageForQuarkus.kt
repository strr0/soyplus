package com.soy.common.satoken.context

import cn.dev33.satoken.context.model.SaStorage
import org.jboss.resteasy.reactive.server.core.CurrentRequestManager
import org.jboss.resteasy.reactive.server.core.ResteasyReactiveRequestContext

/**
 * SaStorage 适配 quarkus-rest，基于当前请求上下文的属性存储。
 */
class SaStorageForQuarkus : SaStorage {

    private val context: ResteasyReactiveRequestContext = CurrentRequestManager.get()

    override fun getSource(): Any = context

    override fun get(key: String): Any? = context.getProperty(key)

    override fun set(key: String, value: Any?): SaStorage {
        context.setProperty(key, value)
        return this
    }

    override fun delete(key: String): SaStorage {
        context.removeProperty(key)
        return this
    }
}