package com.soy.system.service.impl

import cn.hutool.core.collection.CollUtil
import cn.hutool.core.util.ObjectUtil
import com.baomidou.mybatisplus.extension.kotlin.KtQueryWrapper
import com.baomidou.mybatisplus.extension.kotlin.KtUpdateWrapper
import com.baomidou.mybatisplus.extension.plugins.pagination.Page
import com.fasterxml.jackson.databind.ObjectMapper
import com.soy.common.core.constant.SystemConstants
import com.soy.common.core.domain.PageResult
import com.soy.common.core.exception.ServiceException
import com.soy.common.core.utils.StringUtils
import com.soy.common.json.utils.JsonUtils
import com.soy.common.mybatis.core.page.PageQuery
import com.soy.common.core.constant.CacheNames
import com.soy.common.oss.constant.OssConstant
import com.soy.common.redis.utils.CacheUtils
import com.soy.common.redis.utils.RedisUtils
import com.soy.system.domain.SysOssConfig
import com.soy.system.domain.bo.SysOssConfigBo
import com.soy.system.domain.vo.SysOssConfigVo
import com.soy.system.event.OssConfigChangeEvent
import com.soy.system.listener.OssConfigChangeListener
import com.soy.system.mapper.SysOssConfigMapper
import com.soy.system.service.ISysOssConfigService
import jakarta.enterprise.context.ApplicationScoped
import jakarta.transaction.Status
import jakarta.transaction.Synchronization
import jakarta.transaction.TransactionSynchronizationRegistry
import jakarta.transaction.Transactional
import org.slf4j.LoggerFactory

/**
 * 对象存储配置Service业务层处理
 */
