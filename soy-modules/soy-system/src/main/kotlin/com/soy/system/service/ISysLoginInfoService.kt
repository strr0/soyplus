package com.soy.system.service

import com.soy.common.core.domain.PageResult
import com.soy.common.mybatis.core.page.PageQuery
import com.soy.system.domain.bo.SysLoginInfoBo
import com.soy.system.domain.vo.SysLoginInfoVo

/**
 * 系统访问日志情况信息 服务层
 */
interface ISysLoginInfoService {
    /**
     * 分页查询登录日志列表
     */
    fun selectPageLoginInfoList(loginInfo: SysLoginInfoBo, pageQuery: PageQuery): PageResult<SysLoginInfoVo>

    /**
     * 新增系统登录日志
     */
    fun insertLoginInfo(bo: SysLoginInfoBo)

    /**
     * 查询系统登录日志集合
     */
    fun selectLoginInfoList(loginInfo: SysLoginInfoBo): List<SysLoginInfoVo>

    /**
     * 批量删除系统登录日志
     */
    fun deleteLoginInfoByIds(infoIds: Array<Long>): Int

    /**
     * 清空系统登录日志
     */
    fun cleanLoginInfo()
}
