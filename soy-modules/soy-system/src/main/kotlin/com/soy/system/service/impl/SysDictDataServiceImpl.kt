package com.soy.system.service.impl

import com.baomidou.mybatisplus.extension.kotlin.KtQueryWrapper
import com.baomidou.mybatisplus.extension.plugins.pagination.Page
import com.fasterxml.jackson.databind.ObjectMapper
import com.soy.common.core.constant.CacheNames
import com.soy.common.core.domain.PageResult
import com.soy.common.core.exception.ServiceException
import com.soy.common.core.utils.StringUtils
import com.soy.common.mybatis.core.page.PageQuery
import com.soy.common.redis.utils.CacheUtils
import com.soy.system.domain.SysDictData
import com.soy.system.domain.bo.SysDictDataBo
import com.soy.system.domain.vo.SysDictDataVo
import com.soy.system.mapper.SysDictDataMapper
import com.soy.system.service.ISysDictDataService
import jakarta.enterprise.context.ApplicationScoped

/**
 * 字典 业务层处理
 */
@ApplicationScoped
class SysDictDataServiceImpl(
    private val dictDataMapper: SysDictDataMapper,
    private val objectMapper: ObjectMapper,
) : ISysDictDataService {

    /**
     * 分页查询字典数据列表
     */
    override fun selectPageDictDataList(dictData: SysDictDataBo, pageQuery: PageQuery): PageResult<SysDictDataVo> {
        val kqw: KtQueryWrapper<SysDictData> = buildQueryWrapper(dictData)
        val page: Page<SysDictDataVo> = dictDataMapper.selectVoPage(pageQuery.build<SysDictData>(), kqw)
        return PageResult.build<SysDictDataVo>(page.getRecords(), page.getTotal())
    }

    /**
     * 根据条件分页查询字典数据
     */
    override fun selectDictDataList(dictData: SysDictDataBo): List<SysDictDataVo> {
        val kqw: KtQueryWrapper<SysDictData> = buildQueryWrapper(dictData)
        return dictDataMapper.selectVoList(kqw)
    }

    /**
     * 构造字典数据列表查询条件。
     */
    private fun buildQueryWrapper(bo: SysDictDataBo): KtQueryWrapper<SysDictData> {
        val wrapper = KtQueryWrapper(SysDictData::class.java)
            .eq(bo.dictSort != null, SysDictData::dictSort, bo.dictSort)
            .like(StringUtils.isNotEmpty(bo.dictLabel), SysDictData::dictLabel, bo.dictLabel)
            .eq(StringUtils.isNotEmpty(bo.dictType), SysDictData::dictType, bo.dictType)
            .orderByAsc(SysDictData::dictSort, SysDictData::dictCode)
        return wrapper
    }

    /**
     * 根据字典类型和字典键值查询字典数据信息
     */
    override fun selectDictLabel(dictType: String, dictValue: String): String? {
        return dictDataMapper.selectOne(KtQueryWrapper(SysDictData())
            .eq(SysDictData::dictType, dictType)
            .eq(SysDictData::dictValue, dictValue))?.dictLabel
    }

    /**
     * 根据字典数据ID查询信息
     */
    override fun selectDictDataById(dictCode: Long): SysDictDataVo? {
        return dictDataMapper.selectVoById(dictCode)
    }

    /**
     * 批量删除字典数据信息
     */
    override fun deleteDictDataByIds(dictCodes: List<Long>) {
        val list: MutableList<SysDictData?> = dictDataMapper.selectByIds(dictCodes)
        dictDataMapper.deleteByIds(dictCodes)
        list.forEach { x -> if (x != null) CacheUtils.evict(CacheNames.SYS_DICT, x.dictType!!) }
    }

    /**
     * 新增保存字典数据信息
     */
    override fun insertDictData(bo: SysDictDataBo): List<SysDictDataVo> {
        val data: SysDictData = objectMapper.convertValue(bo, SysDictData::class.java)
        val row: Int = dictDataMapper.insert(data)
        if (row > 0) {
            val dictType = data.dictType!!
            val result = dictDataMapper.selectDictDataByType(dictType)
            CacheUtils.put(CacheNames.SYS_DICT, dictType, result)
            return result
        }
        throw ServiceException("操作失败")
    }

    /**
     * 修改保存字典数据信息
     */
    override fun updateDictData(bo: SysDictDataBo): List<SysDictDataVo> {
        val data: SysDictData = objectMapper.convertValue(bo, SysDictData::class.java)
        val row: Int = dictDataMapper.updateById(data)
        if (row > 0) {
            val dictType = data.dictType!!
            val result = dictDataMapper.selectDictDataByType(dictType)
            CacheUtils.put(CacheNames.SYS_DICT, dictType, result)
            return result
        }
        throw ServiceException("操作失败")
    }

    /**
     * 校验字典键值是否唯一
     */
    override fun checkDictDataUnique(dict: SysDictDataBo): Boolean {
        val exist: Boolean = dictDataMapper.exists(KtQueryWrapper(SysDictData::class.java)
            .eq(SysDictData::dictType, dict.dictType)
            .eq(SysDictData::dictValue, dict.dictValue)
            .ne(dict.dictCode != null, SysDictData::dictCode, dict.dictCode))
        return !exist
    }
}
