package com.soy.system.service.impl

import cn.hutool.core.convert.Convert
import cn.hutool.core.lang.Dict
import com.baomidou.mybatisplus.extension.kotlin.KtQueryWrapper
import com.baomidou.mybatisplus.extension.kotlin.KtUpdateWrapper
import com.fasterxml.jackson.databind.ObjectMapper
import com.soy.common.core.constant.CacheNames
import com.soy.common.core.constant.SystemConstants
import com.soy.common.core.domain.PageResult
import com.soy.common.core.exception.ServiceException
import com.soy.common.core.utils.StringUtils
import com.soy.common.json.utils.JsonUtils
import com.soy.common.mybatis.core.page.PageQuery
import com.soy.common.redis.utils.RedisUtils
import com.soy.system.api.ConfigService
import com.soy.system.domain.SysConfig
import com.soy.system.domain.bo.SysConfigBo
import com.soy.system.domain.vo.SysConfigVo
import com.soy.system.mapper.SysConfigMapper
import com.soy.system.service.ISysConfigService
import io.quarkus.cache.CacheResult
import jakarta.enterprise.context.ApplicationScoped

/**
 * 参数配置 服务层实现
 */
@ApplicationScoped
class SysConfigServiceImpl(
    private val configMapper: SysConfigMapper,
    private val objectMapper: ObjectMapper,
) : ISysConfigService, ConfigService {

    /**
     * 分页查询参数配置列表
     */
    override fun selectPageConfigList(config: SysConfigBo, pageQuery: PageQuery): PageResult<SysConfigVo> {
        val kqw = buildQueryWrapper(config)
        val page = configMapper.selectVoPage(pageQuery.build<SysConfig>(), kqw)
        return PageResult.build(page.records, page.total)
    }

    /**
     * 查询参数配置信息
     */
    override fun selectConfigById(configId: Long): SysConfigVo? =
        configMapper.selectVoById(configId, SysConfigVo::class.java)

    /**
     * 根据键名查询参数配置信息
     */
    override fun selectConfigByKey(configKey: String): String {
        val cached: String? = RedisUtils.getCacheObject(cacheKey(configKey))
        if (cached != null) {
            return cached
        }
        val config = configMapper.selectOne(KtQueryWrapper(SysConfig::class.java).eq(SysConfig::configKey, configKey))
        val value = config?.configValue ?: ""
        RedisUtils.setCacheObject(cacheKey(configKey), value)
        return value
    }

    /**
     * 获取注册开关
     */
    override fun selectRegisterEnabled(): Boolean {
        return Convert.toBool(this.getConfigValue("sys.account.registerUser"))
    }

    /**
     * 查询参数配置列表
     */
    override fun selectConfigList(config: SysConfigBo): List<SysConfigVo> {
        val kqw: KtQueryWrapper<SysConfig> = buildQueryWrapper(config)
        return configMapper.selectVoList(kqw)
    }

    /**
     * 构造参数配置列表查询条件。
     */
    private fun buildQueryWrapper(bo: SysConfigBo): KtQueryWrapper<SysConfig> {
        val wrapper = KtQueryWrapper(SysConfig())
        wrapper.like(StringUtils.isNotBlank(bo.configName), SysConfig::configName, bo.configName)
        wrapper.eq(StringUtils.isNotBlank(bo.configType), SysConfig::configType, bo.configType)
        wrapper.like(StringUtils.isNotBlank(bo.configKey), SysConfig::configKey, bo.configKey)
        wrapper.ge(StringUtils.isNotBlank(bo.beginTime), SysConfig::createTime, bo.beginTime)
        wrapper.le(StringUtils.isNotBlank(bo.endTime), SysConfig::createTime, bo.endTime)
        wrapper.orderByAsc(SysConfig::configId)
        return wrapper
    }

    /**
     * 新增参数配置
     */
    override fun insertConfig(bo: SysConfigBo): String {
        val config = objectMapper.convertValue(bo, SysConfig::class.java)
        val row = configMapper.insert(config)
        if (row > 0) {
            val value = config.configValue ?: ""
            RedisUtils.setCacheObject(cacheKey(config.configKey!!), value)
            return value
        }
        throw ServiceException("操作失败")
    }

    /**
     * 修改参数配置
     */
    override fun updateConfig(bo: SysConfigBo): String {
        val config = objectMapper.convertValue(bo, SysConfig::class.java)
        val configKey = config.configKey!!
        val row: Int
        if (config.configId != null) {
            val temp = configMapper.selectById(config.configId)
            if (temp != null && temp.configKey != configKey) {
                RedisUtils.deleteObject(cacheKey(temp.configKey!!))
            }
            row = configMapper.updateById(config)
        } else {
            RedisUtils.deleteObject(cacheKey(configKey))
            row = configMapper.update(config, KtUpdateWrapper(SysConfig()).eq(SysConfig::configKey, configKey))
        }
        if (row > 0) {
            val value = config.configValue ?: ""
            RedisUtils.setCacheObject(cacheKey(configKey), value)
            return value
        }
        throw ServiceException("操作失败")
    }

    /**
     * 批量删除参数信息
     */
    override fun deleteConfigByIds(configIds: Collection<Long>) {
        val list = configMapper.selectByIds(configIds)
        list.forEach { config ->
            if (SystemConstants.YES == config.configType) {
                throw ServiceException("内置参数【{}】不能删除", config.configKey)
            }
            RedisUtils.deleteObject(cacheKey(config.configKey!!))
        }
        configMapper.deleteByIds(configIds)
    }

    /**
     * 重置参数缓存数据
     */
    override fun resetConfigCache() {
        RedisUtils.deleteKeys("${CacheNames.SYS_CONFIG}:*")
    }

    /**
     * 校验参数键名是否唯一
     */
    override fun checkConfigKeyUnique(config: SysConfigBo): Boolean {
        val wrapper = KtQueryWrapper(SysConfig()).eq(SysConfig::configKey, config.configKey)
        if (config.configId != null) {
            wrapper.ne(SysConfig::configId, config.configId)
        }
        return configMapper.selectCount(wrapper) == 0L
    }

    private fun cacheKey(configKey: String): String = "${CacheNames.SYS_CONFIG}:$configKey"

    /**
     * 根据参数 key 获取参数值
     */
    override fun getConfigValue(configKey: String): String {
        return this.selectConfigByKey(configKey)
    }

    /**
     * 根据参数 key 获取 Map 类型的配置
     */
    override fun getConfigMap(configKey: String): Dict? {
        val configValue = getConfigValue(configKey)
        return JsonUtils.parseMap(configValue)
    }

    /**
     * 根据参数 key 获取 Map 类型的配置列表
     */
    override fun getConfigArrayMap(configKey: String): List<Dict>? {
        val configValue = getConfigValue(configKey)
        return JsonUtils.parseArrayMap(configValue)
    }

    /**
     * 根据参数 key 获取指定类型的配置对象
     */
    override fun <T> getConfigObject(configKey: String, clazz: Class<T>): T? {
        val configValue = getConfigValue(configKey)
        return JsonUtils.parseObject(configValue, clazz)
    }

    /**
     * 根据参数 key 获取指定类型的配置列表
     */
    override fun <T> getConfigArray(configKey: String, clazz: Class<T>): List<T> {
        val configValue = getConfigValue(configKey)
        return JsonUtils.parseArray(configValue, clazz)
    }
}