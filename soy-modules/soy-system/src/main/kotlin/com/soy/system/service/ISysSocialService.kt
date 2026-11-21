package com.soy.system.service

import com.soy.system.domain.bo.SysSocialBo
import com.soy.system.domain.vo.SysSocialVo

/**
 * 社会化关系Service接口
 */
interface ISysSocialService {
    /**
     * 查询社会化关系
     */
    fun queryById(id: String): SysSocialVo?

    /**
     * 查询社会化关系列表
     */
    fun queryList(bo: SysSocialBo): List<SysSocialVo>

    /**
     * 查询社会化关系列表
     */
    fun queryListByUserId(userId: Long): List<SysSocialVo>

    /**
     * 新增授权关系
     */
    fun insertByBo(bo: SysSocialBo): Boolean

    /**
     * 更新社会化关系
     */
    fun updateByBo(bo: SysSocialBo): Boolean

    /**
     * 删除社会化关系信息
     */
    fun deleteWithValidById(id: Long): Boolean


    /**
     * 根据 authId 查询
     */
    fun selectByAuthId(authId: String): List<SysSocialVo>
}
