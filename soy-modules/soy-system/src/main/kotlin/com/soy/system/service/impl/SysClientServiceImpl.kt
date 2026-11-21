package com.soy.system.service.impl

import cn.hutool.core.collection.CollUtil
import cn.hutool.crypto.SecureUtil
import com.baomidou.mybatisplus.extension.kotlin.KtQueryWrapper
import com.baomidou.mybatisplus.extension.kotlin.KtUpdateWrapper
import com.baomidou.mybatisplus.extension.plugins.pagination.Page
import com.fasterxml.jackson.databind.ObjectMapper
import com.soy.common.core.constant.CacheNames
import com.soy.common.core.domain.PageResult
import com.soy.common.core.utils.StringUtils
import com.soy.common.mybatis.core.page.PageQuery
import com.soy.system.domain.SysClient
import com.soy.system.domain.bo.SysClientBo
import com.soy.system.domain.vo.SysClientVo
import com.soy.system.mapper.SysClientMapper
import com.soy.system.service.ISysClientService
import io.quarkus.cache.CacheInvalidate
import io.quarkus.cache.CacheInvalidateAll
import io.quarkus.cache.CacheKey
import io.quarkus.cache.CacheKeyGenerator
import io.quarkus.cache.CacheResult
import jakarta.enterprise.context.ApplicationScoped
import java.lang.reflect.Method

/**
 * 客户端管理Service业务层处理
 */
