package com.soy.system.event

/**
 * 在线用户清理事件。
 */
class OnlineUserCleanEvent(val roleId: Long?, userIds: List<Long>?) {
    val userIds: List<Long>?

    init {
        this.userIds = userIds?.toList()
    }

    companion object {
        /**
         * 创建按角色清理在线用户事件。
         */
        fun byRole(roleId: Long?): OnlineUserCleanEvent {
            return OnlineUserCleanEvent(roleId, null)
        }

        /**
         * 创建按用户清理在线用户事件。
         */
        fun byUsers(userIds: List<Long>?): OnlineUserCleanEvent {
            return OnlineUserCleanEvent(null, userIds)
        }
    }
}
