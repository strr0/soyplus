package com.soy.system.service.impl

import com.baomidou.mybatisplus.extension.kotlin.KtQueryWrapper
import com.baomidou.mybatisplus.extension.plugins.pagination.Page
import com.fasterxml.jackson.databind.ObjectMapper
import com.soy.common.core.domain.PageResult
import com.soy.common.core.utils.StringUtils
import com.soy.common.mybatis.core.page.PageQuery
import com.soy.system.api.UserService
import com.soy.system.domain.SysNotice
import com.soy.system.domain.SysUser
import com.soy.system.domain.bo.SysNoticeBo
import com.soy.system.domain.vo.SysNoticeVo
import com.soy.system.mapper.SysNoticeMapper
import com.soy.system.mapper.SysUserMapper
import com.soy.system.service.ISysNoticeService
import jakarta.enterprise.context.ApplicationScoped
import java.util.*

/**
 * 公告 服务层实现
 */
@ApplicationScoped
class SysNoticeServiceImpl(
    private val noticeMapper: SysNoticeMapper,
    private val userMapper: SysUserMapper,
    private val userService: UserService,
    private val objectMapper: ObjectMapper,
) : ISysNoticeService {

    /**
     * 分页查询通知公告列表
     */
    override fun selectPageNoticeList(notice: SysNoticeBo, pageQuery: PageQuery): PageResult<SysNoticeVo> {
        val kqw: KtQueryWrapper<SysNotice> = buildQueryWrapper(notice)
        val page: Page<SysNoticeVo> = noticeMapper.selectVoPage(pageQuery.build<SysNotice>(), kqw)
        fillCreateByNames(page.records)
        return PageResult.build<SysNoticeVo>(page.records, page.total)
    }

    /**
     * 查询公告信息
     */
    override fun selectNoticeById(noticeId: Long): SysNoticeVo? {
        val notice = noticeMapper.selectVoById(noticeId)
        if (notice != null) {
            fillCreateByNames(listOf(notice))
        }
        return notice
    }

    /**
     * 查询公告列表
     */
    override fun selectNoticeList(notice: SysNoticeBo): List<SysNoticeVo> {
        val kqw: KtQueryWrapper<SysNotice> = buildQueryWrapper(notice)
        val list = noticeMapper.selectVoList(kqw)
        fillCreateByNames(list)
        return list
    }

    private fun fillCreateByNames(notices: List<SysNoticeVo>) {
        notices.forEach { vo ->
            vo.createBy?.let { vo.createByName = userService.selectUserNameById(it) }
        }
    }

    /**
     * 构造公告列表查询条件。
     */
    private fun buildQueryWrapper(bo: SysNoticeBo): KtQueryWrapper<SysNotice> {
        val wrapper = KtQueryWrapper(SysNotice::class.java)
            .like(StringUtils.isNotBlank(bo.noticeTitle), SysNotice::noticeTitle, bo.noticeTitle)
            .eq(StringUtils.isNotBlank(bo.noticeType), SysNotice::noticeType, bo.noticeType)
        if (StringUtils.isNotBlank(bo.createByName)) {
            val sysUser = userMapper.selectVoOne(
                KtQueryWrapper(SysUser::class.java).eq(SysUser::userName, bo.createByName)
            )
            wrapper.eq(SysNotice::createBy, sysUser?.userId)
        }
        return wrapper.orderByAsc(SysNotice::noticeId)
    }

    /**
     * 新增公告
     */
    override fun insertNotice(bo: SysNoticeBo): Int {
        val notice: SysNotice = objectMapper.convertValue(bo, SysNotice::class.java)
        val rows: Int = noticeMapper.insert(notice)
        bo.noticeId = notice.noticeId
        return rows
    }

    /**
     * 修改公告
     */
    override fun updateNotice(bo: SysNoticeBo): Int {
        val notice: SysNotice = objectMapper.convertValue(bo, SysNotice::class.java)
        return noticeMapper.updateById(notice)
    }

    /**
     * 删除公告对象
     */
    override fun deleteNoticeById(noticeId: Long): Int {
        return noticeMapper.deleteById(noticeId)
    }

    /**
     * 批量删除公告信息
     */
    override fun deleteNoticeByIds(noticeIds: Array<Long>): Int {
        return noticeMapper.deleteByIds(Arrays.asList<Long>(*noticeIds))
    }
}