@ApplicationScoped
class SysClientServiceImpl(
    private val clientMapper: SysClientMapper,
    private val objectMapper: ObjectMapper,
) : ISysClientService {

    /**
     * 查询客户端管理
     */
    override fun queryById(id: Long): SysClientVo? {
        val vo: SysClientVo? = clientMapper.selectVoById(id)
        fillClientRuleFields(vo)
        return vo
    }

    /**
     * 查询客户端管理
     */
    @CacheResult(cacheName = CacheNames.SYS_CLIENT)
    override fun queryByClientId(clientId: String): SysClientVo? {
        val vo: SysClientVo? = clientMapper.selectVoOne(KtQueryWrapper(SysClient()).eq(SysClient::clientId, clientId))
        fillClientRuleFields(vo)
        return vo
    }

    /**
     * 查询客户端管理列表
     */
    override fun queryPageList(bo: SysClientBo, pageQuery: PageQuery): PageResult<SysClientVo> {
        val kqw: KtQueryWrapper<SysClient> = buildQueryWrapper(bo)
        val result: Page<SysClientVo> = clientMapper.selectVoPage(pageQuery.build(), kqw)
        result.getRecords().forEach { vo: SysClientVo? -> this.fillClientRuleFields(vo) }
        return PageResult.build(result.getRecords(), result.getTotal())
    }

    /**
     * 查询客户端管理列表
     */
    override fun queryList(bo: SysClientBo): List<SysClientVo> {
        val kqw: KtQueryWrapper<SysClient> = buildQueryWrapper(bo)
        val list: List<SysClientVo> = clientMapper.selectVoList(kqw)
        list.forEach { vo: SysClientVo? -> this.fillClientRuleFields(vo) }
        return list
    }

    /**
     * 构造客户端列表查询条件。
     */
    private fun buildQueryWrapper(bo: SysClientBo): KtQueryWrapper<SysClient> {
        val wrapper = KtQueryWrapper(SysClient())
        wrapper.eq(StringUtils.isNotBlank(bo.clientId), SysClient::clientId, bo.clientId)
        wrapper.eq(StringUtils.isNotBlank(bo.clientKey), SysClient::clientKey, bo.clientKey)
        wrapper.eq(StringUtils.isNotBlank(bo.clientSecret), SysClient::clientSecret, bo.clientSecret)
        wrapper.eq(StringUtils.isNotBlank(bo.status), SysClient::status, bo.status)
        wrapper.orderByAsc(SysClient::id)
        return wrapper
    }

    /**
     * 新增客户端管理
     */
    override fun insertByBo(bo: SysClientBo): Boolean {
        val add: SysClient = objectMapper.convertValue(bo, SysClient::class.java)
        add.grantType = CollUtil.join(bo.grantTypeList, StringUtils.SEPARATOR)
        add.accessPath = resolveRuleValue(bo.accessPath, bo.accessPathList, { path: String -> this.normalizeAccessPath(path) })
        add.ipWhitelist = resolveRuleValue(bo.ipWhitelist, bo.ipWhitelistList, { path: String -> path })
        // 生成clientid
        val clientKey: String? = bo.clientKey
        val clientSecret: String? = bo.clientSecret
        add.clientId = SecureUtil.md5(clientKey + clientSecret)
        val flag = clientMapper.insert(add) > 0
        if (flag) {
            bo.id = add.id
        }
        return flag
    }

    /**
     * 修改客户端管理
     */
    @CacheInvalidate(cacheName = CacheNames.SYS_CLIENT, keyGenerator = SysClientCacheKeyGenerator::class)
    override fun updateByBo(bo: SysClientBo): Boolean {
        val update: SysClient = objectMapper.convertValue(bo, SysClient::class.java)
        update.grantType = bo.grantTypeList?.joinToString(StringUtils.SEPARATOR)
        update.accessPath = resolveRuleValue(bo.accessPath, bo.accessPathList, { path: String -> this.normalizeAccessPath(path) })
        update.ipWhitelist = resolveRuleValue(bo.ipWhitelist, bo.ipWhitelistList, { path: String -> path })
        return clientMapper.updateById(update) > 0
    }

    /**
     * 修改状态
     */
    @CacheInvalidate(cacheName = CacheNames.SYS_CLIENT)
    override fun updateClientStatus(@CacheKey clientId: String?, status: String?): Int {
        return clientMapper.update(KtUpdateWrapper(SysClient()).set(SysClient::status, status).eq(SysClient::clientId, clientId))
    }

    /**
     * 批量删除客户端管理
     */
    @CacheInvalidateAll(cacheName = CacheNames.SYS_CLIENT)
    override fun deleteWithValidByIds(ids: List<Long>, isValid: Boolean): Int {
        return clientMapper.deleteByIds(ids)
    }

    /**
     * 校验客户端key是否唯一
     */
    override fun checkClickKeyUnique(client: SysClientBo): Boolean {
        val exist: Boolean = clientMapper.exists(KtQueryWrapper(SysClient()).eq(SysClient::clientKey, client.clientKey))
        return !exist
    }

    /**
     * 回填客户端扩展规则字段，便于前端直接展示和编辑。
     */
    private fun fillClientRuleFields(vo: SysClientVo?) {
        if (vo == null) {
            return
        }
        vo.grantTypeList = vo.grantType?.split(StringUtils.SEPARATOR)
        vo.accessPathList = parseRuleList(vo.accessPath, { path: String -> this.normalizeAccessPath(path) })
        vo.ipWhitelistList = parseRuleList(vo.ipWhitelist, { path: String -> path })
    }

    /**
     * 统一处理白名单与路径规则的入库格式。
     */
    private fun resolveRuleValue(
        rawValue: String?,
        listValue: List<String>?,
        normalizer: (String) -> String?
    ): String? {
        val rules = if (rawValue != null)
            StringUtils.str2List(rawValue, CLIENT_RULE_SEPARATOR_REGEX, true, true)
        else
            listValue
        if (CollUtil.isEmpty(rules)) {
            return if (listValue != null || rawValue != null) "" else null
        }
        return CollUtil.join<String>(
            rules!!.stream()
                .map<String>(normalizer)
                .filter(StringUtils::isNotBlank)
                .toList(), StringUtils.SEPARATOR
        )
    }

    /**
     * 将规则串转换为列表。
     */
    private fun parseRuleList(value: String?, normalizer: (String) -> String?): List<String> {
        return StringUtils.str2List(value, CLIENT_RULE_SEPARATOR_REGEX, true, true)
            .map(normalizer)
            .map({ str: String? -> str!! })
    }

    /**
     * 统一补齐路径前导斜杠，避免配置成 app/ ** 时无法命中。
     */
    private fun normalizeAccessPath(path: String): String? {
        if (StringUtils.isBlank(path)) {
            return null
        }
        val accessPath: String? = path?.trim()
        if (StringUtils.isBlank(accessPath)) {
            return null
        }
        if ("*" == accessPath || "/**" == accessPath) {
            return "/**"
        }
        return if (accessPath?.startsWith(StringUtils.SLASH) == true) accessPath else StringUtils.SLASH + accessPath
    }

    companion object {
        private const val CLIENT_RULE_SEPARATOR_REGEX = "[,;\\r\\n]+"
    }
}

@ApplicationScoped
class SysClientCacheKeyGenerator : CacheKeyGenerator {
    override fun generate(method: Method?, vararg methodParams: Any?): Any? {
        val bo = methodParams[0] as SysClientBo
        return bo.clientId
    }
}
