package com.soy.common.satoken.core.service

import cn.dev33.satoken.stp.StpInterface
import com.soy.common.satoken.utils.LoginHelper
import com.soy.system.api.model.LoginUser
import io.quarkus.arc.DefaultBean
import jakarta.enterprise.context.ApplicationScoped

/**
 * sa-token 权限管理实现（对齐 RuoYi SaPermissionImpl）：
 * 权限/角色集合在登录时写入 TokenSession，此处直接读取。
 * 标注 @DefaultBean，允许业务/测试提供自定义 StpInterface 覆盖。
 */
@DefaultBean
@ApplicationScoped
open class SaPermissionImpl : StpInterface {

    override fun getPermissionList(loginId: Any?, loginType: String?): List<String> =
        resolvePermissionList(loginId) { it.menuPermission }

    override fun getRoleList(loginId: Any?, loginType: String?): List<String> =
        resolvePermissionList(loginId) { it.rolePermission }

    private fun resolvePermissionList(loginId: Any?, extractor: (LoginUser) -> Set<String>?): List<String> {
        val loginUser = LoginHelper.getLoginUser<LoginUser>() ?: return emptyList()
        if (loginUser.getLoginId() != loginId?.toString()) {
            return emptyList()
        }
        return extractor(loginUser)?.toList() ?: emptyList()
    }
}