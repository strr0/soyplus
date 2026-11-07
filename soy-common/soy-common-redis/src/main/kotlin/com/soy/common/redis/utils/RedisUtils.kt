package com.soy.common.redis.utils

import io.quarkus.arc.Arc
import org.redisson.api.RAtomicLong
import org.redisson.api.RBatch
import org.redisson.api.RBucket
import org.redisson.api.RKeys
import org.redisson.api.RList
import org.redisson.api.RMap
import org.redisson.api.RMapAsync
import org.redisson.api.RRateLimiter
import org.redisson.api.RSet
import org.redisson.api.RTopic
import org.redisson.api.RateType
import org.redisson.api.RedissonClient
import org.redisson.api.options.KeysScanOptions
import java.time.Duration
import java.util.function.Consumer
import java.util.stream.Collectors

/**
 * redis 工具类（对齐 RuoYi RedisUtils，静态入口经 Arc 容器获取 RedissonClient）。
 */
object RedisUtils {

    private val CLIENT: RedissonClient = Arc.container().instance(RedissonClient::class.java).get()

    /**
     * 限流
     *
     * @param key          限流key
     * @param rateType     限流类型
     * @param rate         速率
     * @param rateInterval 速率间隔
     * @param timeout      超时时间
     * @return -1 表示失败
     */
    @JvmStatic
    @JvmOverloads
    fun rateLimiter(key: String, rateType: RateType, rate: Int, rateInterval: Int, timeout: Int = 0): Long {
        val rateLimiter: RRateLimiter = CLIENT.getRateLimiter(key)
        rateLimiter.trySetRate(rateType, rate.toLong(), Duration.ofSeconds(rateInterval.toLong()), Duration.ofSeconds(timeout.toLong()))
        return if (rateLimiter.tryAcquire()) {
            rateLimiter.availablePermits()
        } else {
            -1L
        }
    }

    /**
     * 获取客户端实例
     */
    @JvmStatic
    fun getClient(): RedissonClient = CLIENT

    /**
     * 发布通道消息
     *
     * @param channelKey 通道key
     * @param msg        发送数据
     * @param consumer   自定义处理
     */
    @JvmStatic
    fun <T> publish(channelKey: String, msg: T, consumer: Consumer<T>?) {
        val topic: RTopic = CLIENT.getTopic(channelKey)
        topic.publish(msg)
        consumer?.accept(msg)
    }

    /**
     * 发布消息到指定的频道
     *
     * @param channelKey 通道key
     * @param msg        发送数据
     */
    @JvmStatic
    fun <T> publish(channelKey: String, msg: T) {
        val topic: RTopic = CLIENT.getTopic(channelKey)
        topic.publish(msg)
    }

    /**
     * 订阅通道接收消息
     *
     * @param channelKey 通道key
     * @param clazz      消息类型
     * @param consumer   自定义处理
     */
    @JvmStatic
    fun <T> subscribe(channelKey: String, clazz: Class<T>, consumer: Consumer<T>) {
        subscribeAndGetListenerId(channelKey, clazz, consumer)
    }

    /**
     * 订阅通道接收消息，并返回监听器 ID。
     *
     * @param channelKey 通道key
     * @param clazz      消息类型
     * @param consumer   自定义处理
     * @return 监听器 ID，可用于取消订阅
     */
    @JvmStatic
    fun <T> subscribeAndGetListenerId(channelKey: String, clazz: Class<T>, consumer: Consumer<T>): Int {
        val topic: RTopic = CLIENT.getTopic(channelKey)
        return topic.addListener(clazz) { _, msg -> consumer.accept(msg) }
    }

    /**
     * 取消通道订阅
     *
     * @param channelKey 通道key
     * @param listenerId 监听器 ID
     */
    @JvmStatic
    fun unsubscribe(channelKey: String, listenerId: Int) {
        val topic: RTopic = CLIENT.getTopic(channelKey)
        topic.removeListener(listenerId)
    }

