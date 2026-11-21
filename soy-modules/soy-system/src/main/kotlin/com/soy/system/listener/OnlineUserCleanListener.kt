package com.soy.system.listener

import cn.hutool.core.collection.CollUtil
import com.soy.system.event.OnlineUserCleanEvent
import com.soy.system.service.ISysRoleService
import io.quarkus.vertx.ConsumeEvent
import jakarta.enterprise.context.ApplicationScoped

/**
 * 在线用户清理监听器。
 */
@ApplicationScoped
class OnlineUserCleanListener(
    private val roleService: ISysRoleService,
) {

    /**
     * 权限或用户角色关系变化后清理受影响的在线用户。
     */
//    @Async
    @ConsumeEvent("cleanOnlineUser")
    fun cleanOnlineUser(event: OnlineUserCleanEvent) {
        if (event.roleId != null) {
            roleService.cleanOnlineUserByRole(event.roleId)
        }
        if (CollUtil.isNotEmpty(event.userIds)) {
            roleService.cleanOnlineUser(event.userIds!!)
        }
    }
}
