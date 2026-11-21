package com.soy.system.service

import com.soy.common.core.domain.PageResult
import com.soy.common.mybatis.core.page.PageQuery
import com.soy.system.domain.bo.SysDictDataBo
import com.soy.system.domain.vo.SysDictDataVo

/**
 * 字典 业务层
 */
interface ISysDictDataService {
    /**
     * 分页查询字典数据列表
     */
    fun selectPageDictDataList(bo: SysDictDataBo, pageQuery: PageQuery): PageResult<SysDictDataVo>

    /**
     * 根据条件分页查询字典数据
     */
    fun selectDictDataList(bo: SysDictDataBo): List<SysDictDataVo>

    /**
     * 根据字典类型和字典键值查询字典数据信息
     */
    fun selectDictLabel(dictType: String, dictValue: String): String?

    /**
     * 根据字典数据ID查询信息
     */
    fun selectDictDataById(dictCode: Long): SysDictDataVo?

    /**
     * 批量删除字典数据信息
     */
    fun deleteDictDataByIds(dictCodes: List<Long>)

    /**
     * 新增保存字典数据信息
     */
    fun insertDictData(bo: SysDictDataBo): List<SysDictDataVo>

    /**
     * 修改保存字典数据信息
     */
    fun updateDictData(bo: SysDictDataBo): List<SysDictDataVo>

    /**
     * 校验字典键值是否唯一
     */
    fun checkDictDataUnique(bo: SysDictDataBo): Boolean
}