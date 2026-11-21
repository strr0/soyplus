package com.soy.system.service

import com.soy.common.core.domain.PageResult
import com.soy.common.mybatis.core.page.PageQuery
import com.soy.system.domain.bo.SysClientBo
import com.soy.system.domain.vo.SysClientVo

/**
 * 客户端管理Service接口
 */
interface ISysClientService {
    /**
     * 查询客户端管理
     */
    fun queryById(id: Long): SysClientVo?

    /**
     * 查询客户端信息基于客户端id
     */
    fun queryByClientId(clientId: String): SysClientVo?

    /**
     * 查询客户端管理列表
     */
    fun queryPageList(bo: SysClientBo, pageQuery: PageQuery): PageResult<SysClientVo>

    /**
     * 查询客户端管理列表
     */
    fun queryList(bo: SysClientBo): List<SysClientVo>

    /**
     * 新增客户端管理
     */
    fun insertByBo(bo: SysClientBo): Boolean

    /**
     * 修改客户端管理
     */
    fun updateByBo(bo: SysClientBo): Boolean

    /**
     * 修改状态
     */
    fun updateClientStatus(clientId: String?, status: String?): Int

    /**
     * 校验并批量删除客户端管理信息
     */
    fun deleteWithValidByIds(ids: List<Long>, isValid: Boolean): Int

    /**
     * 校验客户端key是否唯一
     */
    fun checkClickKeyUnique(client: SysClientBo): Boolean
}
