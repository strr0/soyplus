package com.soy.common.satoken.web

import cn.dev33.satoken.exception.StopMatchException
import cn.dev33.satoken.strategy.SaAnnotationStrategy
import jakarta.annotation.Priority
import jakarta.ws.rs.Priorities
import jakarta.ws.rs.container.ContainerRequestContext
import jakarta.ws.rs.container.ContainerRequestFilter
import jakarta.ws.rs.container.ResourceInfo
import jakarta.ws.rs.core.Context
import jakarta.ws.rs.ext.Provider

/**
 * 以 JAX-RS 过滤器执行 sa-token 注解鉴权（@SaCheckLogin/@SaCheckPermission/@SaCheckRole/@SaIgnore 等），
 * 替代上游扩展依赖部署期注册的 CDI 拦截器绑定。
 */
@Provider
@Priority(Priorities.AUTHENTICATION)
open class SaAnnotationFilter : ContainerRequestFilter {

    @Context
    lateinit var resourceInfo: ResourceInfo

    override fun filter(requestContext: ContainerRequestContext) {
        val method = resourceInfo.resourceMethod ?: return
        try {
            SaAnnotationStrategy.instance.checkMethodAnnotation.accept(method)
            val resourceClass = resourceInfo.resourceClass
            if (resourceClass != null) {
                SaAnnotationStrategy.instance.checkElementAnnotation.accept(resourceClass)
            }
        } catch (e: StopMatchException) {
            // @SaIgnore / SaRouter.stop()：停止匹配，放行匿名访问（对齐 RuoYi SaInterceptor）
        }
    }
}