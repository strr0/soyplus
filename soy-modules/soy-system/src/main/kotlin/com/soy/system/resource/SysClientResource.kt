package com.soy.system.resource

import cn.dev33.satoken.annotation.SaCheckPermission
import com.soy.common.core.domain.PageResult
import com.soy.common.core.domain.R
import com.soy.common.core.validate.AddGroup
import com.soy.common.core.validate.EditGroup
import com.soy.common.excel.utils.ExcelBuilder
import com.soy.common.log.annotation.Log
import com.soy.common.log.enums.BusinessType
import com.soy.common.mybatis.core.page.PageQuery
import com.soy.common.redis.annotation.RepeatSubmit
import com.soy.system.domain.bo.SysClientBo
import com.soy.system.domain.vo.SysClientVo
import com.soy.system.service.ISysClientService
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
import jakarta.ws.rs.core.Response

/**
 * 客户端管理
 */
@Path("/system/client")
@Produces(MediaType.APPLICATION_JSON)
class SysClientResource(
    private val sysClientService: ISysClientService,
) {

    /**
     * 分页查询客户端管理列表。
     */
    @SaCheckPermission("system:client:list")
    @GET
    @Path("/list")
    fun list(
        @QueryParam("id") id: Long?,
        @QueryParam("clientId") clientId: String?,
        @QueryParam("clientKey") clientKey: String?,
        @QueryParam("clientSecret") clientSecret: String?,
        @QueryParam("grantTypeList") grantTypeList: List<String>?,
        @QueryParam("grantType") grantType: String?,
        @QueryParam("deviceType") deviceType: String?,
        @QueryParam("accessPath") accessPath: String?,
        @QueryParam("accessPathList") accessPathList: List<String>?,
        @QueryParam("ipWhitelist") ipWhitelist: String?,
        @QueryParam("ipWhitelistList") ipWhitelistList: List<String>?,
        @QueryParam("activeTimeout") activeTimeout: Long?,
        @QueryParam("timeout") timeout: Long?,
        @QueryParam("status") status: String?,
        @BeanParam pageQuery: PageQuery,
    ): R<PageResult<SysClientVo>> {
        val bo = SysClientBo(
            id = id,
            clientId = clientId,
            clientKey = clientKey,
            clientSecret = clientSecret,
            grantTypeList = grantTypeList,
            grantType = grantType,
            deviceType = deviceType,
            accessPath = accessPath,
            accessPathList = accessPathList,
            ipWhitelist = ipWhitelist,
            ipWhitelistList = ipWhitelistList,
            activeTimeout = activeTimeout,
            timeout = timeout,
            status = status,
        )
        return R.ok(sysClientService.queryPageList(bo, pageQuery))
    }

    /**
     * 导出客户端管理列表，便于离线审计与配置核查。
     */
    @SaCheckPermission("system:client:export")
    @Log(title = "客户端管理", businessType = BusinessType.EXPORT)
    @POST
    @Path("/export")
    fun export(
        @QueryParam("id") id: Long?,
        @QueryParam("clientId") clientId: String?,
        @QueryParam("clientKey") clientKey: String?,
        @QueryParam("clientSecret") clientSecret: String?,
        @QueryParam("grantTypeList") grantTypeList: List<String>?,
        @QueryParam("grantType") grantType: String?,
        @QueryParam("deviceType") deviceType: String?,
        @QueryParam("accessPath") accessPath: String?,
        @QueryParam("accessPathList") accessPathList: List<String>?,
        @QueryParam("ipWhitelist") ipWhitelist: String?,
        @QueryParam("ipWhitelistList") ipWhitelistList: List<String>?,
        @QueryParam("activeTimeout") activeTimeout: Long?,
        @QueryParam("timeout") timeout: Long?,
        @QueryParam("status") status: String?,
    ): Response {
        val bo = SysClientBo(
            id = id,
            clientId = clientId,
            clientKey = clientKey,
            clientSecret = clientSecret,
            grantTypeList = grantTypeList,
            grantType = grantType,
            deviceType = deviceType,
            accessPath = accessPath,
            accessPathList = accessPathList,
            ipWhitelist = ipWhitelist,
            ipWhitelistList = ipWhitelistList,
            activeTimeout = activeTimeout,
            timeout = timeout,
            status = status,
        )
        val list: List<SysClientVo> = sysClientService.queryList(bo)
        return ExcelBuilder.of(list, SysClientVo::class.java).sheetName("客户端管理").toResponse()
    }

    /**
     * 获取单个客户端的详细配置信息。
     */
    @SaCheckPermission("system:client:query")
    @GET
    @Path("/{id}")
    fun getInfo(@NotNull(message = "主键不能为空") @PathParam("id") id: Long): R<SysClientVo?> {
        return R.ok(sysClientService.queryById(id))
    }

    /**
     * 新增客户端配置，入库前先校验客户端 key 是否唯一。
     */
    @SaCheckPermission("system:client:add")
    @Log(title = "客户端管理", businessType = BusinessType.INSERT)
    @RepeatSubmit
    @POST
    fun add(@Valid @ConvertGroup(to = AddGroup::class) bo: SysClientBo): R<Void> {
        if (!sysClientService.checkClickKeyUnique(bo)) {
            return R.fail("新增客户端'" + bo.clientKey + "'失败，客户端key已存在")
        }
        return toAjax(sysClientService.insertByBo(bo))
    }

    /**
     * 修改客户端配置，避免重复占用同一个客户端 key。
     */
    @SaCheckPermission("system:client:edit")
    @Log(title = "客户端管理", businessType = BusinessType.UPDATE)
    @RepeatSubmit
    @PUT
    fun edit(@Valid @ConvertGroup(to = EditGroup::class) bo: SysClientBo): R<Void> {
        if (!sysClientService.checkClickKeyUnique(bo)) {
            return R.fail("修改客户端'" + bo.clientKey + "'失败，客户端key已存在")
        }
        return toAjax(sysClientService.updateByBo(bo))
    }

    /**
     * 修改客户端启停状态。
     */
    @SaCheckPermission("system:client:edit")
    @Log(title = "客户端管理", businessType = BusinessType.UPDATE)
    @PUT
    @Path("/changeStatus")
    fun changeStatus(bo: SysClientBo): R<Void> {
        return toAjax(sysClientService.updateClientStatus(bo.clientId, bo.status))
    }

    /**
     * 批量删除客户端配置。
     */
    @SaCheckPermission("system:client:remove")
    @Log(title = "客户端管理", businessType = BusinessType.DELETE)
    @DELETE
    @Path("/{ids}")
    fun remove(@NotEmpty(message = "主键不能为空") @PathParam("ids") ids: Array<Long>): R<Void> {
        return toAjax(sysClientService.deleteWithValidByIds(ids.toList(), true))
    }

    private fun toAjax(rows: Int): R<Void> = if (rows > 0) R.ok<Void>() else R.fail<Void>("操作失败")

    private fun toAjax(result: Boolean): R<Void> = if (result) R.ok<Void>() else R.fail<Void>("操作失败")
}
