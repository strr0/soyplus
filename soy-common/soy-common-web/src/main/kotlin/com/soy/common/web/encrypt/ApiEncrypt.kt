package com.soy.common.web.encrypt

/**
 * 强制加密注解（对齐 RuoYi ApiEncrypt）：标注的接口必须携带 encrypt-key 请求头，否则拒绝访问。
 * response 为 true 时加密响应（随需要再补齐响应加密链路）。
 */
@Target(AnnotationTarget.FUNCTION)
@Retention(AnnotationRetention.RUNTIME)
annotation class ApiEncrypt(
    val response: Boolean = false,
)