package com.soy.system.service.impl

import com.baomidou.mybatisplus.extension.kotlin.KtQueryWrapper
import com.baomidou.mybatisplus.extension.plugins.pagination.Page
import com.soy.common.core.constant.CacheNames
import com.soy.common.core.domain.PageResult
import com.soy.common.core.exception.ServiceException
import com.soy.common.core.utils.StringUtils
import com.soy.common.json.utils.JsonUtils
import com.soy.common.mybatis.core.page.PageQuery
import com.soy.common.oss.enums.AccessPolicy
import com.soy.common.oss.factory.OssFactory
import com.soy.common.oss.model.Options
import com.soy.system.api.OssService
import com.soy.system.api.domain.OssDTO
import com.soy.system.domain.SysOss
import com.soy.system.domain.SysOssExt
import com.soy.system.domain.bo.SysOssBo
import com.soy.system.domain.vo.SysOssVo
import com.soy.system.mapper.SysOssMapper
import com.soy.system.service.ISysOssService
import com.soy.system.service.OssDownload
import io.quarkus.cache.CacheResult
import jakarta.enterprise.context.ApplicationScoped
import java.io.File
import java.io.InputStream
import java.net.URLEncoder
import java.nio.charset.StandardCharsets
import java.time.Duration
import java.util.concurrent.Executors

/**
 * 文件上传 服务层实现
 */
