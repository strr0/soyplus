package com.soy.system.service.impl

import cn.hutool.core.util.ArrayUtil
import com.baomidou.mybatisplus.extension.kotlin.KtQueryWrapper
import com.baomidou.mybatisplus.extension.plugins.pagination.Page
import com.fasterxml.jackson.databind.ObjectMapper
import com.soy.common.core.domain.PageResult
import com.soy.common.core.utils.StringUtils
import com.soy.common.log.event.OperLogEvent
import com.soy.common.mybatis.core.page.PageQuery
import com.soy.system.domain.SysOperLog
import com.soy.system.domain.bo.SysOperLogBo
import com.soy.system.domain.vo.SysOperLogVo
import com.soy.system.mapper.SysOperLogMapper
import com.soy.system.service.ISysOperLogService
import java.time.LocalDateTime

/**
 * 操作日志 服务层处理
 */
class SysOperLogServiceImpl(
    private val operLogMapper: SysOperLogMapper,
    private val objectMapper: ObjectMapper
) : ISysOperLogService {

    /**
     * 操作日志记录
     */
//    @Async
//    @EventListener
    fun recordOper(operLogEvent: OperLogEvent) {
        val operLog: SysOperLogBo = objectMapper.convertValue(operLogEvent, SysOperLogBo::class.java)
        // 远程查询操作地点
//        operLog.operLocation = AddressUtils.getRealAddressByIP(operLog.operIp)
        insertOperlog(operLog)
    }

    /**
     * 分页查询操作日志列表
     */
    override fun selectPageOperLogList(operLog: SysOperLogBo, pageQuery: PageQuery): PageResult<SysOperLogVo> {
        val kqw: KtQueryWrapper<SysOperLog> = buildQueryWrapper(operLog)
        if (StringUtils.isBlank(pageQuery.orderByColumn)) {
            kqw.orderByDesc(SysOperLog::operId)
        }
        val page: Page<SysOperLogVo> = operLogMapper.selectVoPage(pageQuery.build<SysOperLog>(), kqw)
        return PageResult.build<SysOperLogVo>(page.getRecords(), page.getTotal())
    }

    /**
     * 构造操作日志查询条件。
     *
     * @param operLog 操作日志筛选条件
     * @return 包含业务类型、状态、操作人和时间区间的查询包装器
     */
    private fun buildQueryWrapper(operLog: SysOperLogBo): KtQueryWrapper<SysOperLog> {
        val wrapper = KtQueryWrapper(SysOperLog())
            .like(StringUtils.isNotEmpty(operLog.operIp), SysOperLog::operIp, operLog.operIp)
            .like(StringUtils.isNotEmpty(operLog.title), SysOperLog::title, operLog.title)
            .eq(
                operLog.businessType != null && operLog.businessType!! > 0,
                SysOperLog::businessType, operLog.businessType
            )
            .func({ f ->
                if (ArrayUtil.isNotEmpty<Int?>(operLog.businessTypes)) {
                    f.`in`(SysOperLog::businessType, listOf(operLog.businessTypes))
                }
            })
            .eq(operLog.status != null, SysOperLog::status, operLog.status)
            .like(StringUtils.isNotEmpty(operLog.operName), SysOperLog::operName, operLog.operName)
            .eq(operLog.userId != null, SysOperLog::userId, operLog.userId)
            .eq(operLog.deptId != null, SysOperLog::deptId, operLog.deptId)
            .eq(StringUtils.isNotEmpty(operLog.clientKey), SysOperLog::clientKey, operLog.clientKey)
            .eq(StringUtils.isNotEmpty(operLog.deviceType), SysOperLog::deviceType, operLog.deviceType)
            .like(StringUtils.isNotEmpty(operLog.browser), SysOperLog::browser, operLog.browser)
            .like(StringUtils.isNotEmpty(operLog.os), SysOperLog::os, operLog.os)
            .ge(StringUtils.isNotEmpty(operLog.beginTime), SysOperLog::operTime, operLog.beginTime)
            .le(StringUtils.isNotEmpty(operLog.endTime), SysOperLog::operTime, operLog.endTime)
        return wrapper
    }

    /**
     * 新增操作日志
     */
    override fun insertOperlog(bo: SysOperLogBo) {
        val operLog: SysOperLog = objectMapper.convertValue(bo, SysOperLog::class.java)
        operLog.operTime = LocalDateTime.now()
        operLogMapper.insert(operLog)
    }

    /**
     * 查询系统操作日志集合
     */
    override fun selectOperLogList(operLog: SysOperLogBo): List<SysOperLogVo> {
        val kqw: KtQueryWrapper<SysOperLog> = buildQueryWrapper(operLog)
        return operLogMapper.selectVoList(kqw.orderByDesc(SysOperLog::operId))
    }

    /**
     * 批量删除系统操作日志
     */
    override fun deleteOperLogByIds(operIds: Array<Long>): Int {
        return operLogMapper.deleteByIds(listOf(*operIds))
    }

    /**
     * 查询操作日志详细
     */
    override fun selectOperLogById(operId: Long): SysOperLogVo? {
        return operLogMapper.selectVoById(operId)
    }

    /**
     * 清空操作日志
     */
    override fun cleanOperLog() {
        operLogMapper.delete(KtQueryWrapper(SysOperLog::class.java))
    }
}
