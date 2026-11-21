package com.soy.system.service.impl

import cn.hutool.core.util.ObjectUtil
import com.baomidou.mybatisplus.extension.kotlin.KtQueryWrapper
import com.baomidou.mybatisplus.extension.plugins.pagination.Page
import com.soy.common.core.constant.CacheNames
import com.soy.common.core.domain.PageResult
import com.soy.common.core.utils.StringUtils
import com.soy.common.mybatis.core.page.PageQuery
import com.soy.system.api.OssService
import com.soy.system.api.domain.OssDTO
import com.soy.system.domain.SysOss
import com.soy.system.domain.bo.SysOssBo
import com.soy.system.domain.vo.SysOssVo
import com.soy.system.mapper.SysOssMapper
import com.soy.system.service.ISysOssService
import io.quarkus.cache.CacheResult
import jakarta.enterprise.context.ApplicationScoped
import java.util.function.Supplier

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
        val lqw: KtQueryWrapper<SysOss> = buildQueryWrapper(bo)
        val result: Page<SysOssVo> = ossMapper.selectVoPage(pageQuery.build<SysOss>(), lqw)
        val filterResult: List<SysOssVo> = result.getRecords().map { oss: SysOssVo -> this.matchingUrl(oss) }
        result.setRecords(filterResult)
        return PageResult.build<SysOssVo>(result.getRecords(), result.getTotal())
    }

    /**
     * 根据一组 ossIds 获取对应的 SysOssVo 列表
     */
    override fun listByIds(ossIds: List<Long>): List<SysOssVo> {
        val ossService: SysOssServiceImpl = this
//        val ossService: SysOssServiceImpl = SpringUtils.getAopProxy(this)
        val suppliers: List<Supplier<SysOssVo?>> = ossIds.stream().map<Supplier<SysOssVo?>> { id: Long? ->
            Supplier {
                val vo: SysOssVo? = ossService.getById(id!!)
                if (ObjectUtil.isNotNull(vo)) {
                    try {
                        return@Supplier this.matchingUrl(vo!!)
                    } catch (ignored: Exception) {
                        // 如果oss异常无法连接则将数据直接返回
                        return@Supplier vo
                    }
                }
                null
            } as Supplier<SysOssVo?>
        }.toList()
        val list: MutableList<SysOssVo?> = mutableListOf()
//        val list: MutableList<SysOssVo?> = ThreadUtils.virtualSubmitAll(suppliers)
        list.removeAll(setOf<Any?>(null))
        return list.filterNotNull()
    }

    /**
     * 根据一组 ossIds 获取对应文件的 URL 列表
     */
    override fun selectUrlByIds(ossIds: String): String {
        return ""
//        val ids: List<Long?> = StringUtils.splitTo(ossIds, Convert::toLong)
//        val ossService: SysOssServiceImpl = SpringUtils.getAopProxy(this)
//        val suppliers = ids.stream().map<Supplier<String?>?> { id: Long? ->
//            Supplier {
//                val vo: SysOssVo? = ossService.getById(id!!)
//                if (ObjectUtil.isNotNull(vo)) {
//                    try {
//                        return@Supplier this.matchingUrl(vo).url
//                    } catch (ignored: Exception) {
//                        // 如果oss异常无法连接则将数据直接返回
//                        return@Supplier vo.url
//                    }
//                }
//                null
//            } as Supplier<String?>
//        }.toList()
//        val list: MutableList<String?> = ThreadUtils.virtualSubmitAll(suppliers)
//        list.removeAll(mutableSetOf<Any?>(null))
//        return StringUtils.joinComma(list)
    }

    /**
     * 根据逗号分隔的文件主键列表查询文件传输对象集合。
     */
    override fun selectByIds(ossIds: String): List<OssDTO> {
        return listOf()
//        val ids: MutableList<Long?> = StringUtils.splitTo(ossIds, Convert::toLong)
//        val ossService: Unit /* TODO: class org.jetbrains.kotlin.j2k.types.JKJavaNullPrimitiveType */? =
//            SpringUtils.getAopProxy(this)
//        val suppliers: MutableList<Supplier<OssDTO?>?> = ids.stream().map<Supplier<OssDTO?>?> { id: Long? ->
//            Supplier {
//                val vo: SysOssVo? = ossService.getById(id)
//                if (ObjectUtil.isNotNull(vo)) {
//                    try {
//                        vo.url = this.matchingUrl(vo).url
//                        return@Supplier BeanUtil.toBean<OssDTO?>(vo, OssDTO::class.java)
//                    } catch (ignored: Exception) {
//                        // 如果oss异常无法连接则将数据直接返回
//                        return@Supplier BeanUtil.toBean<OssDTO?>(vo, OssDTO::class.java)
//                    }
//                }
//                null
//            } as Supplier<OssDTO?>
//        }.toList()
//        val list: MutableList<OssDTO?> = ThreadUtils.virtualSubmitAll(suppliers)
//        list.removeAll(mutableSetOf<Any?>(null))
//        return list
    }

    /**
     * 构造 OSS 文件列表查询条件。
     */
    private fun buildQueryWrapper(bo: SysOssBo): KtQueryWrapper<SysOss> {
        val wrapper = KtQueryWrapper(SysOss())
            .like(StringUtils.isNotEmpty(bo.fileName), SysOss::fileName, bo.fileName)
            .like(StringUtils.isNotEmpty(bo.originalName), SysOss::originalName, bo.originalName)
            .eq(StringUtils.isNotEmpty(bo.fileSuffix), SysOss::fileSuffix, bo.fileSuffix)
            .eq(StringUtils.isNotEmpty(bo.url), SysOss::url, bo.url)
            .ge(StringUtils.isNotEmpty(bo.beginTime), SysOss::createTime, bo.beginTime)
            .le(StringUtils.isNotEmpty(bo.endTime), SysOss::createTime, bo.endTime)
            .eq(bo.createBy != null, SysOss::createBy, bo.createBy)
            .eq(StringUtils.isNotEmpty(bo.service), SysOss::service, bo.service)
            .orderByAsc(SysOss::ossId)
        return wrapper
    }

    /**
     * 根据 ossId 从缓存或数据库中获取 SysOssVo 对象
     */
    @CacheResult(cacheName = CacheNames.SYS_OSS)
    override fun getById(ossId: Long): SysOssVo? {
        return ossMapper.selectVoById(ossId)
    }


    /**
     * 文件下载方法，支持一次性下载完整文件
     */