@ApplicationScoped
class SysOssServiceImpl(
    private val ossMapper: SysOssMapper,
) : ISysOssService, OssService {

    /**
     * 查询OSS对象存储列表
     */
    override fun queryPageList(bo: SysOssBo, pageQuery: PageQuery): PageResult<SysOssVo> {
        val result: Page<SysOssVo> = ossMapper.selectVoPage(pageQuery.build<SysOss>(), buildQueryWrapper(bo))
        result.records = result.records.map { matchingUrl(it) }
        return PageResult.build(result.records, result.total)
    }

    /**
     * 根据一组 ossIds 获取对应的 SysOssVo 列表
     */
    override fun listByIds(ossIds: List<Long>): List<SysOssVo> {
        if (ossIds.isEmpty()) return emptyList()
        val executor = Executors.newVirtualThreadPerTaskExecutor()
        return try {
            executor.submit<List<SysOssVo>> {
                ossIds.distinct().mapNotNull { id ->
                    ossMapper.selectVoById(id)?.let { vo ->
                        runCatching { matchingUrl(vo) }.getOrDefault(vo)
                    }
                }
            }.get()
        } finally {
            executor.close()
        }
    }

    /**
     * 根据一组 ossIds 获取对应文件的 URL 列表
     */
    override fun selectUrlByIds(ossIds: String): String {
        val ids = StringUtils.splitTo(ossIds) { (it as String).toLong() }
        return listByIds(ids).mapNotNull { it.url }.joinToString(",")
    }

    /**
     * 根据逗号分隔的文件主键列表查询文件传输对象集合。
     */
    override fun selectByIds(ossIds: String): List<OssDTO> =
        listByIds(StringUtils.splitTo(ossIds) { (it as String).toLong() }).map {
            OssDTO(it.ossId, it.fileName, it.originalName, it.fileSuffix, it.url)
        }

    /**
     * 构造 OSS 文件列表查询条件。
     */
    private fun buildQueryWrapper(bo: SysOssBo): KtQueryWrapper<SysOss> =
        KtQueryWrapper(SysOss())
            .like(StringUtils.isNotEmpty(bo.fileName), SysOss::fileName, bo.fileName)
            .like(StringUtils.isNotEmpty(bo.originalName), SysOss::originalName, bo.originalName)
            .eq(StringUtils.isNotEmpty(bo.fileSuffix), SysOss::fileSuffix, bo.fileSuffix)
            .eq(StringUtils.isNotEmpty(bo.url), SysOss::url, bo.url)
            .ge(StringUtils.isNotEmpty(bo.beginTime), SysOss::createTime, bo.beginTime)
            .le(StringUtils.isNotEmpty(bo.endTime), SysOss::createTime, bo.endTime)
            .eq(bo.createBy != null, SysOss::createBy, bo.createBy)
            .eq(StringUtils.isNotEmpty(bo.service), SysOss::service, bo.service)
            .orderByAsc(SysOss::ossId)

    /**
     * 根据 ossId 从缓存或数据库中获取 SysOssVo 对象
     */
    @CacheResult(cacheName = CacheNames.SYS_OSS)
    override fun getById(ossId: Long): SysOssVo? = ossMapper.selectVoById(ossId)

    /**
     * 上传 InputStream 到对象存储服务，并保存文件信息到数据库
     */
    override fun upload(input: InputStream, fileName: String, contentType: String?, size: Long, ossExt: SysOssExt?): SysOssVo {
        if (size <= 0) throw ServiceException("上传文件不能为空")
        val originalName = fileName.substringAfterLast('/').substringAfterLast('\\')
        require(originalName.isNotBlank()) { "上传文件不能为空" }
        val client = OssFactory.instance()
        return try {
            val result = client.upload(client.buildPathKey(originalName), input, size, Options.builder().apply { this.contentType = contentType })
            val ext = (ossExt ?: SysOssExt()).apply {
                fileSize = result.size
                this.contentType = contentType
            }
            buildResultEntity(originalName, originalName.substringAfterLast('.', "").let { if (it.isEmpty()) "" else ".$it" }, client.clientId(), result, ext)
        } catch (e: Exception) {
            if (e is ServiceException) throw e
            throw ServiceException(e.message ?: "文件上传失败")
        }
    }

    /**
     * 上传文件到对象存储服务，并保存文件信息到数据库
     */
    override fun upload(file: File, ossExt: SysOssExt?): SysOssVo {
        require(file.isFile && file.length() > 0) { "上传文件不能为空" }
        return file.inputStream().use {
            upload(it, file.name, java.nio.file.Files.probeContentType(file.toPath()), file.length(), ossExt)
        }
    }

    /**
     * 组装上传结果并持久化文件元数据。
     */
    private fun buildResultEntity(originalName: String, suffix: String, configKey: String, result: com.soy.common.oss.model.PutObjectResult, ext: SysOssExt): SysOssVo {
        val oss = SysOss(
            fileName = result.key,
            originalName = originalName,
            fileSuffix = suffix,
            url = result.url,
            service = configKey,
            ext1 = JsonUtils.toJsonString(ext),
        )
        ossMapper.insert(oss)
        return matchingUrl(
            SysOssVo(
                ossId = oss.ossId,
                fileName = oss.fileName,
                originalName = oss.originalName,
                fileSuffix = oss.fileSuffix,
                url = oss.url,
                ext1 = oss.ext1,
                service = oss.service,
            )
        )
    }

    /**
     * 文件下载方法，支持一次性下载完整文件
     */
    override fun download(ossId: Long): OssDownload {
        val oss = getById(ossId) ?: throw ServiceException("文件数据不存在!")
        val client = OssFactory.instance(oss.service)
        val contentType = runCatching {
            JsonUtils.parseObject(oss.ext1, SysOssExt::class.java)?.contentType
        }.getOrNull()
        return client.download(oss.fileName!!) { result, input ->
            OssDownload(
                oss.originalName ?: oss.fileName!!,
                contentType ?: result.contentType ?: "application/octet-stream",
                result.size,
                input.readBytes(),
            )
        }
    }

    /**
     * 删除OSS对象存储
     */
    override fun deleteWithValidByIds(ids: List<Long>, isValid: Boolean): Boolean {
        if (ids.isEmpty()) return false
        val list = ossMapper.selectByIds(ids)
        list.forEach { OssFactory.instance(it.service).delete(it.fileName!!) }
        return ossMapper.deleteByIds(ids) > 0
    }

    /**
     * 桶类型为 private 的URL 修改为临时URL时长为120s
     */
    private fun matchingUrl(oss: SysOssVo): SysOssVo {
        val client = OssFactory.instance(oss.service)
        if (client.verifyConfig { it.accessControlPolicyConfig.policy() == AccessPolicy.PRIVATE }) {
            oss.url = client.presignGetUrl(oss.fileName!!, Duration.ofSeconds(120))
        }
        return oss
    }

    companion object {
        fun encodeFileName(fileName: String): String = URLEncoder.encode(fileName, StandardCharsets.UTF_8)
    }
}