    /**
     * 缓存基本的对象，Integer、String、实体类等
     *
     * @param key       缓存的键值
     * @param value     缓存的值
     * @param isSaveTtl 是否保留TTL有效期(例如: set之前ttl剩余90 set之后还是为90)
     */
    @JvmStatic
    @JvmOverloads
    fun <T> setCacheObject(key: String, value: T, isSaveTtl: Boolean = false) {
        val bucket: RBucket<T> = CLIENT.getBucket(key)
        if (isSaveTtl) {
            try {
                bucket.setAndKeepTTL(value)
            } catch (e: Exception) {
                val timeToLive = bucket.remainTimeToLive()
                if (timeToLive <= 0) {
                    bucket.set(value)
                } else {
                    bucket.set(value, Duration.ofMillis(timeToLive))
                }
            }
        } else {
            bucket.set(value)
        }
    }

    /**
     * 缓存基本的对象，Integer、String、实体类等
     *
     * @param key      缓存的键值
     * @param value    缓存的值
     * @param duration 时间
     */
    @JvmStatic
    fun <T> setCacheObject(key: String, value: T, duration: Duration) {
        val bucket: RBucket<T> = CLIENT.getBucket(key)
        bucket.set(value, duration)
    }

    /**
     * 如果不存在则设置 并返回 true 如果存在则返回 false
     *
     * @param key   缓存的键值
     * @param value 缓存的值
     * @return set成功或失败
     */
    @JvmStatic
    fun <T> setObjectIfAbsent(key: String, value: T, duration: Duration): Boolean {
        val bucket: RBucket<T> = CLIENT.getBucket(key)
        return bucket.setIfAbsent(value, duration)
    }

    /**
     * 如果存在则设置 并返回 true 如果不存在则返回 false
     *
     * @param key   缓存的键值
     * @param value 缓存的值
     * @return set成功或失败
     */
    @JvmStatic
    fun <T> setObjectIfExists(key: String, value: T, duration: Duration): Boolean {
        val bucket: RBucket<T> = CLIENT.getBucket(key)
        return bucket.setIfExists(value, duration)
    }

    /**
     * 设置有效时间
     *
     * @param key     Redis键
     * @param timeout 超时时间(秒)
     * @return true=设置成功；false=设置失败
     */
    @JvmStatic
    fun expire(key: String, timeout: Long): Boolean = expire(key, Duration.ofSeconds(timeout))

    /**
     * 设置有效时间
     *
     * @param key      Redis键
     * @param duration 超时时间
     * @return true=设置成功；false=设置失败
     */
    @JvmStatic
    fun expire(key: String, duration: Duration): Boolean {
        val rBucket: RBucket<Any> = CLIENT.getBucket(key)
        return rBucket.expire(duration)
    }

    /**
     * 获得缓存的基本对象
     *
     * @param key 缓存键值
     * @return 缓存键值对应的数据
     */
    @JvmStatic
    fun <T> getCacheObject(key: String): T? {
        val rBucket: RBucket<T> = CLIENT.getBucket(key)
        return rBucket.get()
    }

    /**
     * 获得key剩余存活时间
     *
     * @param key 缓存键值
     * @return 剩余存活时间(毫秒)
     */
    @JvmStatic
    fun <T> getTimeToLive(key: String): Long {
        val rBucket: RBucket<T> = CLIENT.getBucket(key)
        return rBucket.remainTimeToLive()
    }

    /**
     * 删除单个对象
     *
     * @param key 缓存的键值
     */
    @JvmStatic
    fun deleteObject(key: String?): Boolean {
        if (key == null) {
            return false
        }
        return CLIENT.getBucket<Any>(key).delete()
    }

    /**
     * 删除集合对象
     *
     * @param collection 多个对象
     */
    @JvmStatic
    fun deleteObject(collection: Collection<*>?) {
        if (collection == null || collection.isEmpty()) {
            return
        }
        val batch: RBatch = CLIENT.createBatch()
        collection.forEach { batch.getBucket<Any>(it.toString()).deleteAsync() }
        batch.execute()
    }

