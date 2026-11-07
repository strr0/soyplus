package com.soy.common.web.encrypt

import cn.hutool.core.codec.Base64
import cn.hutool.core.util.ArrayUtil
import cn.hutool.core.util.StrUtil
import cn.hutool.crypto.SecureUtil
import cn.hutool.crypto.asymmetric.KeyType
import java.nio.charset.StandardCharsets
import java.security.GeneralSecurityException
import java.security.KeyFactory
import java.security.KeyPairGenerator
import java.security.interfaces.RSAKey
import java.security.spec.PKCS8EncodedKeySpec
import java.security.spec.X509EncodedKeySpec
import java.util.Base64 as JBase64

/**
 * API 加解密工具（对齐 RuoYi EncryptUtils 的 Base64/AES/RSA 部分，hutool-crypto 同版本保证前端契约一致）。
 */
object EncryptUtils {

    const val MIN_RSA_KEY_SIZE = 1024
    const val PUBLIC_KEY = "publicKey"
    const val PRIVATE_KEY = "privateKey"

    @JvmStatic
    fun encryptByBase64(data: String): String = Base64.encode(data, StandardCharsets.UTF_8)

    @JvmStatic
    fun decryptByBase64(data: String): String = Base64.decodeStr(data, StandardCharsets.UTF_8)

    @JvmStatic
    fun encryptByAes(data: String, password: String): String {
        requireAesPassword(password)
        return SecureUtil.aes(password.toByteArray(StandardCharsets.UTF_8)).encryptBase64(data, StandardCharsets.UTF_8)
    }

    @JvmStatic
    fun decryptByAes(data: String, password: String): String {
        requireAesPassword(password)
        return SecureUtil.aes(password.toByteArray(StandardCharsets.UTF_8)).decryptStr(data, StandardCharsets.UTF_8)
    }

    private fun requireAesPassword(password: String) {
        if (StrUtil.isBlank(password)) {
            throw IllegalArgumentException("AES需要传入秘钥信息")
        }
        if (!ArrayUtil.contains(intArrayOf(16, 24, 32), password.length)) {
            throw IllegalArgumentException("AES秘钥长度要求为16位、24位、32位")
        }
    }

    @JvmStatic
    fun generateRsaKey(): Map<String, String> {
        try {
            val keyPairGenerator = KeyPairGenerator.getInstance("RSA")
            keyPairGenerator.initialize(MIN_RSA_KEY_SIZE)
            val keyPair = keyPairGenerator.generateKeyPair()
            return mapOf(
                PRIVATE_KEY to JBase64.getEncoder().encodeToString(keyPair.private.encoded),
                PUBLIC_KEY to JBase64.getEncoder().encodeToString(keyPair.public.encoded),
            )
        } catch (e: GeneralSecurityException) {
            throw IllegalStateException("生成RSA密钥失败", e)
        }
    }

    @JvmStatic
    fun encryptByRsa(data: String, publicKey: String): String {
        if (StrUtil.isBlank(publicKey)) {
            throw IllegalArgumentException("RSA需要传入公钥进行加密")
        }
        validateRsaPublicKey(publicKey)
        return SecureUtil.rsa(null, publicKey).encryptBase64(data, StandardCharsets.UTF_8, KeyType.PublicKey)
    }

    @JvmStatic
    fun decryptByRsa(data: String, privateKey: String): String {
        if (StrUtil.isBlank(privateKey)) {
            throw IllegalArgumentException("RSA需要传入私钥进行解密")
        }
        validateRsaPrivateKey(privateKey)
        return SecureUtil.rsa(privateKey, null).decryptStr(data, KeyType.PrivateKey, StandardCharsets.UTF_8)
    }

    @JvmStatic
    fun validateRsaPublicKey(publicKey: String) {
        if (StrUtil.isBlank(publicKey)) {
            throw IllegalArgumentException("RSA需要传入公钥")
        }
        try {
            val keyBytes = JBase64.getDecoder().decode(publicKey)
            val rsaKey = KeyFactory.getInstance("RSA").generatePublic(X509EncodedKeySpec(keyBytes)) as RSAKey
            validateRsaKeySize(rsaKey)
        } catch (e: IllegalArgumentException) {
            throw IllegalArgumentException("RSA公钥格式错误或密钥长度低于${MIN_RSA_KEY_SIZE}位", e)
        } catch (e: GeneralSecurityException) {
            throw IllegalArgumentException("RSA公钥格式错误或密钥长度低于${MIN_RSA_KEY_SIZE}位", e)
        }
    }

    @JvmStatic
    fun validateRsaPrivateKey(privateKey: String) {
        if (StrUtil.isBlank(privateKey)) {
            throw IllegalArgumentException("RSA需要传入私钥")
        }
        try {
            val keyBytes = JBase64.getDecoder().decode(privateKey)
            val rsaKey = KeyFactory.getInstance("RSA").generatePrivate(PKCS8EncodedKeySpec(keyBytes)) as RSAKey
            validateRsaKeySize(rsaKey)
        } catch (e: IllegalArgumentException) {
            throw IllegalArgumentException("RSA私钥格式错误或密钥长度低于${MIN_RSA_KEY_SIZE}位", e)
        } catch (e: GeneralSecurityException) {
            throw IllegalArgumentException("RSA私钥格式错误或密钥长度低于${MIN_RSA_KEY_SIZE}位", e)
        }
    }

    private fun validateRsaKeySize(rsaKey: RSAKey) {
        val keySize = rsaKey.modulus.bitLength()
        if (keySize < MIN_RSA_KEY_SIZE) {
            throw IllegalArgumentException("RSA密钥长度不能低于${MIN_RSA_KEY_SIZE}位，当前为${keySize}位")
        }
    }
}