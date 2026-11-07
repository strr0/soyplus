package com.soy.system.recorder

import com.fasterxml.jackson.databind.ObjectMapper
import com.soy.common.log.event.OperLogEvent
import com.soy.system.domain.SysOperLog
import com.soy.system.mapper.SysOperLogMapper
import jakarta.enterprise.context.ApplicationScoped
import jakarta.enterprise.event.ObservesAsync
import org.jboss.logging.Logger

/**
 * 操作日志异步落库（替代 RuoYi @EventListener + AsyncManager）。
 * 操作地点（IP 归属地）随监控模块补充。
 */
@ApplicationScoped
open class OperLogRecorder(
    private val operLogMapper: SysOperLogMapper,
    private val objectMapper: ObjectMapper,
) {

    fun record(@ObservesAsync event: OperLogEvent) {
        try {
            val operLog = objectMapper.convertValue(event, SysOperLog::class.java)
            operLogMapper.insert(operLog)
        } catch (e: Exception) {
            LOG.error("操作日志落库失败", e)
        }
    }

    companion object {
        private val LOG: Logger = Logger.getLogger(OperLogRecorder::class.java)
    }
}