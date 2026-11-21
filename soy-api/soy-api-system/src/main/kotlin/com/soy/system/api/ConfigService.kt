package com.soy.system.api

import cn.hutool.core.convert.Convert
import cn.hutool.core.lang.Dict
import java.math.BigDecimal

/**
 * 通用 参数配置服务
 */
interface ConfigService {
    /**
     * 根据参数 key 获取参数值
     */
    fun getConfigValue(configKey: String): String

    /**
     * 根据参数 key 获取布尔值
     */
    fun getConfigBool(configKey: String): Boolean {
        return Convert.toBool(getConfigValue(configKey))
    }

    /**
     * 根据参数 key 获取整数值
     */
    fun getConfigInt(configKey: String): Int {
        return Convert.toInt(getConfigValue(configKey))
    }

    /**
     * 根据参数 key 获取长整型值
     */
    fun getConfigLong(configKey: String): Long {
        return Convert.toLong(getConfigValue(configKey))
    }

    /**
     * 根据参数 key 获取 BigDecimal 值
     */
    fun getConfigDecimal(configKey: String): BigDecimal {
        return Convert.toBigDecimal(getConfigValue(configKey))
    }

    /**
     * 根据参数 key 获取 Map 类型的配置
     */
    fun getConfigMap(configKey: String): Dict?

    /**
     * 根据参数 key 获取 Map 类型的配置列表
     */
    fun getConfigArrayMap(configKey: String): List<Dict>?

    /**
     * 根据参数 key 获取指定类型的配置对象
     */
    fun <T> getConfigObject(configKey: String, clazz: Class<T>): T?

    /**
     * 根据参数 key 获取指定类型的配置列表
     */
    fun <T> getConfigArray(configKey: String, clazz: Class<T>): List<T>
}
