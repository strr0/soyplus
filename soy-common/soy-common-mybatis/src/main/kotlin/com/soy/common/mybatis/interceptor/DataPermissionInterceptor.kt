package com.soy.common.mybatis.interceptor

import com.soy.common.mybatis.annotation.DataPermission
import com.soy.common.mybatis.helper.DataPermissionHelper
import jakarta.annotation.Priority
import jakarta.interceptor.AroundInvoke
import jakarta.interceptor.Interceptor
import jakarta.interceptor.InvocationContext
import java.lang.reflect.Proxy

@Interceptor
@DataPermission
@Priority(Interceptor.Priority.APPLICATION + 10)
open class DataPermissionInterceptor {

    @AroundInvoke
    fun aroundInvoke(ctx: InvocationContext): Any? {
        val previous = DataPermissionHelper.getPermission()
        resolvePermission(ctx)?.let(DataPermissionHelper::setPermission)
        return try {
            ctx.proceed()
        } finally {
            DataPermissionHelper.setPermission(previous)
        }
    }

    private fun resolvePermission(ctx: InvocationContext): DataPermission? {
        ctx.method.getAnnotation(DataPermission::class.java)?.let { return it }
        ctx.method.declaringClass.getAnnotation(DataPermission::class.java)?.let { return it }
        val targetClass = ctx.target?.javaClass ?: return null
        if (!Proxy.isProxyClass(targetClass)) {
            methodAnnotation(targetClass, ctx.method)?.let { return it }
        }
        targetClass.interfaces.firstNotNullOfOrNull { methodAnnotation(it, ctx.method) }?.let { return it }
        targetClass.interfaces.firstNotNullOfOrNull { it.getAnnotation(DataPermission::class.java) }?.let { return it }
        return targetClass.getAnnotation(DataPermission::class.java)
    }

    private fun methodAnnotation(targetClass: Class<*>, method: java.lang.reflect.Method): DataPermission? =
        runCatching {
            targetClass.getMethod(method.name, *method.parameterTypes)
                .getAnnotation(DataPermission::class.java)
        }.getOrNull()
}