@ApplicationScoped
class SysOssConfigServiceImpl(
    private val ossConfigMapper: SysOssConfigMapper,
    private val objectMapper: ObjectMapper,
    private val ossConfigChangeListener: OssConfigChangeListener,
    private val transactionSynchronizationRegistry: TransactionSynchronizationRegistry,
) : ISysOssConfigService {

    /**
     * 项目启动时，初始化参数到缓存，加载配置类
     */
    override fun init() {
        try {
            val list: List<SysOssConfig> = ossConfigMapper.selectList()
            if (CollUtil.isEmpty(list)) {
                log.warn("OSS配置初始化未查询到配置数据")
                return
            }

            var hasDefaultConfig = false
            // 加载OSS初始化配置
            for (config in list) {
                val configKey: String? = config.configKey
                if (SystemConstants.YES == config.status) {
                    RedisUtils.setCacheObject(OssConstant.DEFAULT_CONFIG_KEY, configKey)
                    hasDefaultConfig = true
                }
                CacheUtils.put(CacheNames.SYS_OSS_CONFIG, configKey!!, JsonUtils.toJsonString(config))
            }
            if (!hasDefaultConfig) {
                log.warn("OSS配置初始化未找到启用的默认配置")
            } else {
                log.info("初始化OSS配置成功")
            }
        } catch (e: RuntimeException) {
            log.error("OSS配置初始化失败", e)
            throw e
        }
    }

    /**
     * 查询对象存储配置详情。
     */
    override fun queryById(ossConfigId: Long): SysOssConfigVo? {
        return ossConfigMapper.selectVoById(ossConfigId)
    }

    /**
     * 分页查询对象存储配置列表。
     */
    override fun queryPageList(bo: SysOssConfigBo, pageQuery: PageQuery): PageResult<SysOssConfigVo> {
        val kqw: KtQueryWrapper<SysOssConfig> = buildQueryWrapper(bo)
        val result: Page<SysOssConfigVo> = ossConfigMapper.selectVoPage(pageQuery.build<SysOssConfig>(), kqw)
        return PageResult.build<SysOssConfigVo>(result.getRecords(), result.getTotal())
    }


    /**
     * 构造对象存储配置列表查询条件。
     */
    private fun buildQueryWrapper(bo: SysOssConfigBo): KtQueryWrapper<SysOssConfig> {
        val wrapper = KtQueryWrapper(SysOssConfig())
            .eq(StringUtils.isNotEmpty(bo.configKey), SysOssConfig::configKey, bo.configKey)
            .like(StringUtils.isNotEmpty(bo.bucketName), SysOssConfig::bucketName, bo.bucketName)
            .eq(StringUtils.isNotEmpty(bo.status), SysOssConfig::status, bo.status)
            .orderByAsc(SysOssConfig::ossConfigId)
        return wrapper
    }

    /**
     * 新增对象存储配置并刷新缓存。
     */
    override fun insertByBo(bo: SysOssConfigBo): Boolean {
        var config: SysOssConfig = objectMapper.convertValue(bo, SysOssConfig::class.java)
        validEntityBeforeSave(config)
        val flag = ossConfigMapper.insert(config) > 0
        if (flag) {
            // 从数据库查询完整的数据做缓存
            config = ossConfigMapper.selectById(config.ossConfigId)
            refreshOssConfigAfterSave(config, null)
        }
        return flag
    }

    /**
     * 更新对象存储配置并刷新缓存。
     */
    override fun updateByBo(bo: SysOssConfigBo): Boolean {
        var config: SysOssConfig = objectMapper.convertValue(bo, SysOssConfig::class.java)
        validEntityBeforeSave(config)
        val oldConfig: SysOssConfig = ossConfigMapper.selectById(config.ossConfigId)
        val flag = ossConfigMapper.update(
            config,
            KtUpdateWrapper(SysOssConfig())
                .set(SysOssConfig::prefix, config.prefix ?: "")
                .set(SysOssConfig::region, config.region ?: "")
                .set(SysOssConfig::ext1, config.ext1 ?: "")
                .set(SysOssConfig::remark, config.remark ?: "")
                .eq(SysOssConfig::ossConfigId, config.ossConfigId)
        ) > 0
        if (flag) {
            config = ossConfigMapper.selectById(config.ossConfigId)
            refreshOssConfigAfterSave(config, oldConfig.configKey)
        }
        return flag
    }

    /**
     * 保存前的数据校验
     */
    private fun validEntityBeforeSave(entity: SysOssConfig) {
        if (StringUtils.isNotEmpty(entity.configKey)
            && !checkConfigKeyUnique(entity)
        ) {
            throw ServiceException("操作配置'{}'失败, 配置key已存在!", entity.configKey)
        }
    }

    /**
     * 删除对象存储配置并同步清理缓存。
     */
    override fun deleteWithValidByIds(ids: List<Long>, isValid: Boolean): Boolean {
        if (isValid && ids.any { it in OssConstant.SYSTEM_DATA_IDS }) {
            throw ServiceException("系统内置, 不可删除!")
        }
        val list: MutableList<SysOssConfig?> = CollUtil.newArrayList<SysOssConfig?>()
        for (configId in ids) {
            val config: SysOssConfig = ossConfigMapper.selectById(configId)
            if (ObjectUtil.isNotNull(config)) {
                list.add(config)
            }
        }
        val flag = ossConfigMapper.deleteByIds(ids) > 0
        if (flag) {
            list.forEach { sysOssConfig: SysOssConfig? ->
                refreshOssConfigAfterCommit(OssConfigChangeEvent.remove(sysOssConfig?.configKey!!))
            }
        }
        return flag
    }

    /**
     * 判断configKey是否唯一
     */
    private fun checkConfigKeyUnique(sysOssConfig: SysOssConfig): Boolean {
        val ossConfigId: Long = sysOssConfig.ossConfigId ?: -1L
        val info: SysOssConfig? = ossConfigMapper.selectOne(KtQueryWrapper(SysOssConfig())
            .eq(SysOssConfig::configKey, sysOssConfig.configKey))
        return info == null || info.ossConfigId == ossConfigId
    }

    /**
     * 启用禁用状态
     */
    @Transactional(rollbackOn = [Exception::class])
    override fun updateOssConfigStatus(bo: SysOssConfigBo): Int {
        val sysOssConfig: SysOssConfig = objectMapper.convertValue(bo, SysOssConfig::class.java)
        var row = ossConfigMapper.update(KtUpdateWrapper(SysOssConfig()).set(SysOssConfig::status, SystemConstants.NO))
        row += ossConfigMapper.updateById(sysOssConfig)
        if (row > 0) {
            refreshOssConfigAfterCommit(OssConfigChangeEvent.useDefault(sysOssConfig.configKey!!))
        }
        return row
    }

    /**
     * 保存后同步刷新配置。
     */
    private fun refreshOssConfigAfterSave(config: SysOssConfig, oldConfigKey: String?) {
        refreshOssConfigAfterCommit(
            OssConfigChangeEvent.save(
                config.configKey!!,
                oldConfigKey,
                JsonUtils.toJsonString(config)
            )
        )
    }

    /**
     * 事务提交后同步刷新配置，避免回滚后缓存指向未提交数据。
     */
    private fun refreshOssConfigAfterCommit(event: OssConfigChangeEvent) {
        if (transactionSynchronizationRegistry.transactionKey == null) {
            ossConfigChangeListener.refreshOssConfig(event)
            return
        }
        transactionSynchronizationRegistry.registerInterposedSynchronization(object : Synchronization {
            override fun beforeCompletion() = Unit

            override fun afterCompletion(status: Int) {
                if (status == Status.STATUS_COMMITTED) {
                    ossConfigChangeListener.refreshOssConfig(event)
                }
            }
        })
    }

    companion object {
        private val log = LoggerFactory.getLogger(SysOssConfigServiceImpl::class.java)
    }
}
