package com.soy.common.mybatis.handler

import com.baomidou.mybatisplus.core.handlers.MetaObjectHandler
import com.soy.common.core.constant.HttpStatus
import com.soy.common.core.exception.ServiceException
import com.soy.common.mybatis.core.domain.BaseEntity
import com.soy.common.satoken.utils.LoginHelper
import com.soy.system.api.model.LoginUser
import org.apache.ibatis.reflection.MetaObject
import java.time.LocalDateTime
import java.util.Date

/**
 * MP 审计字段自动填充（对齐 RuoYi InjectionMetaObjectHandler）。
 * 未登录时以 -1 代表无用户。
 */
class InjectionMetaObjectHandler : MetaObjectHandler {

    override fun insertFill(metaObject: MetaObject) {
        try {
            val original = metaObject.originalObject
            if (original is BaseEntity) {
                val current = original.createTime ?: LocalDateTime.now()
                original.createTime = current
                original.updateTime = current
                if (original.createBy == null) {
                    val loginUser = loginUserOrNull()
                    if (loginUser != null) {
                        original.createBy = loginUser.userId
                        original.updateBy = loginUser.userId
                        original.createDept = original.createDept ?: loginUser.deptId
                    } else {
                        original.createBy = DEFAULT_USER_ID
                        original.updateBy = DEFAULT_USER_ID
                        original.createDept = original.createDept ?: DEFAULT_USER_ID
                    }
                }
            } else {
                val date = LocalDateTime.now()
                strictInsertFill(metaObject, "createTime", LocalDateTime::class.java, date)
                strictInsertFill(metaObject, "updateTime", LocalDateTime::class.java, date)
                val legacyDate = Date()
                strictInsertFill(metaObject, "createTime", Date::class.java, legacyDate)
                strictInsertFill(metaObject, "updateTime", Date::class.java, legacyDate)
            }
        } catch (e: Exception) {
            throw ServiceException("自动注入异常 => ${e.message}", HttpStatus.ERROR)
        }
    }

    override fun updateFill(metaObject: MetaObject) {
        try {
            val original = metaObject.originalObject
            if (original is BaseEntity) {
                original.updateTime = LocalDateTime.now()
                original.updateBy = loginUserOrNull()?.userId ?: DEFAULT_USER_ID
            } else {
                strictUpdateFill(metaObject, "updateTime", LocalDateTime::class.java, LocalDateTime.now())
                strictUpdateFill(metaObject, "updateTime", Date::class.java, Date())
            }
        } catch (e: Exception) {
            throw ServiceException("自动注入异常 => ${e.message}", HttpStatus.ERROR)
        }
    }

    private fun loginUserOrNull(): LoginUser? = try {
        LoginHelper.getLoginUser()
    } catch (e: Exception) {
        null
    }

    companion object {
        private const val DEFAULT_USER_ID = -1L
    }
}