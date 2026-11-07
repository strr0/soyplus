package com.soy.common.core.exception

import com.soy.common.core.utils.StrFormatter

/**
 * 通用业务异常（对齐 RuoYi-Vue-Plus ServiceException，支持 {} 占位符）。
 */
class ServiceException : RuntimeException {

    private var code: Int? = null
    private var msg: String? = null
    private var detailMessage: String? = null

    constructor()

    constructor(message: String?) {
        this.msg = message
    }

    constructor(message: String?, code: Int?) {
        this.msg = message
        this.code = code
    }

    constructor(message: String?, cause: Throwable?) : super(cause) {
        this.msg = message
    }

    constructor(message: String?, vararg args: Any?) {
        this.msg = StrFormatter.format(message, *args)
    }

    override val message: String?
        get() = msg

    fun setMessage(message: String?): ServiceException {
        this.msg = message
        return this
    }

    fun getCode(): Int? = code

    fun setCode(code: Int?): ServiceException {
        this.code = code
        return this
    }

    fun getDetailMessage(): String? = detailMessage

    fun setDetailMessage(detailMessage: String?): ServiceException {
        this.detailMessage = detailMessage
        return this
    }

    companion object {
        private const val serialVersionUID = 1L
    }
}