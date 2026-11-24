package com.soy.system.resource

import cn.dev33.satoken.annotation.SaCheckLogin
import cn.dev33.satoken.annotation.SaCheckPermission
import cn.dev33.satoken.exception.NotLoginException
import cn.dev33.satoken.stp.StpUtil
import com.soy.common.core.constant.CacheNames
import com.soy.common.core.domain.PageResult
import com.soy.common.core.domain.R
import com.soy.common.core.utils.StringUtils
import com.soy.common.log.annotation.Log
import com.soy.common.log.enums.BusinessType
import com.soy.common.redis.annotation.RepeatSubmit
import com.soy.common.redis.utils.RedisUtils
import com.soy.system.domain.vo.SysUserOnlineVo
import jakarta.ws.rs.DELETE
import jakarta.ws.rs.GET
import jakarta.ws.rs.Path
import jakarta.ws.rs.PathParam
import jakarta.ws.rs.Produces
import jakarta.ws.rs.QueryParam
import jakarta.ws.rs.core.MediaType

/**
 * 在线用户监控
 */
@SaCheckLogin
@Path("/monitor/online")
@Produces(MediaType.APPLICATION_JSON)
class SysUserOnlineResource {

    @SaCheckPermission("monitor:online:list")
    @GET
    @Path("/list")
    fun list(
        @QueryParam("ipaddr") ipaddr: String?,
        @QueryParam("userName") userName: String?,
    ): R<PageResult<SysUserOnlineVo>> {
        val keys = RedisUtils.keys(CacheNames.ONLINE_TOKEN_KEY + "*")
        var list = keys.mapNotNull { key ->
            val token = key.substringAfterLast(':')
            if (StpUtil.stpLogic.getTokenActiveTimeoutByToken(token) < -1) {
                null
            } else {
                RedisUtils.getCacheObject<SysUserOnlineVo>(CacheNames.ONLINE_TOKEN_KEY + token)
            }
        }
        if (StringUtils.isNotEmpty(ipaddr) && StringUtils.isNotEmpty(userName)) {
            list = list.filter { it.ipaddr == ipaddr && it.userName == userName }
        } else if (StringUtils.isNotEmpty(ipaddr)) {
            list = list.filter { it.ipaddr == ipaddr }
        } else if (StringUtils.isNotEmpty(userName)) {
            list = list.filter { it.userName == userName }
        }
        return R.ok(PageResult.build(list.reversed()))
    }

    @SaCheckPermission("monitor:online:forceLogout")
    @Log(title = "在线用户", businessType = BusinessType.FORCE)
    @RepeatSubmit
    @DELETE
    @Path("/{tokenId}")
    fun forceLogout(@PathParam("tokenId") tokenId: String): R<Void> {
        try {
            StpUtil.kickoutByTokenValue(tokenId)
        } catch (e: NotLoginException) {
        }
        return R.ok()
    }

    @GET
    fun getInfo(): R<PageResult<SysUserOnlineVo>> {
        val tokenIds = StpUtil.getTokenValueListByLoginId(StpUtil.getLoginIdAsString())
        val list = tokenIds.mapNotNull { token ->
            if (StpUtil.stpLogic.getTokenActiveTimeoutByToken(token) < -1) {
                null
            } else {
                RedisUtils.getCacheObject<SysUserOnlineVo>(CacheNames.ONLINE_TOKEN_KEY + token)
            }
        }
        return R.ok(PageResult.build(list.reversed()))
    }

    @Log(title = "在线设备", businessType = BusinessType.FORCE)
    @RepeatSubmit
    @DELETE
    @Path("/myself/{tokenId}")
    fun remove(@PathParam("tokenId") tokenId: String): R<Void> {
        try {
            val tokenIds = StpUtil.getTokenValueListByLoginId(StpUtil.getLoginIdAsString())
            if (tokenIds.contains(tokenId)) {
                StpUtil.kickoutByTokenValue(tokenId)
            }
        } catch (e: NotLoginException) {
        }
        return R.ok()
    }
}
