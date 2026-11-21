package com.soy.system.service.impl

import cn.hutool.core.collection.CollUtil
import com.baomidou.mybatisplus.extension.kotlin.KtQueryWrapper
import com.baomidou.mybatisplus.extension.kotlin.KtUpdateWrapper
import com.baomidou.mybatisplus.extension.plugins.pagination.Page
import com.fasterxml.jackson.databind.ObjectMapper
import com.soy.common.core.constant.CacheNames
import com.soy.common.core.domain.PageResult
import com.soy.common.core.domain.dto.DictDataDTO
import com.soy.common.core.domain.dto.DictTypeDTO
import com.soy.common.core.exception.ServiceException
import com.soy.common.core.service.DictService
import com.soy.common.core.utils.StringUtils
import com.soy.common.mybatis.core.page.PageQuery
import com.soy.common.redis.utils.CacheUtils
import com.soy.system.domain.SysDictData
import com.soy.system.domain.SysDictType
import com.soy.system.domain.bo.SysDictTypeBo
import com.soy.system.domain.vo.SysDictDataVo
import com.soy.system.domain.vo.SysDictTypeVo
import com.soy.system.mapper.SysDictDataMapper
import com.soy.system.mapper.SysDictTypeMapper
import com.soy.system.service.ISysDictTypeService
import jakarta.enterprise.context.ApplicationScoped

/**
 * 字典 业务层处理
 */
