package com.soy.system.service

import com.soy.common.core.domain.PageResult
import com.soy.common.mybatis.core.page.PageQuery
import com.soy.system.domain.bo.SysConfigBo
import com.soy.system.domain.vo.SysConfigVo

/**
 * 参数配置 服务层
 */
interface ISysConfigService {
    /**
     * 分页查询参数配置列表
     */
    fun selectPageConfigList(config: SysConfigBo, pageQuery: PageQuery): PageResult<SysConfigVo>

    /**
     * 查询参数配置信息
     */
    fun selectConfigById(configId: Long): SysConfigVo?

    /**
     * 根据键名查询参数配置信息
     */
    fun selectConfigByKey(configKey: String): String

    /**
     * 获取注册开关
     */
    fun selectRegisterEnabled(): Boolean

    /**
     * 查询参数配置列表
     */
    fun selectConfigList(config: SysConfigBo): List<SysConfigVo>

    /**
     * 新增参数配置
     */
    fun insertConfig(bo: SysConfigBo): String

    /**
     * 修改参数配置
     */
    fun updateConfig(bo: SysConfigBo): String

    /**
     * 批量删除参数信息
     */
    fun deleteConfigByIds(configIds: Collection<Long>)

    /**
     * 重置参数缓存数据
     */
    fun resetConfigCache()

    /**
     * 校验参数键名是否唯一
     */
    fun checkConfigKeyUnique(config: SysConfigBo): Boolean
}