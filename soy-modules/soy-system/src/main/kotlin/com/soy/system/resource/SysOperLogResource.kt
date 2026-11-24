package com.soy.system.resource

import cn.dev33.satoken.annotation.SaCheckLogin
import cn.dev33.satoken.annotation.SaCheckPermission
import cn.hutool.core.convert.Convert
import com.soy.common.core.domain.PageResult
import com.soy.common.core.domain.R
import com.soy.common.core.utils.StringUtils
import com.soy.common.excel.utils.ExcelBuilder
import com.soy.common.log.annotation.Log
import com.soy.common.log.enums.BusinessType
import com.soy.common.mybatis.core.page.PageQuery
import com.soy.system.domain.bo.SysOperLogBo
import com.soy.system.domain.vo.SysOperLogVo
import com.soy.system.service.ISysOperLogService
import jakarta.ws.rs.BeanParam
import jakarta.ws.rs.DELETE
import jakarta.ws.rs.GET
import jakarta.ws.rs.POST
import jakarta.ws.rs.Path
import jakarta.ws.rs.PathParam
import jakarta.ws.rs.Produces
import jakarta.ws.rs.QueryParam
import jakarta.ws.rs.core.MediaType
import jakarta.ws.rs.core.Response

/**
 * 操作日志记录
 */
@SaCheckLogin
@Path("/monitor/operlog")
@Produces(MediaType.APPLICATION_JSON)
class SysOperLogResource(
    private val operLogService: ISysOperLogService,
) {

    @SaCheckPermission("monitor:operlog:list")
    @GET
    @Path("/list")
    fun list(
        @QueryParam("operIp") operIp: String?,
        @QueryParam("title") title: String?,
        @QueryParam("businessType") businessType: Int?,
        @QueryParam("businessTypes") businessTypes: List<String>?,
        @QueryParam("status") status: Int?,
        @QueryParam("operName") operName: String?,
        @QueryParam("userId") userId: Long?,
        @QueryParam("deptId") deptId: Long?,
        @QueryParam("clientKey") clientKey: String?,
        @QueryParam("deviceType") deviceType: String?,
        @QueryParam("browser") browser: String?,
        @QueryParam("os") os: String?,
        @QueryParam("beginTime") beginTime: String?,
        @QueryParam("endTime") endTime: String?,
        @BeanParam pageQuery: PageQuery,
    ): R<PageResult<SysOperLogVo>> {
        val operLog = buildQuery(
            operIp, title, businessType, businessTypes, status, operName, userId, deptId,
            clientKey, deviceType, browser, os, beginTime, endTime,
        )
        return R.ok(operLogService.selectPageOperLogList(operLog, pageQuery))
    }

    @Log(title = "操作日志", businessType = BusinessType.EXPORT)
    @SaCheckPermission("monitor:operlog:export")
    @POST
    @Path("/export")
    fun export(
        @QueryParam("operIp") operIp: String?,
        @QueryParam("title") title: String?,
        @QueryParam("businessType") businessType: Int?,
        @QueryParam("businessTypes") businessTypes: List<String>?,
        @QueryParam("status") status: Int?,
        @QueryParam("operName") operName: String?,
        @QueryParam("userId") userId: Long?,
        @QueryParam("deptId") deptId: Long?,
        @QueryParam("clientKey") clientKey: String?,
        @QueryParam("deviceType") deviceType: String?,
        @QueryParam("browser") browser: String?,
        @QueryParam("os") os: String?,
        @QueryParam("beginTime") beginTime: String?,
        @QueryParam("endTime") endTime: String?,
    ): Response {
        val operLog = buildQuery(
            operIp, title, businessType, businessTypes, status, operName, userId, deptId,
            clientKey, deviceType, browser, os, beginTime, endTime,
        )
        val list = operLogService.selectOperLogList(operLog)
        return ExcelBuilder.of(list, SysOperLogVo::class.java).sheetName("操作日志").toResponse()
    }

    @Log(title = "操作日志", businessType = BusinessType.DELETE)
    @SaCheckPermission("monitor:operlog:remove")
    @DELETE
    @Path("/{operIds}")
    fun remove(@PathParam("operIds") operIds: String): R<Void> {
        val ids = StringUtils.splitTo(operIds, Convert::toLong).toTypedArray()
        return toAjax(operLogService.deleteOperLogByIds(ids))
    }

    @Log(title = "操作日志", businessType = BusinessType.CLEAN)
    @SaCheckPermission("monitor:operlog:remove")
    @DELETE
    @Path("/clean")
    fun clean(): R<Void> {
        operLogService.cleanOperLog()
        return R.ok()
    }

    private fun buildQuery(
        operIp: String?,
        title: String?,
        businessType: Int?,
        businessTypes: List<String>?,
        status: Int?,
        operName: String?,
        userId: Long?,
        deptId: Long?,
        clientKey: String?,
        deviceType: String?,
        browser: String?,
        os: String?,
        beginTime: String?,
        endTime: String?,
    ) = SysOperLogBo(
        operIp = operIp,
        title = title,
        businessType = businessType,
        businessTypes = businessTypes
            ?.flatMap { StringUtils.splitTo(it, Convert::toInt) }
            ?.takeIf { it.isNotEmpty() }
            ?.toTypedArray(),
        status = status,
        operName = operName,
        userId = userId,
        deptId = deptId,
        clientKey = clientKey,
        deviceType = deviceType,
        browser = browser,
        os = os,
        beginTime = beginTime,
        endTime = endTime,
    )

    private fun toAjax(rows: Int): R<Void> = if (rows > 0) R.ok<Void>() else R.fail<Void>("操作失败")
}
