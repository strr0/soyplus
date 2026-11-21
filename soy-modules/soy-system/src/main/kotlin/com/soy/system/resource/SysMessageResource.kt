package com.soy.system.resource

import com.soy.common.core.domain.R
import com.soy.common.satoken.utils.LoginHelper
import com.soy.system.domain.vo.SysMessageBoxVo
import com.soy.system.service.ISysMessageService
import jakarta.ws.rs.GET
import jakarta.ws.rs.Path
import jakarta.ws.rs.Produces
import jakarta.ws.rs.core.MediaType

/**
 * 消息记录控制器
 */
@Path("/resource/message")
@Produces(MediaType.APPLICATION_JSON)
class SysMessageResource(
    private val messageService: ISysMessageService,
) {

    /**
     * 查询当前用户消息盒子数据
     */
    @GET
    @Path("/box")
    fun getBox(): R<SysMessageBoxVo?> = R.ok(messageService.queryMessageBox(LoginHelper.getUserId()!!))
}
