package com.soy.system.service

import com.soy.common.core.domain.PageResult
import com.soy.common.core.service.DictService
import com.soy.common.mybatis.core.page.PageQuery
import com.soy.system.domain.bo.SysDictTypeBo
import com.soy.system.domain.vo.SysDictDataVo
import com.soy.system.domain.vo.SysDictTypeVo

/**
 * 字典 业务层
 */
interface ISysDictTypeService : DictService {
    /**
     * 分页查询字典类型列表
     */
    fun selectPageDictTypeList(bo: SysDictTypeBo, pageQuery: PageQuery): PageResult<SysDictTypeVo>

    /**
     * 根据条件分页查询字典类型
     */
    fun selectDictTypeList(bo: SysDictTypeBo): List<SysDictTypeVo>

    /**
     * 根据所有字典类型
     */
    fun selectDictTypeAll(): List<SysDictTypeVo>

    /**
     * 根据字典类型查询字典数据
     */
    fun selectDictDataByType(dictType: String): List<SysDictDataVo>

    /**
     * 根据字典类型ID查询信息
     */
    fun selectDictTypeById(dictId: Long): SysDictTypeVo?

    /**
     * 根据字典类型查询信息
     */
    fun selectDictTypeByType(dictType: String): SysDictTypeVo?

    /**
     * 批量删除字典信息
     */
    fun deleteDictTypeByIds(dictIds: List<Long>)

    /**
     * 重置字典缓存数据
     */
    fun resetDictCache()

    /**
     * 新增保存字典类型信息
     */
    fun insertDictType(bo: SysDictTypeBo): List<SysDictDataVo>

    /**
     * 修改保存字典类型信息
     */
    fun updateDictType(bo: SysDictTypeBo): List<SysDictDataVo>

    /**
     * 校验字典类型称是否唯一
     */
    fun checkDictTypeUnique(bo: SysDictTypeBo): Boolean
}