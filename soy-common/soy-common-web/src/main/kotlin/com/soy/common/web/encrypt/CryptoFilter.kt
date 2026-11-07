package com.soy.common.web.encrypt

import com.soy.common.core.constant.HttpStatus
import com.soy.common.core.exception.ServiceException
import com.soy.common.core.utils.StringUtils
import jakarta.annotation.Priority
import jakarta.ws.rs.container.ContainerRequestContext
import jakarta.ws.rs.container.ContainerRequestFilter
import jakarta.ws.rs.container.ResourceInfo
import jakarta.ws.rs.core.Context
import jakarta.ws.rs.ext.Provider
import org.eclipse.microprofile.config.inject.ConfigProperty
import java.io.ByteArrayInputStream
import java.nio.charset.StandardCharsets

/**
 * API 请求体解密过滤（对齐 RuoYi CryptoFilter + DecryptRequestBodyWrapper 的请求解密分支）。
 * POST/PUT 携带 encrypt-key 头时：RSA 解密头得到 AES 密钥，再 AES 解密请求体；
 * 标注 @ApiEncrypt 却缺少加密头时拒绝访问。优先级高于 XSS 过滤，先解密再清洗。
 */
@Provider
@Priority(0)
open class CryptoFilter(
    @ConfigProperty(name = "api-decrypt.enabled", defaultValue = "false") private val enabled: Boolean,
    @ConfigProperty(name = "api-decrypt.header-flag", defaultValue = "encrypt-key") private val headerFlag: String,
    @ConfigProperty(name = "api-decrypt.private-key", defaultValue = "") private val privateKey: String,
) : ContainerRequestFilter {

    @Context
    lateinit var resourceInfo: ResourceInfo

    override fun filter(requestContext: ContainerRequestContext) {
        if (!enabled) {
            return
        }
        val method = resourceInfo.resourceMethod ?: return
        val httpMethod = requestContext.method
        if (!httpMethod.equals("POST", ignoreCase = true) && !httpMethod.equals("PUT", ignoreCase = true)) {
            return
        }
        val headerValue = requestContext.getHeaderString(headerFlag)
        if (StringUtils.isNotBlank(headerValue)) {
            val body = requestContext.entityStream.readBytes()
            val aesPassword = EncryptUtils.decryptByBase64(EncryptUtils.decryptByRsa(headerValue!!, privateKey))
            val decrypted = EncryptUtils.decryptByAes(String(body, StandardCharsets.UTF_8), aesPassword)
            requestContext.entityStream = ByteArrayInputStream(decrypted.toByteArray(StandardCharsets.UTF_8))
        } else if (method.getAnnotation(ApiEncrypt::class.java) != null) {
            throw ServiceException("没有访问权限，请联系管理员授权", HttpStatus.FORBIDDEN)
        }
    }
}