    /**
     * 检查缓存对象是否存在
     *
     * @param key 缓存的键值
     */
    @JvmStatic
    fun isExistsObject(key: String): Boolean = CLIENT.getBucket<Any>(key).isExists

    /**
     * 缓存List数据
     *
     * @param key      缓存的键值
     * @param dataList 待缓存的List数据
     * @return 缓存的对象
     */
    @JvmStatic
    fun <T> setCacheList(key: String, dataList: List<T>): Boolean {
        val rList: RList<T> = CLIENT.getList(key)
        return rList.addAll(dataList)
    }

    /**
     * 追加缓存List数据
     *
     * @param key  缓存的键值
     * @param data 待缓存的数据
     * @return 缓存的对象
     */
    @JvmStatic
    fun <T> addCacheList(key: String, data: T): Boolean {
        val rList: RList<T> = CLIENT.getList(key)
        return rList.add(data)
    }

    /**
     * 获得缓存的list对象
     *
     * @param key 缓存的键值
     * @return 缓存键值对应的数据
     */
    @JvmStatic
    fun <T> getCacheList(key: String): List<T> {
        val rList: RList<T> = CLIENT.getList(key)
        return rList.readAll()
    }

    /**
     * 获得缓存的list对象(范围)
     *
     * @param key  缓存的键值
     * @param form 起始下标
     * @param to   截止下标
     * @return 缓存键值对应的数据
     */
    @JvmStatic
    fun <T> getCacheListRange(key: String, form: Int, to: Int): List<T> {
        val rList: RList<T> = CLIENT.getList(key)
        return rList.range(form, to)
    }

    /**
     * 缓存Set
     *
     * @param key     缓存的键值
     * @param dataSet 缓存的数据
     * @return 缓存数据的对象
     */
    @JvmStatic
    fun <T> setCacheSet(key: String, dataSet: Set<T>): Boolean {
        val rSet: RSet<T> = CLIENT.getSet(key)
        return rSet.addAll(dataSet)
    }

    /**
     * 追加缓存Set数据
     *
     * @param key  缓存的键值
     * @param data 待缓存的数据
     * @return 缓存的对象
     */
    @JvmStatic
    fun <T> addCacheSet(key: String, data: T): Boolean {
        val rSet: RSet<T> = CLIENT.getSet(key)
        return rSet.add(data)
    }

    /**
     * 获得缓存的set
     *
     * @param key 缓存的key
     * @return set对象
     */
    @JvmStatic
    fun <T> getCacheSet(key: String): Set<T> {
        val rSet: RSet<T> = CLIENT.getSet(key)
        return rSet.readAll()
    }

    /**
     * 缓存Map
     *
     * @param key     缓存的键值
     * @param dataMap 缓存的数据
     */
    @JvmStatic
    fun <T> setCacheMap(key: String, dataMap: Map<String, T>?) {
        if (dataMap != null) {
            val rMap: RMap<String, T> = CLIENT.getMap(key)
            rMap.putAll(dataMap)
        }
    }

    /**
     * 获得缓存的Map
     *
     * @param key 缓存的键值
     * @return map对象
     */
    @JvmStatic
    fun <T> getCacheMap(key: String): Map<String, T> {
        val rMap: RMap<String, T> = CLIENT.getMap(key)
        return rMap.readAllMap()
    }

    /**
     * 获得缓存Map的key列表
     *
     * @param key 缓存的键值
     * @return key列表
     */
    @JvmStatic
    fun <T> getCacheMapKeySet(key: String): Set<String> {
        val rMap: RMap<String, T> = CLIENT.getMap(key)
        return rMap.keys
    }

    /**
     * 往Hash中存入数据
     *
     * @param key   Redis键
     * @param hKey  Hash键
     * @param value 值
     */
    @JvmStatic
    fun <T> setCacheMapValue(key: String, hKey: String, value: T) {
        val rMap: RMap<String, T> = CLIENT.getMap(key)
        rMap[hKey] = value
    }

