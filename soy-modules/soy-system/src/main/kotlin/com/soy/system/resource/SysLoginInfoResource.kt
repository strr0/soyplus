package com.soy.system.resource

import cn.dev33.satoken.annotation.SaCheckLogin
import cn.dev33.satoken.annotation.SaCheckPermission
import cn.hutool.core.convert.Convert
import com.soy.common.core.constant.CacheNames
import com.soy.common.core.domain.PageResult
import com.soy.common.core.domain.R
import com.soy.common.core.utils.StringUtils
import com.soy.common.excel.utils.ExcelBuilder
import com.soy.common.log.annotation.Log
import com.soy.common.log.enums.BusinessType
import com.soy.common.mybatis.core.page.PageQuery
import com.soy.common.redis.annotation.RepeatSubmit
import com.soy.common.redis.utils.RedisUtils
import com.soy.system.domain.bo.SysLoginInfoBo
import com.soy.system.domain.vo.SysLoginInfoVo
import com.soy.system.service.ISysLoginInfoService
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
 * 系统访问记录
 */
@SaCheckLogin
@Path("/monitor/loginInfo")
@Produces(MediaType.APPLICATION_JSON)
class SysLoginInfoResource(
    private val loginInfoService: ISysLoginInfoService,
) {

    @SaCheckPermission("monitor:logininfo:list")
    @GET
    @Path("/list")
    fun list(
        @QueryParam("ipaddr") ipaddr: String?,
        @QueryParam("status") status: String?,
        @QueryParam("userName") userName: String?,
        @QueryParam("beginTime") beginTime: String?,
        @QueryParam("endTime") endTime: String?,
        @BeanParam pageQuery: PageQuery,
    ): R<PageResult<SysLoginInfoVo>> {
        val loginInfo = buildQuery(ipaddr, status, userName, beginTime, endTime)
        return R.ok(loginInfoService.selectPageLoginInfoList(loginInfo, pageQuery))
    }

    @Log(title = "登录日志", businessType = BusinessType.EXPORT)
    @SaCheckPermission("monitor:logininfo:export")
    @POST
    @Path("/export")
    fun export(
        @QueryParam("ipaddr") ipaddr: String?,
        @QueryParam("status") status: String?,
        @QueryParam("userName") userName: String?,
        @QueryParam("beginTime") beginTime: String?,
        @QueryParam("endTime") endTime: String?,
    ): Response {
        val loginInfo = buildQuery(ipaddr, status, userName, beginTime, endTime)
        val list = loginInfoService.selectLoginInfoList(loginInfo)
        return ExcelBuilder.of(list, SysLoginInfoVo::class.java).sheetName("登录日志").toResponse()
    }

    @SaCheckPermission("monitor:logininfo:remove")
    @Log(title = "登录日志", businessType = BusinessType.DELETE)
    @DELETE
    @Path("/{infoIds}")
    fun remove(@PathParam("infoIds") infoIds: String): R<Void> {
        val ids = StringUtils.splitTo(infoIds, Convert::toLong).toTypedArray()
        return toAjax(loginInfoService.deleteLoginInfoByIds(ids))
    }

    @SaCheckPermission("monitor:logininfo:remove")
    @Log(title = "登录日志", businessType = BusinessType.CLEAN)
    @DELETE
    @Path("/clean")
    fun clean(): R<Void> {
        loginInfoService.cleanLoginInfo()
        return R.ok()
    }

    @SaCheckPermission("monitor:logininfo:unlock")
    @Log(title = "账户解锁", businessType = BusinessType.OTHER)
    @RepeatSubmit
    @GET
    @Path("/unlock/{userName}")
    fun unlock(@PathParam("userName") userName: String): R<Void> {
        val loginName = CacheNames.PWD_ERR_CNT_KEY + userName
        if (RedisUtils.hasKey(loginName)) {
            RedisUtils.deleteObject(loginName)
        }
        return R.ok()
    }

    private fun buildQuery(
        ipaddr: String?,
        status: String?,
        userName: String?,
        beginTime: String?,
        endTime: String?,
    ) = SysLoginInfoBo(
        ipaddr = ipaddr,
        status = status,
        userName = userName,
        beginTime = beginTime,
        endTime = endTime,
    )

    private fun toAjax(rows: Int): R<Void> = if (rows > 0) R.ok<Void>() else R.fail<Void>("操作失败")
}
