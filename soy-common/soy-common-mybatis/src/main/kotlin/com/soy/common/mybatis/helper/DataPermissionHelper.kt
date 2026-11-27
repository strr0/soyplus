package com.soy.common.mybatis.helper

import com.soy.common.mybatis.annotation.DataPermission
import com.soy.common.mybatis.core.domain.DataPermissionAccess

object DataPermissionHelper {
    private val permissionCache = ThreadLocal<DataPermission>()
    private val accessCache = ThreadLocal<DataPermissionAccess>()
    private val ignoreDepth = ThreadLocal<Int>()

    fun getPermission(): DataPermission? = permissionCache.get()

    fun setPermission(permission: DataPermission?) {
        if (permission == null) permissionCache.remove() else permissionCache.set(permission)
    }

    fun getAccess(): DataPermissionAccess? = accessCache.get()

    fun setAccess(access: DataPermissionAccess?) {
        if (access == null) accessCache.remove() else accessCache.set(access)
    }

    fun isIgnoring(): Boolean = (ignoreDepth.get() ?: 0) > 0

    fun <T> ignore(handle: () -> T): T {
        ignoreDepth.set((ignoreDepth.get() ?: 0) + 1)
        return try {
            handle()
        } finally {
            val depth = (ignoreDepth.get() ?: 1) - 1
            if (depth == 0) ignoreDepth.remove() else ignoreDepth.set(depth)
        }
    }
}
