package com.soy.system.listener

import com.soy.common.core.constant.CacheNames
import com.soy.common.core.utils.StringUtils
import com.soy.common.redis.utils.CacheUtils
import com.soy.common.oss.constant.OssConstant
import com.soy.common.oss.factory.OssFactory
import com.soy.common.redis.utils.RedisUtils
import com.soy.system.event.OssConfigChangeEvent
import jakarta.enterprise.context.ApplicationScoped

/**
 * OSS 配置变更监听器。
 */
@ApplicationScoped
class OssConfigChangeListener {
    /**
     * 数据提交后同步刷新 OSS 配置缓存与客户端实例。
     */
    fun refreshOssConfig(event: OssConfigChangeEvent) {
        if (event.defaultConfig) {
            RedisUtils.setCacheObject(OssConstant.DEFAULT_CONFIG_KEY, event.configKey)
            return
        }
        if (StringUtils.isNotBlank(event.oldConfigKey) && !event.oldConfigKey.equals(event.configKey)
        ) {
            CacheUtils.evict(CacheNames.SYS_OSS_CONFIG, event.oldConfigKey!!)
            OssFactory.remove(event.oldConfigKey)
        }
        if (StringUtils.isBlank(event.configKey)) {
            return
        }
        if (StringUtils.isBlank(event.configJson)) {
            CacheUtils.evict(CacheNames.SYS_OSS_CONFIG, event.configKey)
        } else {
            CacheUtils.put(CacheNames.SYS_OSS_CONFIG, event.configKey, event.configJson)
        }
        OssFactory.remove(event.configKey)
    }
}
