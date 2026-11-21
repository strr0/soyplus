package com.soy.system.resource

import com.soy.common.core.domain.R
import com.soy.common.satoken.utils.LoginHelper
import com.soy.system.domain.vo.SysSocialVo
import com.soy.system.service.ISysSocialService
import jakarta.ws.rs.GET
import jakarta.ws.rs.Path
import jakarta.ws.rs.Produces
import jakarta.ws.rs.core.MediaType

/**
 * 社会化关系
 */
@Path("/system/social")
@Produces(MediaType.APPLICATION_JSON)
class SysSocialResource(
    private val socialUserService: ISysSocialService,
) {

    /**
     * 查询当前登录用户的社会化账号绑定列表。
     */
    @GET
    @Path("/list")
    fun list(): R<List<SysSocialVo>> {
        return R.ok(socialUserService.queryListByUserId(LoginHelper.getUserId()!!))
    }
}
