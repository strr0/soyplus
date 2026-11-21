package com.soy.common.redis.utils

/**
 * 缓存操作工具类（对齐 RuoYi CacheUtils，基于 RedisUtils 直写 Redis）。
 *
 * 实际 Redis key 为 cacheName + ':' + 业务 key（如 sys_dict:sys_user_gender）。
 * TTL 在写入处按需显式指定，此处默认永久（与 RuoYi 字典/参数缓存一致）。
 */
object CacheUtils {

    /**
     * 获取缓存值
     */
    @JvmStatic
    fun <T> get(cacheName: String, key: Any): T? = RedisUtils.getCacheObject("$cacheName:$key")

    /**
     * 保存缓存值
     */
    @JvmStatic
    fun put(cacheName: String, key: Any, value: Any?) {
        RedisUtils.setCacheObject("$cacheName:$key", value)
    }

    /**
     * 删除缓存值
     */
    @JvmStatic
    fun evict(cacheName: String, key: Any) {
        RedisUtils.deleteObject("$cacheName:$key")
    }

    /**
     * 清空缓存组
     */
    @JvmStatic
    fun clear(cacheName: String) {
        RedisUtils.deleteKeys("$cacheName:*")
    }
}