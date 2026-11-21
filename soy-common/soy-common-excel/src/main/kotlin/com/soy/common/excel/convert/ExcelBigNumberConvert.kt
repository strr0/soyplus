package com.soy.common.excel.convert

import cn.hutool.core.convert.Convert
import org.apache.fesod.sheet.converters.Converter
import org.apache.fesod.sheet.enums.CellDataTypeEnum
import org.apache.fesod.sheet.metadata.GlobalConfiguration
import org.apache.fesod.sheet.metadata.data.ReadCellData
import org.apache.fesod.sheet.metadata.data.WriteCellData
import org.apache.fesod.sheet.metadata.property.ExcelContentProperty
import java.math.BigDecimal

/**
 * 大数值转换：Excel 数值长度为 15 位，大于 15 位的数值转换为字符串（对齐 RuoYi ExcelBigNumberConvert）。
 */
class ExcelBigNumberConvert : Converter<Long> {

    override fun supportJavaTypeKey(): Class<Long> = Long::class.javaObjectType

    override fun supportExcelTypeKey(): CellDataTypeEnum? = null

    override fun convertToJavaData(
        cellData: ReadCellData<*>,
        contentProperty: ExcelContentProperty,
        globalConfiguration: GlobalConfiguration,
    ): Long? = Convert.toLong(cellData.stringValue)

    override fun convertToExcelData(
        value: Long?,
        contentProperty: ExcelContentProperty,
        globalConfiguration: GlobalConfiguration,
    ): WriteCellData<*> {
        if (value == null) {
            return WriteCellData<Any>("")
        }
        val str = Convert.toStr(value)
        if (str.length > 15) {
            return WriteCellData<Any>(str)
        }
        val cellData = WriteCellData<Any>(BigDecimal(value))
        cellData.type = CellDataTypeEnum.NUMBER
        return cellData
    }
}