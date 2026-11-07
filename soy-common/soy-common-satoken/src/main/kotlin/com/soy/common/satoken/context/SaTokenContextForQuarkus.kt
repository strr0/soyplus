package com.soy.common.satoken.context

import cn.dev33.satoken.context.SaTokenContextForThreadLocal
import cn.dev33.satoken.context.SaTokenContextForThreadLocalStaff
import cn.dev33.satoken.context.model.SaTokenContextModelBox
import org.jboss.resteasy.reactive.server.core.CurrentRequestManager

/**
 * Web 请求内从 RESTEasy Reactive 当前请求构建上下文；
 * 非 Web 场景沿用 sa-token 的 ThreadLocal 上下文（配合 SaTokenContextMockUtil 使用）。
 */
class SaTokenContextForQuarkus : SaTokenContextForThreadLocal() {

    override fun isValid(): Boolean = super.isValid() || CurrentRequestManager.get() != null

    override fun getModelBox(): SaTokenContextModelBox? {
        // super.getModelBox() 在 ThreadLocal 为空时直接抛异常，必须用 OrNull 变体
        val box = SaTokenContextForThreadLocalStaff.getModelBoxOrNull()
        if (box != null) {
            return box
        }
        if (CurrentRequestManager.get() == null) {
            return null
        }
        return SaTokenContextModelBox(SaRequestForQuarkus(), SaResponseForQuarkus(), SaStorageForQuarkus())
    }
}