package com.soy.common.oss.factory

import com.soy.common.core.constant.CacheNames
import com.soy.common.core.utils.StringUtils
import com.soy.common.json.utils.JsonUtils
import com.soy.common.oss.client.DefaultOssClientImpl
import com.soy.common.oss.client.OssClient
import com.soy.common.oss.config.OssClientConfig
import com.soy.common.oss.constant.OssConstant
import com.soy.common.oss.exception.S3StorageException
import com.soy.common.oss.properties.OssProperties
import com.soy.common.redis.utils.CacheUtils
import com.soy.common.redis.utils.RedisUtils
import org.slf4j.LoggerFactory
import java.util.concurrent.ConcurrentHashMap
import java.util.concurrent.locks.ReentrantLock

object OssFactory {
    private val log = LoggerFactory.getLogger(OssFactory::class.java)
    private val clients = ConcurrentHashMap<String, OssClient>()
    private val locks = ConcurrentHashMap<String, ReentrantLock>()

    @JvmStatic
    fun instance(): OssClient = instance(
        RedisUtils.getCacheObject<String>(OssConstant.DEFAULT_CONFIG_KEY)
            ?: throw S3StorageException.form("文件存储服务类型无法找到!")
    )

    @JvmStatic
    fun instance(configKey: String?): OssClient {
        if (configKey.isNullOrBlank()) throw S3StorageException.form("文件存储服务类型无法找到!")
        val json = CacheUtils.get<String>(CacheNames.SYS_OSS_CONFIG, configKey)
            ?: throw S3StorageException.form("系统异常, '$configKey'配置信息不存在!")
        val properties = JsonUtils.parseObject(text = json, clazz = OssProperties::class.java) ?: throw S3StorageException.form("OSS配置解析失败")
        val config = OssClientConfig.formProperties(properties)
        val lock = locks.computeIfAbsent(configKey) { ReentrantLock() }
        lock.lock()
        try {
            clients[configKey]?.let {
                if (it.verifyConfig(config)) return it
                closeClient(configKey, it)
            }
            return DefaultOssClientImpl(configKey, config).also { clients[configKey] = it }
        } finally {
            lock.unlock()
        }
    }

    @JvmStatic
    fun remove(configKey: String?): Boolean {
        if (configKey.isNullOrBlank()) return false
        val lock = locks.computeIfAbsent(configKey) { ReentrantLock() }
        lock.lock()
        return try {
            clients.remove(configKey)?.let { closeClient(configKey, it); true } ?: false
        } finally {
            lock.unlock()
        }
    }

    @JvmStatic
    fun closeAll() {
        clients.keys.toList().forEach { remove(it) }
    }

    private fun closeClient(configKey: String, client: OssClient) {
        try {
            client.close()
        } catch (e: Exception) {
            log.warn("S3存储客户端 [{}] 关闭异常", configKey, e)
        }
    }
}
