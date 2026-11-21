package com.soy.system.domain.vo

/**
 * 消息盒子视图对象
 */
data class SysMessageBoxVo(
    /**
     * 系统消息
     */
    var systemList: List<SysMessageVo> = ArrayList<SysMessageVo>(),

    /**
     * 通知公告消息
     */
    var noticeList: List<SysMessageVo> = ArrayList<SysMessageVo>(),

    /**
     * 工作流消息
     */
    var workflowList: List<SysMessageVo> = ArrayList<SysMessageVo>(),
)