    /**
     * 获取Hash中的数据
     *
     * @param key  Redis键
     * @param hKey Hash键
     * @return Hash中的对象
     */
    @JvmStatic
    fun <T> getCacheMapValue(key: String, hKey: String): T? {
        val rMap: RMap<String, T> = CLIENT.getMap(key)
        return rMap[hKey]
    }

    /**
     * 删除Hash中的数据
     *
     * @param key  Redis键
     * @param hKey Hash键
     * @return Hash中的对象
     */
    @JvmStatic
    fun <T> delCacheMapValue(key: String, hKey: String): T? {
        val rMap: RMap<String, T> = CLIENT.getMap(key)
        return rMap.remove(hKey)
    }

    /**
     * 删除Hash中的数据
     *
     * @param key   Redis键
     * @param hKeys Hash键
     */
    @JvmStatic
    fun <T> delMultiCacheMapValue(key: String, hKeys: Set<String>) {
        val batch: RBatch = CLIENT.createBatch()
        val rMap: RMapAsync<String, T> = batch.getMap(key)
        for (hKey in hKeys) {
            rMap.removeAsync(hKey)
        }
        batch.execute()
    }

    /**
     * 获取多个Hash中的数据
     *
     * @param key   Redis键
     * @param hKeys Hash键集合
     * @return Hash对象集合
     */
    @JvmStatic
    fun <K, V> getMultiCacheMapValue(key: String, hKeys: Set<K>): Map<K, V> {
        val rMap: RMap<K, V> = CLIENT.getMap(key)
        return rMap.getAll(hKeys)
    }

    /**
     * 设置原子值
     *
     * @param key   Redis键
     * @param value 值
     */
    @JvmStatic
    fun setAtomicValue(key: String, value: Long) {
        val atomic: RAtomicLong = CLIENT.getAtomicLong(key)
        atomic.set(value)
    }

    /**
     * 获取原子值
     *
     * @param key Redis键
     * @return 当前值
     */
    @JvmStatic
    fun getAtomicValue(key: String): Long {
        val atomic: RAtomicLong = CLIENT.getAtomicLong(key)
        return atomic.get()
    }

    /**
     * 递增原子值
     *
     * @param key Redis键
     * @return 当前值
     */
    @JvmStatic
    fun incrAtomicValue(key: String): Long {
        val atomic: RAtomicLong = CLIENT.getAtomicLong(key)
        return atomic.incrementAndGet()
    }

    /**
     * 递减原子值
     *
     * @param key Redis键
     * @return 当前值
     */
    @JvmStatic
    fun decrAtomicValue(key: String): Long {
        val atomic: RAtomicLong = CLIENT.getAtomicLong(key)
        return atomic.decrementAndGet()
    }

    /**
     * 获得缓存的基本对象列表(全局匹配忽略租户 自行拼接租户id)
     *
     * @param pattern 字符串前缀
     * @return 对象列表
     */
    @JvmStatic
    fun keys(pattern: String): Collection<String> =
        keys(KeysScanOptions.defaults().pattern(pattern).chunkSize(1000))

    /**
     * 通过扫描参数获取缓存的基本对象列表
     *
     * @param keysScanOptions 扫描参数
     * @return 对象列表
     */
    @JvmStatic
    fun keys(keysScanOptions: KeysScanOptions): Collection<String> =
        CLIENT.keys.getKeysStream(keysScanOptions).collect(Collectors.toList())

    /**
     * 删除缓存的基本对象列表(全局匹配忽略租户 自行拼接租户id)
     *
     * @param pattern 字符串前缀
     */
    @JvmStatic
    fun deleteKeys(pattern: String) {
        CLIENT.keys.deleteByPattern(pattern)
    }

    /**
     * 检查redis中是否存在key
     *
     * @param key 键
     * @return 是否存在
     */
    @JvmStatic
    fun hasKey(key: String): Boolean {
        val rKeys: RKeys = CLIENT.keys
        return rKeys.countExists(key) > 0
    }
}