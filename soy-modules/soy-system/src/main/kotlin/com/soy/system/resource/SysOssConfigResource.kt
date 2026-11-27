package com.soy.system.resource

import cn.dev33.satoken.annotation.SaCheckPermission
import com.soy.common.core.domain.PageResult
import com.soy.common.core.domain.R
import com.soy.common.core.utils.StringUtils
import com.soy.common.core.validate.AddGroup
import com.soy.common.core.validate.EditGroup
import com.soy.common.log.annotation.Log
import com.soy.common.log.enums.BusinessType
import com.soy.common.mybatis.core.page.PageQuery
import com.soy.common.redis.annotation.RepeatSubmit
import com.soy.system.domain.bo.SysOssConfigBo
import com.soy.system.domain.vo.SysOssConfigVo
import com.soy.system.service.ISysOssConfigService
import jakarta.validation.Valid
import jakarta.validation.constraints.NotEmpty
import jakarta.validation.constraints.NotNull
import jakarta.validation.groups.ConvertGroup
import jakarta.ws.rs.BeanParam
import jakarta.ws.rs.DELETE
import jakarta.ws.rs.GET
import jakarta.ws.rs.POST
import jakarta.ws.rs.PUT
import jakarta.ws.rs.Path
import jakarta.ws.rs.PathParam
import jakarta.ws.rs.Produces
import jakarta.ws.rs.QueryParam
import jakarta.ws.rs.core.MediaType

/**
 * 对象存储配置
 */
@Path("/resource/oss/config")
@Produces(MediaType.APPLICATION_JSON)
class SysOssConfigResource(
    private val ossConfigService: ISysOssConfigService,
) {

    /**
     * 分页查询对象存储配置列表。
     */
    @SaCheckPermission("system:ossConfig:list")
    @GET
    @Path("/list")
    fun list(
        @QueryParam("configKey") configKey: String?,
        @QueryParam("bucketName") bucketName: String?,
        @QueryParam("status") status: String?,
        @BeanParam pageQuery: PageQuery,
    ): R<PageResult<SysOssConfigVo>> {
        val bo = SysOssConfigBo(configKey = configKey, bucketName = bucketName, status = status)
        return R.ok(ossConfigService.queryPageList(bo, pageQuery))
    }

    /**
     * 获取单个对象存储配置详情。
     */
    @SaCheckPermission("system:ossConfig:list")
    @GET
    @Path("/{ossConfigId}")
    fun getInfo(@NotNull(message = "主键不能为空") @PathParam("ossConfigId") ossConfigId: Long): R<SysOssConfigVo?> {
        return R.ok(ossConfigService.queryById(ossConfigId))
    }

    /**
     * 新增对象存储配置。
     */
    @SaCheckPermission("system:ossConfig:add")
    @Log(title = "对象存储配置", businessType = BusinessType.INSERT)
    @RepeatSubmit
    @POST
    fun add(@Valid @ConvertGroup(to = AddGroup::class) bo: SysOssConfigBo): R<Void> {
        return toAjax(ossConfigService.insertByBo(bo))
    }

    /**
     * 修改对象存储配置。
     */
    @SaCheckPermission("system:ossConfig:edit")
    @Log(title = "对象存储配置", businessType = BusinessType.UPDATE)
    @RepeatSubmit
    @PUT
    fun edit(@Valid @ConvertGroup(to = EditGroup::class) bo: SysOssConfigBo): R<Void> {
        return toAjax(ossConfigService.updateByBo(bo))
    }

    /**
     * 批量删除对象存储配置。
     */
    @SaCheckPermission("system:ossConfig:remove")
    @Log(title = "对象存储配置", businessType = BusinessType.DELETE)
    @DELETE
    @Path("/{ossConfigIds}")
    fun remove(@NotEmpty(message = "主键不能为空") @PathParam("ossConfigIds") ossConfigIds: String): R<Void> =
        toAjax(ossConfigService.deleteWithValidByIds(StringUtils.splitTo(ossConfigIds) { (it as String).toLong() }, true))

    /**
     * 切换对象存储配置启用状态，并同步更新当前生效配置。
     */
    @SaCheckPermission("system:ossConfig:edit")
    @Log(title = "对象存储状态修改", businessType = BusinessType.UPDATE)
    @RepeatSubmit
    @PUT
    @Path("/changeStatus")
    fun changeStatus(bo: SysOssConfigBo): R<Void> {
        return toAjax(ossConfigService.updateOssConfigStatus(bo))
    }

    private fun toAjax(rows: Int): R<Void> = if (rows > 0) R.ok<Void>() else R.fail<Void>("操作失败")

    private fun toAjax(result: Boolean): R<Void> = if (result) R.ok<Void>() else R.fail<Void>("操作失败")
}
