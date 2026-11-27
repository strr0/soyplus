package com.soy.common.mybatis.web

import cn.dev33.satoken.annotation.SaCheckPermission
import cn.dev33.satoken.annotation.SaCheckRole
import com.soy.common.core.utils.StringUtils
import com.soy.common.mybatis.core.domain.DataPermissionAccess
import com.soy.common.mybatis.helper.DataPermissionHelper
import jakarta.annotation.Priority
import jakarta.ws.rs.Priorities
import jakarta.ws.rs.container.ContainerRequestContext
import jakarta.ws.rs.container.ContainerRequestFilter
import jakarta.ws.rs.container.ContainerResponseContext
import jakarta.ws.rs.container.ContainerResponseFilter
import jakarta.ws.rs.container.ResourceInfo
import jakarta.ws.rs.core.Context
import jakarta.ws.rs.ext.Provider
import java.lang.reflect.Method

@Provider
@Priority(Priorities.AUTHENTICATION + 10)
open class DataPermissionAccessFilter : ContainerRequestFilter, ContainerResponseFilter {

    @Context
    lateinit var resourceInfo: ResourceInfo

    override fun filter(requestContext: ContainerRequestContext) {
        val method = resourceInfo.resourceMethod ?: return
        requestContext.setProperty(PREVIOUS_ACCESS_KEY, PreviousAccess(DataPermissionHelper.getAccess()))
        DataPermissionHelper.setAccess(resolveAccess(method, resourceInfo.resourceClass))
    }

    override fun filter(requestContext: ContainerRequestContext, responseContext: ContainerResponseContext) {
        val previous = requestContext.getProperty(PREVIOUS_ACCESS_KEY) as? PreviousAccess
        DataPermissionHelper.setAccess(previous?.value)
        requestContext.removeProperty(PREVIOUS_ACCESS_KEY)
    }

    private fun resolveAccess(method: Method, resourceClass: Class<*>?): DataPermissionAccess {
        val perms = linkedSetOf<String>()
        val roleKeys = linkedSetOf<String>()
        findAnnotation(method, resourceClass, SaCheckPermission::class.java)?.let {
            perms.addAll(it.value.filter(StringUtils::isNotBlank))
            roleKeys.addAll(it.orRole.filter(StringUtils::isNotBlank))
        }
        findAnnotation(method, resourceClass, SaCheckRole::class.java)?.let {
            roleKeys.addAll(it.value.filter(StringUtils::isNotBlank))
        }
        return DataPermissionAccess(perms, roleKeys)
    }

    private fun <A : Annotation> findAnnotation(method: Method, resourceClass: Class<*>?, type: Class<A>): A? =
        method.getAnnotation(type) ?: resourceClass?.getAnnotation(type)

    private data class PreviousAccess(val value: DataPermissionAccess?)

    companion object {
        private const val PREVIOUS_ACCESS_KEY = "soy.dataPermission.previousAccess"
    }
}