//    override fun download(ossId: Long): ResponseEntity<ByteArray> {
//        val sysOss: SysOssVo? = SpringUtils.getAopProxy(this).getById(ossId)
//        if (ObjectUtil.isNull(sysOss)) {
//            throw ServiceException("文件数据不存在!")
//        }
//        val percentEncodedFileName: String? = FileUtils.percentEncode(sysOss.originalName)
//        return OssFactory.instance(sysOss.service)
//            .download(sysOss.fileName, { result, inputStream ->
//                // 尝试解析媒体类型，如果解析失败，则使用 application/octet-stream
//                var mediaType: MediaType?
//                try {
//                    mediaType = MediaType.parseMediaType(result.contentType())
//                } catch (e: Exception) {
//                    mediaType = MediaType.APPLICATION_OCTET_STREAM
//                }
//                ResponseEntity.ok()
//                    .header(HttpHeaders.ACCESS_CONTROL_EXPOSE_HEADERS, "Content-Disposition,download-filename")
//                    .header(
//                        HttpHeaders.CONTENT_DISPOSITION,
//                        "attachment; filename=%s;filename*=utf-8''%s".formatted(
//                            percentEncodedFileName,
//                            percentEncodedFileName
//                        )
//                    )
//                    .header("download-filename", percentEncodedFileName)
//                    .contentType(mediaType)
//                    .contentLength(result.size())
//                    .body(IoUtil.readBytes(inputStream))
//            })
//    }

    /**
     * 上传 MultipartFile 到对象存储服务，并保存文件信息到数据库
     */
