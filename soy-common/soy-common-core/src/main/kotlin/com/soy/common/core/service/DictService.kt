package com.soy.common.core.service

import com.soy.common.core.domain.dto.DictDataDTO
import com.soy.common.core.domain.dto.DictTypeDTO

/**
 * 通用 字典服务
 */
interface DictService {

    /**
     * 根据字典类型和字典值获取字典标签
     */
    fun getDictLabel(dictType: String, dictValue: String): String {
        return getDictLabel(dictType, dictValue, SEPARATOR)
    }

    /**
     * 根据字典类型和字典标签获取字典值
     */
    fun getDictValue(dictType: String, dictLabel: String): String {
        return getDictValue(dictType, dictLabel, SEPARATOR)
    }

    /**
     * 根据字典类型和字典值获取字典标签
     */
    fun getDictLabel(dictType: String, dictValue: String, separator: String): String

    /**
     * 根据字典类型和字典标签获取字典值
     */
    fun getDictValue(dictType: String, dictLabel: String, separator: String): String

    /**
     * 获取字典下所有的字典值与标签
     */
    fun getAllDictByDictType(dictType: String): Map<String, String>

    /**
     * 根据字典类型查询详细信息
     */
    fun getDictType(dictType: String): DictTypeDTO?

    /**
     * 根据字典类型查询字典数据列表
     */
    fun getDictData(dictType: String): List<DictDataDTO>

    companion object {
        const val SEPARATOR = ","
    }
}