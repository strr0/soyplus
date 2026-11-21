package com.soy.common.excel.handler

import cn.hutool.core.collection.CollUtil
import cn.hutool.core.util.ReflectUtil
import com.soy.common.excel.annotation.ExcelNotation
import com.soy.common.excel.annotation.ExcelRequired
import org.apache.fesod.sheet.annotation.ExcelProperty
import org.apache.fesod.sheet.metadata.data.DataFormatData
import org.apache.fesod.sheet.util.StyleUtil
import org.apache.fesod.sheet.write.handler.CellWriteHandler
import org.apache.fesod.sheet.write.handler.SheetWriteHandler
import org.apache.fesod.sheet.write.handler.context.CellWriteHandlerContext
import org.apache.fesod.sheet.write.metadata.style.WriteFont
import org.apache.poi.xssf.usermodel.XSSFClientAnchor
import org.apache.poi.xssf.usermodel.XSSFRichTextString
import java.lang.reflect.Field

/**
 * 批注、必填（对齐 RuoYi DataWriteHandler，反射读取改用 hutool ReflectUtil）。
 */
class DataWriteHandler(clazz: Class<*>) : SheetWriteHandler, CellWriteHandler {

    private val notationMap: Map<String, String> = getNotationMap(clazz)
    private val headColumnMap: Map<String, Short> = getRequiredMap(clazz)

    override fun afterCellDispose(context: CellWriteHandlerContext) {
        if (CollUtil.isEmpty(notationMap) && CollUtil.isEmpty(headColumnMap)) {
            return
        }
        val cellData = context.firstCellData ?: return
        val writeCellStyle = cellData.orCreateStyle

        if (context.head) {
            val dataFormatData = DataFormatData()
            // 单元格设置为文本格式
            dataFormatData.index = 49.toShort()
            writeCellStyle.dataFormatData = dataFormatData
            val cell = context.cell
            val writeSheetHolder = context.writeSheetHolder
            val sheet = writeSheetHolder.sheet
            val workbook = sheet.workbook
            val drawing = sheet.createDrawingPatriarch()
            val headWriteFont = WriteFont()
            headWriteFont.bold = true
            if (CollUtil.isNotEmpty(headColumnMap) && headColumnMap.containsKey(cell.stringCellValue)) {
                headWriteFont.color = headColumnMap[cell.stringCellValue]
            }
            writeCellStyle.writeFont = headWriteFont
            val cellStyle = StyleUtil.buildCellStyle(workbook, null, writeCellStyle)
            cell.cellStyle = cellStyle

            if (CollUtil.isNotEmpty(notationMap) && notationMap.containsKey(cell.stringCellValue)) {
                val notationContext = notationMap[cell.stringCellValue]
                val comment = drawing.createCellComment(
                    XSSFClientAnchor(0, 0, 0, 0, cell.columnIndex, 0, 5, 5)
                )
                comment.string = XSSFRichTextString(notationContext)
                cell.cellComment = comment
            }
        }
    }

    companion object {
        private fun getRequiredMap(clazz: Class<*>): Map<String, Short> {
            val requiredMap = HashMap<String, Short>()
            val fields: Array<Field> = ReflectUtil.getFields(clazz)
            for (field in fields) {
                if (!field.isAnnotationPresent(ExcelRequired::class.java)) {
                    continue
                }
                val excelRequired = field.getAnnotation(ExcelRequired::class.java)
                val excelProperty = field.getAnnotation(ExcelProperty::class.java)
                if (excelProperty == null || excelProperty.value.isEmpty()) {
                    continue
                }
                requiredMap[excelProperty.value[0]] = excelRequired.fontColor.index
            }
            return requiredMap
        }

        private fun getNotationMap(clazz: Class<*>): Map<String, String> {
            val notationMap = HashMap<String, String>()
            val fields: Array<Field> = ReflectUtil.getFields(clazz)
            for (field in fields) {
                if (!field.isAnnotationPresent(ExcelNotation::class.java)) {
                    continue
                }
                val excelNotation = field.getAnnotation(ExcelNotation::class.java)
                val excelProperty = field.getAnnotation(ExcelProperty::class.java)
                if (excelProperty == null || excelProperty.value.isEmpty()) {
                    continue
                }
                notationMap[excelProperty.value[0]] = excelNotation.value
            }
            return notationMap
        }
    }
}