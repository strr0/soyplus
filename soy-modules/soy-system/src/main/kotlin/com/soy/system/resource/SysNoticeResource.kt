package com.soy.system.resource

import cn.dev33.satoken.annotation.SaCheckLogin
import cn.dev33.satoken.annotation.SaCheckPermission
import cn.hutool.core.convert.Convert
import com.soy.common.core.domain.PageResult
import com.soy.common.core.domain.R
import com.soy.common.core.utils.StringUtils
import com.soy.common.log.annotation.Log
import com.soy.common.log.enums.BusinessType
import com.soy.common.mybatis.core.page.PageQuery
import com.soy.common.redis.annotation.RepeatSubmit
import com.soy.system.domain.bo.SysNoticeBo
import com.soy.system.domain.vo.SysNoticeVo
import com.soy.system.service.ISysNoticeService
import jakarta.validation.Valid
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
 * 公告 信息操作处理
 */
@SaCheckLogin
@Path("/system/notice")
@Produces(MediaType.APPLICATION_JSON)
class SysNoticeResource(
    private val noticeService: ISysNoticeService,
) {

    /**
     * 分页查询通知公告列表。
     */
    @SaCheckPermission("system:notice:list")
    @GET
    @Path("/list")
    fun list(
        @QueryParam("noticeTitle") noticeTitle: String?,
        @QueryParam("noticeType") noticeType: String?,
        @QueryParam("createByName") createByName: String?,
        @BeanParam pageQuery: PageQuery,
    ): R<PageResult<SysNoticeVo>> {
        val notice = SysNoticeBo(
            noticeTitle = noticeTitle,
            noticeType = noticeType,
            createByName = createByName,
        )
        return R.ok(noticeService.selectPageNoticeList(notice, pageQuery))
    }

    /**
     * 根据通知公告编号获取详细信息
     */
    @SaCheckPermission("system:notice:query")
    @GET
    @Path(value = "/{noticeId}")
    fun getInfo(@PathParam("noticeId") noticeId: Long): R<SysNoticeVo?> {
        return R.ok(noticeService.selectNoticeById(noticeId))
    }

    /**
     * 新增通知公告。
     */
    @SaCheckPermission("system:notice:add")
    @Log(title = "通知公告", businessType = BusinessType.INSERT)
    @RepeatSubmit
    @POST
    fun add(@Valid notice: SysNoticeBo): R<Void> {
        val rows: Int = noticeService.insertNotice(notice)
        if (rows <= 0) {
            return R.fail()
        }
        return R.ok()
    }

    /**
     * 修改通知公告。
     */
    @SaCheckPermission("system:notice:edit")
    @Log(title = "通知公告", businessType = BusinessType.UPDATE)
    @RepeatSubmit
    @PUT
    fun edit(@Valid notice: SysNoticeBo): R<Void> {
        return toAjax(noticeService.updateNotice(notice))
    }

    /**
     * 删除通知公告
     */
    @SaCheckPermission("system:notice:remove")
    @Log(title = "通知公告", businessType = BusinessType.DELETE)
    @DELETE
    @Path("/{noticeIds}")
    fun remove(@PathParam("noticeIds") noticeIds: String): R<Void> {
        val ids = StringUtils.splitTo(noticeIds, Convert::toLong).toTypedArray()
        return toAjax(noticeService.deleteNoticeByIds(ids))
    }

    private fun toAjax(rows: Int): R<Void> = if (rows > 0) R.ok<Void>() else R.fail<Void>("操作失败")
}
