package com.soy.system.service

import com.soy.common.core.domain.PageResult
import com.soy.common.mybatis.core.page.PageQuery
import com.soy.system.domain.bo.SysOperLogBo
import com.soy.system.domain.vo.SysOperLogVo

/**
 * 操作日志 服务层
 */
interface ISysOperLogService {
    /**
     * 分页查询操作日志列表
     */
    fun selectPageOperLogList(operLog: SysOperLogBo, pageQuery: PageQuery): PageResult<SysOperLogVo>

    /**
     * 新增操作日志
     */
    fun insertOperlog(bo: SysOperLogBo)

    /**
     * 查询系统操作日志集合
     */
    fun selectOperLogList(operLog: SysOperLogBo): List<SysOperLogVo>

    /**
     * 批量删除系统操作日志
     */
    fun deleteOperLogByIds(operIds: Array<Long>): Int

    /**
     * 查询操作日志详细
     */
    fun selectOperLogById(operId: Long): SysOperLogVo?

    /**
     * 清空操作日志
     */
    fun cleanOperLog()
}
