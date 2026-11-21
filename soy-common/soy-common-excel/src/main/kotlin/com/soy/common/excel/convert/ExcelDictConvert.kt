package com.soy.common.excel.convert

import cn.hutool.core.annotation.AnnotationUtil
import cn.hutool.core.convert.Convert
import cn.hutool.core.util.StrUtil
import com.soy.common.core.service.DictService
import com.soy.common.core.utils.StringUtils
import com.soy.common.excel.annotation.ExcelDictFormat
import io.quarkus.arc.Arc
import org.apache.fesod.sheet.converters.Converter
import org.apache.fesod.sheet.enums.CellDataTypeEnum
import org.apache.fesod.sheet.metadata.GlobalConfiguration
import org.apache.fesod.sheet.metadata.data.ReadCellData
import org.apache.fesod.sheet.metadata.data.WriteCellData
import org.apache.fesod.sheet.metadata.property.ExcelContentProperty
import java.lang.reflect.Field
import java.util.regex.Pattern

/**
 * 字典格式化转换处理（对齐 RuoYi ExcelDictConvert，字典服务经 Arc 容器获取）。
 */
class ExcelDictConvert : Converter<Any> {

    private var dictService: DictService? = null

    override fun supportJavaTypeKey(): Class<Any> = Any::class.java

    override fun supportExcelTypeKey(): CellDataTypeEnum? = null

    override fun convertToJavaData(
        cellData: ReadCellData<*>,
        contentProperty: ExcelContentProperty,
        globalConfiguration: GlobalConfiguration,
    ): Any? {
        val anno = getAnnotation(contentProperty.field)
        val type = anno.dictType
        val label = cellData.stringValue
        val value = if (StringUtils.isBlank(type)) {
            reverseByExp(label, anno.readConverterExp, anno.separator)
        } else {
            getDictService().getDictValue(type, label, anno.separator)
        }
        return Convert.convert(contentProperty.field.type, value)
    }

    override fun convertToExcelData(
        value: Any?,
        contentProperty: ExcelContentProperty,
        globalConfiguration: GlobalConfiguration,
    ): WriteCellData<String> {
        if (value == null) {
            return WriteCellData("")
        }
        val anno = getAnnotation(contentProperty.field)
        val type = anno.dictType
        val valueStr = Convert.toStr(value)
        val label = if (StringUtils.isBlank(type)) {
            convertByExp(valueStr, anno.readConverterExp, anno.separator)
        } else {
            getDictService().getDictLabel(type, valueStr, anno.separator)
        }
        return WriteCellData(label)
    }

    private fun getAnnotation(field: Field): ExcelDictFormat =
        AnnotationUtil.getAnnotation(field, ExcelDictFormat::class.java)

    private fun getDictService(): DictService {
        if (dictService == null) {
            dictService = Arc.container().instance(DictService::class.java).get()
        }
        return dictService!!
    }

    companion object {
        /** 解析导出值 0=男,1=女,2=未知。 */
        private fun convertByExp(propertyValue: String, converterExp: String, separator: String): String {
            val propertyString = StringBuilder()
            val convertSource = parseConverterExp(converterExp)
            for ((key, value) in convertSource) {
                if (StrUtil.contains(propertyValue, separator)) {
                    for (v in splitPropertyValue(propertyValue, separator)) {
                        if (key == v) {
                            propertyString.append(value).append(separator)
                            break
                        }
                    }
                } else {
                    if (key == propertyValue) {
                        return value
                    }
                }
            }
            return StrUtil.removeSuffix(propertyString.toString(), separator)
        }

        /** 反向解析值 男=0,女=1,未知=2。 */
        private fun reverseByExp(propertyValue: String, converterExp: String, separator: String): String {
            val propertyString = StringBuilder()
            val convertSource = parseConverterExp(converterExp)
            for ((key, value) in convertSource) {
                if (StrUtil.contains(propertyValue, separator)) {
                    for (v in splitPropertyValue(propertyValue, separator)) {
                        if (value == v) {
                            propertyString.append(key).append(separator)
                            break
                        }
                    }
                } else {
                    if (value == propertyValue) {
                        return key
                    }
                }
            }
            return StrUtil.removeSuffix(propertyString.toString(), separator)
        }

        /** 解析转换表达式。 */
        private fun parseConverterExp(converterExp: String): Map<String, String> {
            val result = LinkedHashMap<String, String>()
            if (StringUtils.isBlank(converterExp)) {
                return result
            }
            for (item in converterExp.split(StringUtils.SEPARATOR)) {
                val itemArray = item.split("=", limit = 2)
                if (itemArray.size != 2) {
                    throw IllegalArgumentException("Excel转换表达式格式错误: $item")
                }
                result[itemArray[0]] = itemArray[1]
            }
            return result
        }

        /** 按分隔符拆分多值字段。 */
        private fun splitPropertyValue(propertyValue: String, separator: String): List<String> =
            propertyValue.split(Regex(Pattern.quote(separator)))
    }
}