package com.soy.system.service.impl

import com.baomidou.mybatisplus.extension.kotlin.KtQueryWrapper
import com.baomidou.mybatisplus.extension.plugins.pagination.Page
import com.fasterxml.jackson.databind.ObjectMapper
import com.soy.common.core.domain.PageResult
import com.soy.common.core.utils.StringUtils
import com.soy.common.mybatis.core.page.PageQuery
import com.soy.system.domain.SysLoginInfo
import com.soy.system.domain.bo.SysLoginInfoBo
import com.soy.system.domain.vo.SysLoginInfoVo
import com.soy.system.mapper.SysLoginInfoMapper
import com.soy.system.service.ISysLoginInfoService
import jakarta.enterprise.context.ApplicationScoped
import java.time.LocalDateTime

/**
 * 系统访问日志情况信息 服务层处理
 */
@ApplicationScoped
class SysLoginInfoServiceImpl(
    private val loginInfoMapper: SysLoginInfoMapper,
    private val objectMapper: ObjectMapper,
) : ISysLoginInfoService {

    /**
     * 将日志片段包装为统一的方括号格式。
     */
    private fun getBlock(msg: Any?): String {
        var msg = msg
        if (msg == null) {
            msg = ""
        }
        return "[" + msg + "]"
    }

    /**
     * 分页查询登录日志列表
     */
    override fun selectPageLoginInfoList(loginInfo: SysLoginInfoBo, pageQuery: PageQuery): PageResult<SysLoginInfoVo> {
        val wrapper = buildQueryWrapper(loginInfo)
        if (StringUtils.isBlank(pageQuery.orderByColumn)) {
            wrapper.orderByDesc(SysLoginInfo::infoId)
        }
        val page: Page<SysLoginInfoVo> = loginInfoMapper.selectVoPage(pageQuery.build<SysLoginInfo>(), wrapper)
        return PageResult.build(page.records, page.total)
    }

    /**
     * 新增系统登录日志
     */
    override fun insertLoginInfo(bo: SysLoginInfoBo) {
        val loginInfo: SysLoginInfo = objectMapper.convertValue(bo, SysLoginInfo::class.java)
        loginInfo.loginTime = LocalDateTime.now()
        loginInfoMapper.insert(loginInfo)
    }

    /**
     * 查询系统登录日志集合
     */
    override fun selectLoginInfoList(loginInfo: SysLoginInfoBo): List<SysLoginInfoVo> {
        return loginInfoMapper.selectVoList(
            buildQueryWrapper(loginInfo)
                .orderByDesc(SysLoginInfo::infoId)
        )
    }

    /**
     * 构造登录日志列表查询条件。
     */
    private fun buildQueryWrapper(loginInfo: SysLoginInfoBo): KtQueryWrapper<SysLoginInfo> {
        val wrapper = KtQueryWrapper(SysLoginInfo::class.java)
            .like(StringUtils.isNotEmpty(loginInfo.ipaddr), SysLoginInfo::ipaddr, loginInfo.ipaddr)
            .eq(StringUtils.isNotEmpty(loginInfo.status), SysLoginInfo::status, loginInfo.status)
            .like(StringUtils.isNotEmpty(loginInfo.userName), SysLoginInfo::userName, loginInfo.userName)
            .ge(StringUtils.isNotEmpty(loginInfo.beginTime), SysLoginInfo::loginTime, loginInfo.beginTime)
            .le(StringUtils.isNotEmpty(loginInfo.endTime), SysLoginInfo::loginTime, loginInfo.endTime)
        return wrapper
    }

    /**
     * 批量删除系统登录日志
     */
    override fun deleteLoginInfoByIds(infoIds: Array<Long>): Int {
        return loginInfoMapper.deleteByIds(listOf(*infoIds))
    }

    /**
     * 清空系统登录日志
     */
    override fun cleanLoginInfo() {
        loginInfoMapper.delete(KtQueryWrapper(SysLoginInfo::class.java))
    }
}
