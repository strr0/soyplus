package com.soy.common.satoken.dao

import cn.dev33.satoken.dao.SaTokenDao
import cn.dev33.satoken.dao.auto.SaTokenDaoBySessionFollowObject
import cn.dev33.satoken.session.SaSession
import cn.dev33.satoken.session.SaTerminalInfo
import cn.dev33.satoken.util.SaFoxUtil
import com.fasterxml.jackson.databind.ObjectMapper
import com.fasterxml.jackson.databind.jsontype.BasicPolymorphicTypeValidator
import io.quarkus.runtime.annotations.RegisterForReflection
import jakarta.enterprise.context.ApplicationScoped
import org.redisson.api.RBucket
import org.redisson.api.RedissonClient
import org.redisson.client.codec.Codec
import org.redisson.codec.JsonJacksonCodec
import java.util.concurrent.TimeUnit

/**
 * Sa-Token Redis 持久层（Redisson + Jackson 序列化）。
 * 语义对齐 RuoYi-Vue-Plus PlusSaTokenDao；session 方法沿用 object 存储（SaTokenDaoBySessionFollowObject）。
 */
@ApplicationScoped
@RegisterForReflection(targets = [SaSession::class, SaTerminalInfo::class])
open class SaTokenDaoRedisJackson(
    private val redisson: RedissonClient,
    objectMapper: ObjectMapper,
) : SaTokenDaoBySessionFollowObject {

    private val codec: Codec

    init {
        val copy = objectMapper.copy()
        // SaSession 以 Object 存储 LoginUser 等任意类型，须携带类型信息才能还原（同 RuoYi RedisConfig）。
        // Redis 为内部可信存储，与 RuoYi 一致采用 allow-all 校验器。
        copy.activateDefaultTyping(
            BasicPolymorphicTypeValidator.builder().allowIfSubType(Object::class.java).build(),
            ObjectMapper.DefaultTyping.NON_FINAL,
        )
        codec = JsonJacksonCodec(copy)
    }

    private fun bucket(key: String): RBucket<Any> = redisson.getBucket(key, codec)

    override fun get(key: String): String? = bucket(key).get()?.toString()

    override fun set(key: String, value: String, timeout: Long) {
        writeValue(key, value, timeout)
    }

    override fun update(key: String, value: String) {
        if (bucket(key).isExists) {
            writeValue(key, value, getTimeout(key))
        }
    }

    override fun delete(key: String) {
        bucket(key).delete()
    }

    override fun getTimeout(key: String): Long = toTimeoutSeconds(bucket(key).remainTimeToLive())

    override fun updateTimeout(key: String, timeout: Long) {
        if (timeout == SaTokenDao.NEVER_EXPIRE) {
            bucket(key).clearExpire()
        } else {
            bucket(key).expire(timeout, TimeUnit.SECONDS)
        }
    }

    override fun getObject(key: String): Any? = bucket(key).get()

    override fun <T> getObject(key: String, classType: Class<T>): T? = classType.cast(bucket(key).get())

    override fun setObject(key: String, obj: Any?, timeout: Long) {
        writeValue(key, obj, timeout)
    }

    override fun updateObject(key: String, obj: Any?) {
        if (bucket(key).isExists) {
            writeValue(key, obj, getObjectTimeout(key))
        }
    }

    override fun deleteObject(key: String) {
        bucket(key).delete()
    }

    override fun getObjectTimeout(key: String): Long = toTimeoutSeconds(bucket(key).remainTimeToLive())

    override fun updateObjectTimeout(key: String, timeout: Long) {
        updateTimeout(key, timeout)
    }

    override fun searchData(prefix: String, keyword: String, start: Int, size: Int, sortType: Boolean): List<String> {
        val keys = ArrayList<String>()
        redisson.keys.getKeysByPattern("$prefix*$keyword*").forEach { keys.add(it) }
        return SaFoxUtil.searchList(keys, start, size, sortType)
    }

    private fun writeValue(key: String, value: Any?, timeout: Long) {
        if (timeout == 0L || timeout <= SaTokenDao.NOT_VALUE_EXPIRE) {
            return
        }
        if (timeout == SaTokenDao.NEVER_EXPIRE) {
            bucket(key).set(value)
        } else {
            bucket(key).set(value, timeout, TimeUnit.SECONDS)
        }
    }

    private fun toTimeoutSeconds(millis: Long): Long =
        // 补偿 sa-token 秒级精度与 redis 毫秒之间的舍入误差（同 PlusSaTokenDao）
        if (millis < 0) millis else millis / 1000 + 1
}