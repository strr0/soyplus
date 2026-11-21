package com.soy.common.excel.core

import cn.hutool.core.collection.CollUtil
import cn.hutool.core.util.ReflectUtil
import cn.hutool.core.util.StrUtil
import com.soy.common.excel.annotation.CellMerge
import org.apache.fesod.sheet.annotation.ExcelIgnore
import org.apache.fesod.sheet.annotation.ExcelIgnoreUnannotated
import org.apache.fesod.sheet.annotation.ExcelProperty
import org.apache.poi.ss.util.CellRangeAddress
import java.lang.reflect.Field

/**
 * 单元格合并处理器（对齐 RuoYi CellMergeHandler，反射读取改用 hutool ReflectUtil）。
 */
class CellMergeHandler private constructor(
    private val hasTitle: Boolean,
    startRowIndex: Int,
) {
    private var rowIndex: Int = startRowIndex

    /**
     * 计算需要合并的单元格区域。
     */
    fun handle(rows: List<*>): List<CellRangeAddress> {
        if (CollUtil.isEmpty(rows)) {
            return emptyList()
        }
        val mergeFields = getFieldColumnIndexMap(rows.first()!!::class.java)
        if (CollUtil.isEmpty(mergeFields)) {
            return emptyList()
        }
        val result = ArrayList<CellRangeAddress>()
        val rowRepeatCellMap = HashMap<Field, RepeatCell>()
        for ((field, itemValue) in mergeFields) {
            val colNum = itemValue.colIndex
            val cellMerge = itemValue.cellMerge
            for (i in rows.indices) {
                val currentRowObj = rows[i]!!
                val currentRowObjFieldVal = ReflectUtil.getFieldValue(currentRowObj, field.name)
                // 空值视为合并中断，需要先收口上一段合并区间
                if (isBlankCell(currentRowObjFieldVal)) {
                    appendMergeResult(result, rowRepeatCellMap[field], i - 1, colNum)
                    rowRepeatCellMap.remove(field)
                    continue
                }
                if (!rowRepeatCellMap.containsKey(field)) {
                    rowRepeatCellMap[field] = RepeatCell(currentRowObjFieldVal, i)
                    continue
                }
                val repeatCell = rowRepeatCellMap[field]!!
                val cellValue = repeatCell.value
                val merge = isMerge(currentRowObj, rows[i - 1]!!, cellMerge)
                if (currentRowObjFieldVal != cellValue || !merge) {
                    appendMergeResult(result, repeatCell, i - 1, colNum)
                    rowRepeatCellMap[field] = RepeatCell(currentRowObjFieldVal, i)
                }
            }
            appendMergeResult(result, rowRepeatCellMap[field], rows.size - 1, colNum)
            rowRepeatCellMap.remove(field)
        }
        return result
    }

    private fun getFieldColumnIndexMap(clazz: Class<*>): Map<Field, FieldColumnIndex> {
        val annotationPresent = clazz.isAnnotationPresent(ExcelIgnoreUnannotated::class.java)
        val fields = ReflectUtil.getFields(clazz).filter { field ->
            when {
                field.name == "serialVersionUID" -> false
                field.isAnnotationPresent(ExcelIgnore::class.java) -> false
                else -> !annotationPresent || field.isAnnotationPresent(ExcelProperty::class.java)
            }
        }
        val mergeFields = HashMap<Field, FieldColumnIndex>()
        for (i in fields.indices) {
            val field = fields[i]
            if (!field.isAnnotationPresent(CellMerge::class.java)) {
                continue
            }
            val cm = field.getAnnotation(CellMerge::class.java)
            val property = field.getAnnotation(ExcelProperty::class.java)
            var index = cm.index
            if (index == -1) {
                index = if (property != null && property.index != -1) property.index else i
            }
            mergeFields[field] = FieldColumnIndex(index, cm)
            if (hasTitle && property != null && property.value.isNotEmpty()) {
                rowIndex = maxOf(rowIndex, property.value.size)
            }
        }
        return mergeFields
    }

    private fun isMerge(currentRow: Any, preRow: Any, cellMerge: CellMerge): Boolean {
        val mergeBy = cellMerge.mergeBy
        if (StrUtil.isAllNotBlank(*mergeBy)) {
            for (fieldName in mergeBy) {
                val valCurrent = ReflectUtil.getFieldValue(currentRow, fieldName)
                val valPre = ReflectUtil.getFieldValue(preRow, fieldName)
                if (valPre != valCurrent) {
                    return false
                }
            }
        }
        return true
    }

    private fun isBlankCell(value: Any?): Boolean = value == null || StrUtil.isBlankIfStr(value)

    private fun appendMergeResult(result: MutableList<CellRangeAddress>, repeatCell: RepeatCell?, endIndex: Int, colNum: Int) {
        if (repeatCell == null || endIndex <= repeatCell.current) {
            return
        }
        result.add(CellRangeAddress(repeatCell.current + rowIndex, endIndex + rowIndex, colNum, colNum))
    }

    private data class RepeatCell(val value: Any?, val current: Int)

    private data class FieldColumnIndex(val colIndex: Int, val cellMerge: CellMerge)

    companion object {
        @JvmStatic
        fun of(hasTitle: Boolean, rowIndex: Int): CellMergeHandler =
            CellMergeHandler(hasTitle, if (hasTitle) rowIndex else 0)

        @JvmStatic
        fun of(hasTitle: Boolean): CellMergeHandler =
            CellMergeHandler(hasTitle, if (hasTitle) 1 else 0)

        @JvmStatic
        fun of(): CellMergeHandler = CellMergeHandler(false, 0)
    }
}