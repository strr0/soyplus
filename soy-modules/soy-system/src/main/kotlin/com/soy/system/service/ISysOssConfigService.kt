package com.soy.system.service

import com.soy.common.core.domain.PageResult
import com.soy.common.mybatis.core.page.PageQuery
import com.soy.system.domain.bo.SysOssConfigBo
import com.soy.system.domain.vo.SysOssConfigVo

/**
 * 对象存储配置Service接口
 */
interface ISysOssConfigService {
    /**
     * 初始化OSS配置
     */
    fun init()

    /**
     * 查询单个
     */
    fun queryById(ossConfigId: Long): SysOssConfigVo?

    /**
     * 查询列表
     */
    fun queryPageList(bo: SysOssConfigBo, pageQuery: PageQuery): PageResult<SysOssConfigVo>

    /**
     * 根据新增业务对象插入对象存储配置
     */
    fun insertByBo(bo: SysOssConfigBo): Boolean

    /**
     * 根据编辑业务对象修改对象存储配置
     */
    fun updateByBo(bo: SysOssConfigBo): Boolean

    /**
     * 校验并删除数据
     */
    fun deleteWithValidByIds(ids: List<Long>, isValid: Boolean): Boolean

    /**
     * 启用停用状态
     */
    fun updateOssConfigStatus(bo: SysOssConfigBo): Int
}
