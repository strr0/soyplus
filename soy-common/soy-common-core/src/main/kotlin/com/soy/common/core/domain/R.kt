package com.soy.common.core.domain

import com.soy.common.core.constant.HttpStatus
import java.io.Serializable

/**
 * 响应信息主体（对齐 RuoYi-Vue-Plus R）。
 */
class R<T>(
    var code: Int = 0,
    var msg: String? = null,
    var data: T? = null,
) : Serializable {

    companion object {
        private const val serialVersionUID = 1L

        @JvmStatic
        fun <T> ok(): R<T> = restResult(null, HttpStatus.SUCCESS, "操作成功")

        @JvmStatic
        fun <T> ok(data: T): R<T> = restResult(data, HttpStatus.SUCCESS, "操作成功")

        @JvmStatic
        fun <T> data(data: T): R<T> = restResult(data, HttpStatus.SUCCESS, "操作成功")

        @JvmStatic
        fun <T> ok(msg: String?): R<T> = restResult(null, HttpStatus.SUCCESS, msg)

        @JvmStatic
        fun <T> ok(msg: String?, data: T): R<T> = restResult(data, HttpStatus.SUCCESS, msg)

        @JvmStatic
        fun <T> fail(): R<T> = restResult(null, HttpStatus.ERROR, "操作失败")

        @JvmStatic
        fun <T> fail(msg: String?): R<T> = restResult(null, HttpStatus.ERROR, msg)

        @JvmStatic
        fun <T> fail(data: T): R<T> = restResult(data, HttpStatus.ERROR, "操作失败")

        @JvmStatic
        fun <T> fail(msg: String?, data: T): R<T> = restResult(data, HttpStatus.ERROR, msg)

        @JvmStatic
        fun <T> fail(code: Int, msg: String?): R<T> = restResult(null, code, msg)

        @JvmStatic
        fun <T> warn(msg: String?): R<T> = restResult(null, HttpStatus.WARN, msg)

        @JvmStatic
        fun <T> warn(msg: String?, data: T): R<T> = restResult(data, HttpStatus.WARN, msg)

        private fun <T> restResult(data: T?, code: Int, msg: String?): R<T> = R(code, msg, data)

        @JvmStatic
        fun <T> isError(ret: R<T>?): Boolean = !isSuccess(ret)

        @JvmStatic
        fun <T> isSuccess(ret: R<T>?): Boolean = ret != null && HttpStatus.SUCCESS == ret.code
    }
}