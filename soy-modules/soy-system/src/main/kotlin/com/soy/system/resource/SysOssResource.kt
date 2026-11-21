package com.soy.system.resource


import cn.dev33.satoken.annotation.SaCheckPermission
import com.soy.common.core.domain.PageResult
import com.soy.common.core.domain.R
import com.soy.common.core.validate.QueryGroup
import com.soy.common.log.annotation.Log
import com.soy.common.log.enums.BusinessType
import com.soy.common.mybatis.core.page.PageQuery
import com.soy.system.domain.bo.SysOssBo
import com.soy.system.domain.vo.SysOssVo
import com.soy.system.service.ISysOssService
import jakarta.validation.Valid
import jakarta.validation.constraints.NotEmpty
import jakarta.validation.groups.ConvertGroup
import jakarta.ws.rs.DELETE
import jakarta.ws.rs.GET
import jakarta.ws.rs.Path
import jakarta.ws.rs.PathParam
import jakarta.ws.rs.Produces
import jakarta.ws.rs.core.MediaType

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
    fun list(@Valid @ConvertGroup(to = QueryGroup::class) bo: SysOssBo, pageQuery: PageQuery): R<PageResult<SysOssVo>> {
        return R.ok(ossService.queryPageList(bo, pageQuery))
    }

    /**
     * 查询OSS对象基于id串
     */
    @SaCheckPermission("system:oss:query")
    @GET
    @Path("/listByIds/{ossIds}")
    fun listByIds(@NotEmpty(message = "主键不能为空") @PathParam("ossIds") ossIds: Array<Long>): R<List<SysOssVo>> {
        val list: List<SysOssVo> = ossService.listByIds(ossIds.toList())
        return R.ok(list)
    }

    /**
     * 上传OSS对象存储
     */
//    @SaCheckPermission("system:oss:upload")
//    @Log(title = "OSS对象存储", businessType = BusinessType.INSERT)
//    @POST
//    @Path("/upload")
//    fun upload(
//        @RequestPart("file") file: MultipartFile,
//        @RequestParam(value = "ossExt", required = false) ossExtJson: String
//    ): R<SysOssUploadVo> {
//        val oss: SysOssVo = ossService.upload(file, JsonUtils.parseObject(ossExtJson, SysOssExt::class.java))
//        val uploadVo = SysOssUploadVo(oss.getUrl(), oss.getOriginalName(), oss.getOssId().toString())
//        return R.ok(uploadVo)
//    }

    /**
     * 下载OSS对象
     */
//    @SaCheckPermission("system:oss:download")
//    @GET
//    @Path("/download/{ossId}")
//    @Throws(IOException::class)
//    fun download(@PathParam("ossId") ossId: Long): ResponseEntity<ByteArray> {
//        return ossService.download(ossId)
//    }

    /**
     * 删除OSS对象存储
     */
    @SaCheckPermission("system:oss:remove")
    @Log(title = "OSS对象存储", businessType = BusinessType.DELETE)
    @DELETE
    @Path("/{ossIds}")
    fun remove(@NotEmpty(message = "主键不能为空") @PathParam("ossIds") ossIds: Array<Long>): R<Void> {
        return toAjax(ossService.deleteWithValidByIds(ossIds.toList(), true))
    }

    private fun toAjax(result: Boolean): R<Void> = if (result) R.ok<Void>() else R.fail<Void>("操作失败")

    /**
     * OSS 上传响应对象。
     */
    @JvmRecord
    data class SysOssUploadVo(val url: String, val fileName: String, val ossId: String)
}
