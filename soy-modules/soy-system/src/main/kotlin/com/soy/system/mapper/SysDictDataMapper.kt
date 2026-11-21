package com.soy.system.mapper

import com.baomidou.mybatisplus.extension.kotlin.KtQueryWrapper
import com.soy.common.mybatis.core.mapper.BaseMapperPlus
import com.soy.system.domain.SysDictData
import com.soy.system.domain.vo.SysDictDataVo
import org.apache.ibatis.annotations.Mapper

/**
 * 字典表 数据层
 */
@Mapper
interface SysDictDataMapper : BaseMapperPlus<SysDictData, SysDictDataVo> {
    /**
     * 根据字典类型查询字典数据列表
     */
    fun selectDictDataByType(dictType: String): List<SysDictDataVo> =
        selectVoList(
            KtQueryWrapper(SysDictData()).eq(SysDictData::dictType, dictType).orderByAsc(SysDictData::dictSort),
        )
}