//    override fun upload(file: MultipartFile, ossExt: SysOssExt): SysOssVo {
//        var ossExt: SysOssExt? = ossExt
//        if (ObjectUtil.isNull(file) || file.isEmpty()) {
//            throw ServiceException("上传文件不能为空")
//        }
//        val originalfileName: String = file.getOriginalFilename()
//        val suffix: String? =
//            StringUtils.substring(originalfileName, originalfileName.lastIndexOf("."), originalfileName.length)
//        val instance: OssClient = OssFactory.instance()
//        val pathKey: String? = instance.buildPathKey(originalfileName)
//        try {
//            file.getInputStream().use { inputStream ->
//                val result: PutObjectResult = instance.upload(
//                    pathKey,
//                    inputStream,
//                    file.getSize(),
//                    Options.builder().setContentType(file.getContentType())
//                )
//                ossExt = if (ossExt == null) SysOssExt() else ossExt
//                ossExt.fileSize = file.getSize()
//                ossExt.contentType = file.getContentType()
//                // 保存文件信息
//                return buildResultEntity(originalfileName, suffix, instance.clientId(), result, ossExt)
//            }
//        } catch (e: IOException) {
//            throw ServiceException(e.message)
//        }
//    }

    /**
     * 上传文件到对象存储服务，并保存文件信息到数据库
     */
//    override fun upload(file: File, ossExt: SysOssExt): SysOssVo {
//        if (ObjectUtil.isNull(file) || !file!!.isFile() || file.length() <= 0) {
//            throw ServiceException("上传文件不能为空")
//        }
//        val originalfileName = file.getName()
//        val suffix: String? =
//            StringUtils.substring(originalfileName, originalfileName.lastIndexOf("."), originalfileName.length)
//        val instance: OssClient = OssFactory.instance()
//        val pathKey: String? = instance.buildPathKey(originalfileName)
//        val result: PutObjectResult =
//            instance.upload(pathKey, file, Options.builder().setContentType(FileUtils.getMimeType(file.toPath())))
//        val ext1: SysOssExt = if (ossExt == null) SysOssExt() else ossExt
//        ext1.fileSize = result.size()
//        // 保存文件信息
//        return buildResultEntity(originalfileName, suffix, instance.clientId(), result, ext1)
//    }

    /**
     * 组装上传结果并持久化文件元数据。
     */
//    private fun buildResultEntity(
//        originalfileName: String,
//        suffix: String?,
//        configKey: String?,
//        result: PutObjectResult,
//        ext1: SysOssExt
//    ): SysOssVo {
//        val oss: SysOss = SysOss()
//        oss.url = result.url()
//        oss.fileSuffix = suffix
//        oss.fileName = result.key()
//        oss.originalName = originalfileName
//        oss.service = configKey
//        oss.ext1 = JsonUtils.toJsonString(ext1)
//        ossMapper.insert(oss)
//        val sysOssVo: SysOssVo = MapstructUtils.convert(oss, SysOssVo::class.java)
//        return this.matchingUrl(sysOssVo)
//    }

    /**
     * 删除OSS对象存储
     */
    override fun deleteWithValidByIds(ids: List<Long>, isValid: Boolean): Boolean {
        if (isValid) {
            // 做一些业务上的校验,判断是否需要校验
        }
        val list: MutableList<SysOss> = ossMapper.selectByIds(ids)
        for (sysOss in list) {
//            OssFactory.instance(sysOss.service).delete(sysOss.fileName)
        }
        return ossMapper.deleteByIds(ids) > 0
    }

    /**
     * 桶类型为 private 的URL 修改为临时URL时长为120s
     */
    private fun matchingUrl(oss: SysOssVo): SysOssVo {
        return SysOssVo()
//        val instance: OssClient = OssFactory.instance(oss.service)
//        // 仅修改桶类型为 private 的URL，临时URL时长为120s
//        if (instance.verifyConfig({ config ->
//                AccessPolicy.PRIVATE.equals(
//                    config.accessControlPolicyConfig().accessPolicy()
//                )
//            })) {
//            oss.url = instance.presignGetUrl(oss.fileName, Duration.ofSeconds(120))
//        }
//        return oss
    }
}
