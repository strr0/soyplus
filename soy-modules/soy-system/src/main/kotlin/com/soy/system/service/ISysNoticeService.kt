package com.soy.system.service

import com.soy.common.core.domain.PageResult
import com.soy.common.mybatis.core.page.PageQuery
import com.soy.system.domain.bo.SysNoticeBo
import com.soy.system.domain.vo.SysNoticeVo

/**
 * 公告 服务层
 */
interface ISysNoticeService {
    /**
     * 分页查询通知公告列表
     */
    fun selectPageNoticeList(notice: SysNoticeBo, pageQuery: PageQuery): PageResult<SysNoticeVo>

    /**
     * 查询公告信息
     */
    fun selectNoticeById(noticeId: Long): SysNoticeVo?

    /**
     * 查询公告列表
     */
    fun selectNoticeList(notice: SysNoticeBo): List<SysNoticeVo>

    /**
     * 新增公告
     */
    fun insertNotice(bo: SysNoticeBo): Int

    /**
     * 修改公告
     */
    fun updateNotice(bo: SysNoticeBo): Int

    /**
     * 删除公告信息
     */
    fun deleteNoticeById(noticeId: Long): Int

    /**
     * 批量删除公告信息
     */
    fun deleteNoticeByIds(noticeIds: Array<Long>): Int
}