@ApplicationScoped
class SysDictTypeServiceImpl(
    private val dictTypeMapper: SysDictTypeMapper,
    private val dictDataMapper: SysDictDataMapper,
    private val objectMapper: ObjectMapper,
) : ISysDictTypeService, DictService {

    /**
     * 分页查询字典类型列表
     */
    override fun selectPageDictTypeList(dictType: SysDictTypeBo, pageQuery: PageQuery): PageResult<SysDictTypeVo> {
        val kqw: KtQueryWrapper<SysDictType> = buildQueryWrapper(dictType)
        val page: Page<SysDictTypeVo> = dictTypeMapper.selectVoPage(pageQuery.build<SysDictType>(), kqw)
        return PageResult.build<SysDictTypeVo>(page.getRecords(), page.getTotal())
    }

    /**
     * 根据条件分页查询字典类型
     */
    override fun selectDictTypeList(dictType: SysDictTypeBo): List<SysDictTypeVo> {
        val kqw: KtQueryWrapper<SysDictType> = buildQueryWrapper(dictType)
        return dictTypeMapper.selectVoList(kqw)
    }

    /**
     * 构造字典类型列表查询条件。
     */
    private fun buildQueryWrapper(bo: SysDictTypeBo): KtQueryWrapper<SysDictType> {
        val wrapper = KtQueryWrapper(SysDictType::class.java)
            .like(StringUtils.isNotEmpty(bo.dictName), SysDictType::dictName, bo.dictName)
            .like(StringUtils.isNotEmpty(bo.dictType), SysDictType::dictType, bo.dictType)
            .orderByAsc(SysDictType::dictId)
        return wrapper
    }

    /**
     * 根据所有字典类型
     */
    override fun selectDictTypeAll(): List<SysDictTypeVo> {
        return dictTypeMapper.selectVoList()
    }

    /**
     * 根据字典类型查询字典数据
     */
    override fun selectDictDataByType(dictType: String): List<SysDictDataVo> {
        val cached: List<SysDictDataVo>? = CacheUtils.get(CacheNames.SYS_DICT, dictType)
        if (cached != null) {
            return cached
        }
        val dictDatas: List<SysDictDataVo> = dictDataMapper.selectDictDataByType(dictType)
        val result = if (CollUtil.isNotEmpty(dictDatas)) dictDatas else emptyList()
        CacheUtils.put(CacheNames.SYS_DICT, dictType, result)
        return result
    }

    /**
     * 根据字典类型ID查询信息
     */
    override fun selectDictTypeById(dictId: Long): SysDictTypeVo? {
        return dictTypeMapper.selectVoById(dictId)
    }

    /**
     * 根据字典类型查询信息
     */
    override fun selectDictTypeByType(dictType: String): SysDictTypeVo? {
        val cached: SysDictTypeVo? = CacheUtils.get(CacheNames.SYS_DICT_TYPE, dictType)
        if (cached != null) {
            return cached
        }
        val vo: SysDictTypeVo? = dictTypeMapper.selectVoOne(KtQueryWrapper(SysDictType::class.java).eq(SysDictType::dictType, dictType))
        if (vo != null) {
            CacheUtils.put(CacheNames.SYS_DICT_TYPE, dictType, vo)
        }
        return vo
    }

    /**
     * 批量删除字典类型信息
     */
    override fun deleteDictTypeByIds(dictIds: List<Long>) {
        val list: MutableList<SysDictType> = dictTypeMapper.selectByIds(dictIds)
        list.forEach { x: SysDictType ->
            val assigned: Boolean = dictDataMapper.exists(KtQueryWrapper(SysDictData::class.java).eq(SysDictData::dictType, x.dictType))
            if (assigned) {
                throw ServiceException("{}已分配,不能删除", x.dictName)
            }
        }
        dictTypeMapper.deleteByIds(dictIds)
        list.forEach { x: SysDictType ->
            CacheUtils.evict(CacheNames.SYS_DICT, x.dictType)
            CacheUtils.evict(CacheNames.SYS_DICT_TYPE, x.dictType)
        }
    }

    /**
     * 重置字典缓存数据
     */
    override fun resetDictCache() {
        CacheUtils.clear(CacheNames.SYS_DICT)
        CacheUtils.clear(CacheNames.SYS_DICT_TYPE)
    }

    /**
     * 新增保存字典类型信息
     */
    override fun insertDictType(bo: SysDictTypeBo): List<SysDictDataVo> {
        val dict: SysDictType = objectMapper.convertValue(bo, SysDictType::class.java)
        val row: Int = dictTypeMapper.insert(dict)
        if (row > 0) {
            val result = emptyList<SysDictDataVo>()
            CacheUtils.put(CacheNames.SYS_DICT, dict.dictType, result)
            return result
        }
        throw ServiceException("操作失败")
    }

    /**
     * 修改保存字典类型信息
     */
    override fun updateDictType(bo: SysDictTypeBo): List<SysDictDataVo> {
        val dict: SysDictType = objectMapper.convertValue(bo, SysDictType::class.java)
        val oldDict: SysDictType = dictTypeMapper.selectById(dict.dictId)
        dictDataMapper.update(
            KtUpdateWrapper(SysDictData::class.java)
            .set(SysDictData::dictType, dict.dictType)
            .eq(SysDictData::dictType, oldDict.dictType))
        val row: Int = dictTypeMapper.updateById(dict)
        if (row > 0) {
            CacheUtils.evict(CacheNames.SYS_DICT, oldDict.dictType)
            CacheUtils.evict(CacheNames.SYS_DICT_TYPE, oldDict.dictType)
            val result = dictDataMapper.selectDictDataByType(dict.dictType)
            CacheUtils.put(CacheNames.SYS_DICT, dict.dictType, result)
            return result
        }
        throw ServiceException("操作失败")
    }

    /**
     * 校验字典类型称是否唯一
     */
    override fun checkDictTypeUnique(dictType: SysDictTypeBo): Boolean {
        val exist: Boolean = dictTypeMapper.exists(KtQueryWrapper(SysDictType::class.java)
            .eq(SysDictType::dictType, dictType.dictType)
            .ne(dictType.dictId != null, SysDictType::dictId, dictType.dictId))
        return !exist
    }

    /**
     * 根据字典类型和字典值获取字典标签
     */
    override fun getDictLabel(dictType: String, dictValue: String, separator: String): String {
        val datas = selectDictDataByType(dictType)
        if (CollUtil.isEmpty(datas)) {
            return ""
        }
        val map = datas.associate { (it.dictValue ?: "") to (it.dictLabel ?: "") }
        return if (dictValue.contains(separator)) {
            dictValue.split(separator).joinToString(separator) { map.getOrDefault(it, "") }
        } else {
            map.getOrDefault(dictValue, "")
        }
    }

    /**
     * 根据字典类型和字典标签获取字典值
     */
    override fun getDictValue(dictType: String, dictLabel: String, separator: String): String {
        val datas = selectDictDataByType(dictType)
        if (CollUtil.isEmpty(datas)) {
            return ""
        }
        val map = datas.associate { (it.dictLabel ?: "") to (it.dictValue ?: "") }
        return if (dictLabel.contains(separator)) {
            dictLabel.split(separator).joinToString(separator) { map.getOrDefault(it, "") }
        } else {
            map.getOrDefault(dictLabel, "")
        }
    }

    /**
     * 获取字典下所有的字典值与标签
     */
    override fun getAllDictByDictType(dictType: String): Map<String, String> {
        val list = selectDictDataByType(dictType)
        if (CollUtil.isEmpty(list)) {
            return emptyMap()
        }
        val map = LinkedHashMap<String, String>()
        for (vo in list) {
            map[vo.dictValue ?: ""] = vo.dictLabel ?: ""
        }
        return map
    }

    /**
     * 根据字典类型查询详细信息
     */
    override fun getDictType(dictType: String): DictTypeDTO? {
        val vo: SysDictTypeVo? = this.selectDictTypeByType(dictType)
        if (vo == null) {
            return null
        }
        return objectMapper.convertValue(vo, DictTypeDTO::class.java)
    }

    /**
     * 根据字典类型查询字典数据列表
     */
    override fun getDictData(dictType: String): List<DictDataDTO> {
        val list: List<SysDictDataVo> = this.selectDictDataByType(dictType)
        if (CollUtil.isEmpty(list)) {
            return ArrayList<DictDataDTO>()
        }
        return list.map { objectMapper.convertValue(it, DictDataDTO::class.java) }
    }
}
