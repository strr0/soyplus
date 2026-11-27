package com.soy.system.resource

import cn.dev33.satoken.annotation.SaCheckPermission
import com.soy.common.core.domain.PageResult
import com.soy.common.core.domain.R
import com.soy.common.json.utils.JsonUtils
import com.soy.common.log.annotation.Log
import com.soy.common.log.enums.BusinessType
import com.soy.common.mybatis.core.page.PageQuery
import com.soy.system.domain.SysOssExt
import com.soy.system.domain.bo.SysOssBo
import com.soy.system.domain.vo.SysOssVo
import com.soy.system.service.ISysOssService
import com.soy.system.service.impl.SysOssServiceImpl.Companion.encodeFileName
import io.smallrye.common.annotation.Blocking
import jakarta.validation.constraints.NotEmpty
import jakarta.ws.rs.BeanParam
import jakarta.ws.rs.Consumes
import jakarta.ws.rs.DELETE
import jakarta.ws.rs.GET
import jakarta.ws.rs.POST
import jakarta.ws.rs.Path
import jakarta.ws.rs.PathParam
import jakarta.ws.rs.Produces
import jakarta.ws.rs.QueryParam
import jakarta.ws.rs.core.HttpHeaders
import jakarta.ws.rs.core.MediaType
import jakarta.ws.rs.core.Response
import org.jboss.resteasy.reactive.multipart.FileUpload

/**
 * 文件上传 控制层
 */
@Path("/resource/oss")
@Produces(MediaType.APPLICATION_JSON)
class SysOssResource(
    private val ossService: ISysOssService,
) {

    /**
     * 分页查询 OSS 对象存储列表。
     */
    @SaCheckPermission("system:oss:list")
    @GET
    @Path("/list")
    fun list(
        @QueryParam("fileName") fileName: String?,
        @QueryParam("originalName") originalName: String?,
        @QueryParam("fileSuffix") fileSuffix: String?,
        @QueryParam("url") url: String?,
        @QueryParam("service") service: String?,
        @QueryParam("createBy") createBy: Long?,
        @QueryParam("params[beginCreateTime]") beginTime: String?,
        @QueryParam("params[endCreateTime]") endTime: String?,
        @BeanParam pageQuery: PageQuery,
    ): R<PageResult<SysOssVo>> {
        val bo = SysOssBo(
            fileName = fileName,
            originalName = originalName,
            fileSuffix = fileSuffix,
            url = url,
            service = service,
            createBy = createBy,
            beginTime = beginTime,
            endTime = endTime,
        )
        return R.ok(ossService.queryPageList(bo, pageQuery))
    }

    /**
     * 查询OSS对象基于id串
     */
    @SaCheckPermission("system:oss:query")
    @GET
    @Path("/listByIds/{ossIds}")
    fun listByIds(@NotEmpty(message = "主键不能为空") @PathParam("ossIds") ossIds: String): R<List<SysOssVo>> =
        R.ok(ossService.listByIds(parseIds(ossIds)))

    /**
     * 上传OSS对象存储
     */
    @SaCheckPermission("system:oss:upload")
    @Log(title = "OSS对象存储", businessType = BusinessType.INSERT)
    @Blocking
    @POST
    @Path("/upload")
    @Consumes(MediaType.MULTIPART_FORM_DATA)
    fun upload(
        @org.jboss.resteasy.reactive.RestForm("file") file: FileUpload,
        @org.jboss.resteasy.reactive.RestForm("ossExt") ossExtForm: String?,
        @QueryParam("ossExt") ossExtQuery: String?,
    ): R<SysOssUploadVo> {
        val originalName = file.fileName().ifBlank { "upload" }
        val ossExtJson = ossExtForm ?: ossExtQuery
        val ext = ossExtJson?.takeIf { it.isNotBlank() }?.let {
            JsonUtils.parseObject(it, SysOssExt::class.java)
        }
        file.uploadedFile().let { path ->
            java.nio.file.Files.newInputStream(path).use { input ->
                val oss = ossService.upload(input, originalName, file.contentType(), file.size(), ext)
                return R.ok(SysOssUploadVo(oss.url!!, oss.originalName!!, oss.ossId.toString()))
            }
        }
    }

    /**
     * 下载OSS对象
     */
    @SaCheckPermission("system:oss:download")
    @Blocking
    @GET
    @Path("/download/{ossId}")
    @Produces(MediaType.APPLICATION_OCTET_STREAM)
    fun download(@PathParam("ossId") ossId: Long): Response {
        val download = ossService.download(ossId)
        val encoded = encodeFileName(download.fileName)
        return Response.ok(download.content, MediaType.APPLICATION_OCTET_STREAM_TYPE)
            .header("Access-Control-Expose-Headers", "Content-Disposition,download-filename")
            .header(HttpHeaders.CONTENT_DISPOSITION, "attachment; filename=$encoded;filename*=utf-8''$encoded")
            .header("download-filename", encoded)
            .header(HttpHeaders.CONTENT_TYPE, download.contentType)
            .header(HttpHeaders.CONTENT_LENGTH, download.size)
            .build()
    }

    /**
     * 删除OSS对象存储
     */
    @SaCheckPermission("system:oss:remove")
    @Log(title = "OSS对象存储", businessType = BusinessType.DELETE)
    @DELETE
    @Path("/{ossIds}")
    fun remove(@NotEmpty(message = "主键不能为空") @PathParam("ossIds") ossIds: String): R<Void> =
        if (ossService.deleteWithValidByIds(parseIds(ossIds), true)) R.ok() else R.fail("操作失败")

    private fun parseIds(ossIds: String): List<Long> = ossIds.split(',').filter { it.isNotBlank() }.map { it.trim().toLong() }

    /**
     * OSS 上传响应对象。
     */
    @JvmRecord
    data class SysOssUploadVo(val url: String, val fileName: String, val ossId: String)
}
