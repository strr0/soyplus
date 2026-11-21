package com.soy.common.excel.convert

import cn.hutool.core.annotation.AnnotationUtil
import cn.hutool.core.convert.Convert
import cn.hutool.core.util.ReflectUtil
import com.soy.common.excel.annotation.ExcelEnumFormat
import org.apache.fesod.sheet.converters.Converter
import org.apache.fesod.sheet.enums.CellDataTypeEnum
import org.apache.fesod.sheet.metadata.GlobalConfiguration
import org.apache.fesod.sheet.metadata.data.ReadCellData
import org.apache.fesod.sheet.metadata.data.WriteCellData
import org.apache.fesod.sheet.metadata.property.ExcelContentProperty
import java.lang.reflect.Field
import java.util.concurrent.ConcurrentHashMap

/**
 * 枚举格式化转换处理（对齐 RuoYi ExcelEnumConvert，反射读取改用 hutool ReflectUtil）。
 */
class ExcelEnumConvert : Converter<Any> {

    override fun supportJavaTypeKey(): Class<Any> = Any::class.java

    override fun supportExcelTypeKey(): CellDataTypeEnum? = null

    override fun convertToJavaData(
        cellData: ReadCellData<*>,
        contentProperty: ExcelContentProperty,
        globalConfiguration: GlobalConfiguration,
    ): Any? {
        cellData.checkEmpty()
        // Excel 中填入的是枚举中指定的描述
        val textValue: Any? = when (cellData.type) {
            CellDataTypeEnum.STRING, CellDataTypeEnum.DIRECT_STRING, CellDataTypeEnum.RICH_TEXT_STRING -> cellData.stringValue
            CellDataTypeEnum.NUMBER -> cellData.numberValue
            CellDataTypeEnum.BOOLEAN -> cellData.booleanValue
            else -> throw IllegalArgumentException("单元格类型异常!")
        }
        if (textValue == null) {
            return null
        }
        val enumCodeToTextMap = beforeConvert(contentProperty)
        // 从 Java 输出至 Excel 是 code 转 text，从 Excel 转 Java 应将 text 与 code 对调
        val enumTextToCodeMap = ENUM_REVERSE_MAP_CACHE.computeIfAbsent(contentProperty.field) {
            val reverseMap = HashMap<String, Any>()
            enumCodeToTextMap.forEach { (key, value) ->
                val oldValue = reverseMap.put(value, key)
                if (oldValue != null) {
                    throw IllegalArgumentException("枚举导入文本值重复: $value")
                }
            }
            reverseMap
        }
        val codeValue = enumTextToCodeMap[Convert.toStr(textValue)]
            ?: throw IllegalArgumentException("枚举值不匹配: $textValue，允许值: ${enumTextToCodeMap.keys}")
        return Convert.convert(contentProperty.field.type, codeValue)
    }

    override fun convertToExcelData(
        value: Any?,
        contentProperty: ExcelContentProperty,
        globalConfiguration: GlobalConfiguration,
    ): WriteCellData<String> {
        if (value == null) {
            return WriteCellData("")
        }
        val enumValueMap = beforeConvert(contentProperty)
        val text = Convert.toStr(enumValueMap[value], "")
        return WriteCellData(text)
    }

    private fun beforeConvert(contentProperty: ExcelContentProperty): Map<Any, String> =
        ENUM_MAP_CACHE.computeIfAbsent(contentProperty.field) { field ->
            val anno = getAnnotation(field)
            val enumValueMap = HashMap<Any, String>()
            for (enumConstant in anno.enumClass.java.enumConstants!!) {
                val codeValue = ReflectUtil.getFieldValue(enumConstant, anno.codeField)
                val textValue = ReflectUtil.getFieldValue(enumConstant, anno.textField)
                if (codeValue == null || textValue == null) {
                    throw IllegalArgumentException("枚举字段 code/text 不能为空: ${enumConstant.name}")
                }
                enumValueMap[codeValue] = textValue.toString()
            }
            enumValueMap
        }

    private fun getAnnotation(field: Field): ExcelEnumFormat =
        AnnotationUtil.getAnnotation(field, ExcelEnumFormat::class.java)

    companion object {
        private val ENUM_MAP_CACHE = ConcurrentHashMap<Field, Map<Any, String>>()
        private val ENUM_REVERSE_MAP_CACHE = ConcurrentHashMap<Field, Map<String, Any>>()
    }
}