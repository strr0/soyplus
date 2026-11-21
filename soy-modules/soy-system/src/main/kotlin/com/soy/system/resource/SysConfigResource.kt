package com.soy.system.resource

import cn.dev33.satoken.annotation.SaCheckLogin
import cn.dev33.satoken.annotation.SaCheckPermission
import com.soy.common.core.domain.PageResult
import com.soy.common.core.domain.R
import com.soy.common.excel.utils.ExcelBuilder
import com.soy.common.log.annotation.Log
import com.soy.common.log.enums.BusinessType
import com.soy.common.mybatis.core.page.PageQuery
import com.soy.common.redis.annotation.RepeatSubmit
import com.soy.system.domain.bo.SysConfigBo
import com.soy.system.domain.vo.SysConfigVo
import com.soy.system.service.ISysConfigService
import jakarta.validation.Valid
import jakarta.ws.rs.*
import jakarta.ws.rs.core.MediaType
import jakarta.ws.rs.core.Response

/**
 * 参数配置 信息操作处理
 */
@SaCheckLogin
@Path("/system/config")
@Produces(MediaType.APPLICATION_JSON)
class SysConfigResource(
    private val configService: ISysConfigService,
) {

    /**
     * 分页查询参数配置列表。
     */
    @SaCheckPermission("system:config:list")
    @GET
    @Path("/list")
    fun list(
        @QueryParam("configName") configName: String?,
        @QueryParam("configKey") configKey: String?,
        @QueryParam("configValue") configValue: String?,
        @QueryParam("configType") configType: String?,
        @QueryParam("beginTime") beginTime: String?,
        @QueryParam("endTime") endTime: String?,
        @BeanParam pageQuery: PageQuery,
    ): R<PageResult<SysConfigVo>> {
        val config = SysConfigBo(
            configName = configName,
            configKey = configKey,
            configValue = configValue,
            configType = configType,
            beginTime = beginTime,
            endTime = endTime,
        )
        return R.ok(configService.selectPageConfigList(config, pageQuery))
    }

    /**
     * 导出参数配置列表。
     */
    @Log(title = "参数管理", businessType = BusinessType.EXPORT)
    @SaCheckPermission("system:config:export")
    @POST
    @Path("/export")
    fun export(
        @QueryParam("configName") configName: String?,
        @QueryParam("configKey") configKey: String?,
        @QueryParam("configValue") configValue: String?,
        @QueryParam("configType") configType: String?,
        @QueryParam("beginTime") beginTime: String?,
        @QueryParam("endTime") endTime: String?,
    ): Response {
        val config = SysConfigBo(
            configName = configName,
            configKey = configKey,
            configValue = configValue,
            configType = configType,
            beginTime = beginTime,
            endTime = endTime,
        )
        val list: List<SysConfigVo> = configService.selectConfigList(config)
        return ExcelBuilder.of(list, SysConfigVo::class.java).sheetName("参数数据").toResponse()
    }

    /**
     * 根据参数编号获取详细信息
     */
    @SaCheckPermission("system:config:query")
    @GET
    @Path("/{configId}")
    fun getInfo(@PathParam("configId") configId: Long): R<SysConfigVo> {
        val vo = configService.selectConfigById(configId)
        return R.ok<SysConfigVo>().apply { data = vo }
    }

    /**
     * 根据参数键名查询参数值
     */
    @GET
    @Path("/configKey/{configKey}")
    fun getConfigKey(@PathParam("configKey") configKey: String): R<String> =
        R.data(configService.selectConfigByKey(configKey))

    /**
     * 新增参数配置。
     */
    @SaCheckPermission("system:config:add")
    @Log(title = "参数管理", businessType = BusinessType.INSERT)
    @RepeatSubmit
    @POST
    fun add(@Valid config: SysConfigBo): R<Void> {
        if (!configService.checkConfigKeyUnique(config)) {
            return R.fail<Void>("新增参数'${config.configName}'失败，参数键名已存在")
        }
        configService.insertConfig(config)
        return R.ok<Void>()
    }

    /**
     * 修改参数配置。
     */
    @SaCheckPermission("system:config:edit")
    @Log(title = "参数管理", businessType = BusinessType.UPDATE)
    @RepeatSubmit
    @PUT
    fun edit(@Valid config: SysConfigBo): R<Void> {
        if (!configService.checkConfigKeyUnique(config)) {
            return R.fail<Void>("修改参数'${config.configName}'失败，参数键名已存在")
        }
        configService.updateConfig(config)
        return R.ok<Void>()
    }

    /**
     * 根据参数键名修改参数配置。
     */
    @SaCheckPermission("system:config:edit")
    @Log(title = "参数管理", businessType = BusinessType.UPDATE)
    @RepeatSubmit
    @PUT
    @Path("/updateByKey")
    fun updateByKey(config: SysConfigBo): R<Void> {
        configService.updateConfig(config)
        return R.ok<Void>()
    }

    /**
     * 删除参数配置
     */
    @SaCheckPermission("system:config:remove")
    @Log(title = "参数管理", businessType = BusinessType.DELETE)
    @DELETE
    @Path("/{configIds}")
    fun remove(@PathParam("configIds") configIds: String): R<Void> {
        configService.deleteConfigByIds(configIds.split(",").map { it.trim().toLong() })
        return R.ok<Void>()
    }

    /**
     * 刷新参数缓存。
     */
    @SaCheckPermission("system:config:remove")
    @Log(title = "参数管理", businessType = BusinessType.CLEAN)
    @DELETE
    @Path("/refreshCache")
    fun refreshCache(): R<Void> {
        configService.resetConfigCache()
        return R.ok<Void>()
    }
}