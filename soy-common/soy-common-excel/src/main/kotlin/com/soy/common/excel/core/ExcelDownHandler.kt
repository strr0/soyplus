package com.soy.common.excel.core

import cn.hutool.core.collection.CollUtil
import cn.hutool.core.convert.Convert
import cn.hutool.core.util.ArrayUtil
import cn.hutool.core.util.EnumUtil
import cn.hutool.core.util.ObjectUtil
import cn.hutool.core.util.StrUtil
import com.soy.common.core.exception.ServiceException
import com.soy.common.core.service.DictService
import com.soy.common.core.utils.StringUtils
import com.soy.common.excel.annotation.ExcelDictFormat
import com.soy.common.excel.annotation.ExcelDynamicOptions
import com.soy.common.excel.annotation.ExcelEnumFormat
import io.quarkus.arc.Arc
import org.apache.fesod.sheet.util.ClassUtils
import org.apache.fesod.sheet.write.handler.SheetWriteHandler
import org.apache.fesod.sheet.write.metadata.holder.WriteSheetHolder
import org.apache.fesod.sheet.write.metadata.holder.WriteWorkbookHolder
import org.apache.poi.ss.usermodel.DataValidation
import org.apache.poi.ss.usermodel.DataValidationConstraint
import org.apache.poi.ss.usermodel.DataValidationHelper
import org.apache.poi.ss.usermodel.Name
import org.apache.poi.ss.usermodel.Row
import org.apache.poi.ss.usermodel.Sheet
import org.apache.poi.ss.usermodel.Workbook
import org.apache.poi.ss.util.CellRangeAddressList
import org.apache.poi.ss.util.CellReference
import org.apache.poi.ss.util.WorkbookUtil
import org.apache.poi.xssf.usermodel.XSSFDataValidation

/**
 * Excel 表格下拉选操作（对齐 RuoYi ExcelDownHandler，字典服务/动态提供者经 Arc 容器获取）。
 * 考虑到下拉选过多可能导致 Excel 打开缓慢的问题，只校验前 1000 行。
 */
class ExcelDownHandler(options: List<DropDownOptions>) : SheetWriteHandler {

    private val dropDownOptions: List<DropDownOptions> = options
    private var dictService: DictService? = null
    private var currentOptionsColumnIndex: Int = 0
    private var currentLinkedOptionsSheetIndex: Int = 0

    override fun afterSheetCreate(writeWorkbookHolder: WriteWorkbookHolder, writeSheetHolder: WriteSheetHolder) {
        val sheet = writeSheetHolder.sheet
        val helper = sheet.dataValidationHelper
        val workbook = writeWorkbookHolder.workbook
        val fieldCache = ClassUtils.declaredFields(writeWorkbookHolder.clazz, writeWorkbookHolder)
        for ((index, wrapper) in fieldCache.sortedFieldMap) {
            val field = wrapper.field
            var options: List<String> = ArrayList()
            if (field.isAnnotationPresent(ExcelDictFormat::class.java)) {
                val format = field.getDeclaredAnnotation(ExcelDictFormat::class.java)
                val dictType = format.dictType
                val converterExp = format.readConverterExp
                if (StringUtils.isNotBlank(dictType)) {
                    val values = getDictService().getAllDictByDictType(dictType).values
                    options = ArrayList(values)
                } else if (StringUtils.isNotBlank(converterExp)) {
                    val strList = StrUtil.split(converterExp, StringUtils.SEPARATOR)
                    options = strList.map { s ->
                        val itemArray = s.split("=", limit = 2)
                        if (itemArray.size != 2) {
                            throw ServiceException("Excel转换表达式格式错误: {}", s)
                        }
                        itemArray[1]
                    }
                }
            } else if (field.isAnnotationPresent(ExcelEnumFormat::class.java)) {
                val format = field.getDeclaredAnnotation(ExcelEnumFormat::class.java)
                val values = EnumUtil.getFieldValues(format.enumClass.java, format.textField)
                options = values.map { Convert.toStr(it) }
            } else if (field.isAnnotationPresent(ExcelDynamicOptions::class.java)) {
                val dynamicOptions = field.getDeclaredAnnotation(ExcelDynamicOptions::class.java)
                val provider = Arc.container().instance(dynamicOptions.providerClass.java).get()
                    ?: error("Excel options provider not found: ${dynamicOptions.providerClass.java.name}")
                val providerOptions = provider.getOptions()
                if (CollUtil.isNotEmpty(providerOptions)) {
                    options = ArrayList(providerOptions)
                }
            }
            if (ObjectUtil.isNotEmpty(options)) {
                val totalCharacter = options.sumOf { it.length } + options.size
                if (options.size > 20 || totalCharacter > 255) {
                    dropDownWithSheet(helper, workbook, sheet, index, options)
                } else {
                    dropDownWithSimple(helper, sheet, index, options)
                }
            }
        }
        if (CollUtil.isEmpty(dropDownOptions)) {
            return
        }
        dropDownOptions.forEach { everyOptions ->
            if (CollUtil.isNotEmpty(everyOptions.nextOptions)) {
                dropDownLinkedOptions(helper, workbook, sheet, everyOptions)
            } else if (CollUtil.isNotEmpty(everyOptions.options) && everyOptions.options.size > 10) {
                dropDownWithSheet(helper, workbook, sheet, everyOptions.index, everyOptions.options)
            } else {
                dropDownWithSimple(helper, sheet, everyOptions.index, everyOptions.options)
            }
        }
    }

    private fun dropDownWithSimple(helper: DataValidationHelper, sheet: Sheet, celIndex: Int, value: List<String>) {
        if (ObjectUtil.isEmpty(value)) {
            return
        }
        markOptionsToSheet(helper, sheet, celIndex, helper.createExplicitListConstraint(ArrayUtil.toArray(value, String::class.java)))
    }

    private fun dropDownLinkedOptions(helper: DataValidationHelper, workbook: Workbook, sheet: Sheet, options: DropDownOptions) {
        val linkedOptionsSheetName = String.format("%s_%d", LINKED_OPTIONS_SHEET_NAME, currentLinkedOptionsSheetIndex)
        val linkedOptionsDataSheet = workbook.createSheet(WorkbookUtil.createSafeSheetName(linkedOptionsSheetName))
        workbook.setSheetHidden(workbook.getSheetIndex(linkedOptionsDataSheet), true)
        val firstOptions = options.options
        if (CollUtil.isEmpty(firstOptions)) {
            return
        }
        validateLinkedOptionNames(firstOptions)
        val secoundOptionsMap = HashMap<String, MutableList<String>>()
        options.nextOptions.forEach { (k, v) -> secoundOptionsMap[k] = ArrayList(v) }

        val columnNames = ArrayList<String>()
        val firstRow = linkedOptionsDataSheet.createRow(0)
        for (columnIndex in firstOptions.indices) {
            val columnName = firstOptions[columnIndex]
            firstRow.createCell(columnIndex).setCellValue(columnName)
            columnNames.add(columnName)
        }

        val name = workbook.createName()
        name.nameName = linkedOptionsSheetName
        val firstOptionsFunction = String.format(
            "%s!${'$'}%s${'$'}1:${'$'}%s${'$'}1",
            linkedOptionsSheetName, getExcelColumnName(0), getExcelColumnName(firstOptions.size - 1)
        )
        name.refersToFormula = firstOptionsFunction
        markOptionsToSheet(helper, sheet, options.index, helper.createFormulaListConstraint(linkedOptionsSheetName))

        for (columIndex in columnNames.indices) {
            val firstOptionsColumnName = getExcelColumnName(columIndex)
            val thisFirstOptionsValue = columnNames[columIndex]
            val sonName = workbook.createName()
            sonName.nameName = thisFirstOptionsValue
            val sonFunction = String.format(
                "%s!${'$'}%s${'$'}2:${'$'}%s${'$'}%d",
                linkedOptionsSheetName, firstOptionsColumnName, firstOptionsColumnName,
                maxOf((secoundOptionsMap[thisFirstOptionsValue] ?: ArrayList()).size, 1) + 1
            )
            sonName.refersToFormula = sonFunction
            val mainSheetFirstOptionsColumnName = getExcelColumnName(options.index)
            for (i in FIRST_DATA_ROW_INDEX..LAST_DATA_ROW_INDEX) {
                val secondOptionsFunction = String.format("=INDIRECT(%s%d)", mainSheetFirstOptionsColumnName, i + 1)
                markLinkedOptionsToSheet(helper, sheet, i, options.nextIndex, helper.createFormulaListConstraint(secondOptionsFunction))
            }
        }

        val columnValueMap = HashMap<Int, List<String>>()
        var currentRow = 1
        while (currentRow >= 0) {
            var flag = false
            val rowData = ArrayList<String>()
            for (columnName in columnNames) {
                val data = secoundOptionsMap[columnName]
                if (CollUtil.isEmpty(data)) {
                    rowData.add(" ")
                    continue
                }
                val str = data!!.first()
                rowData.add(str)
                data.removeFirst()
                flag = true
            }
            columnValueMap[currentRow] = rowData
            currentRow = if (flag) currentRow + 1 else -1
        }

        columnValueMap.forEach { (rowIndex, rowValues) ->
            val row = linkedOptionsDataSheet.createRow(rowIndex)
            for (columnIndex in rowValues.indices) {
                val rowValue = rowValues[columnIndex]
                if (StrUtil.isNotBlank(rowValue)) {
                    row.createCell(columnIndex).setCellValue(rowValue)
                }
            }
        }
        currentLinkedOptionsSheetIndex++
    }

    private fun validateLinkedOptionNames(firstOptions: List<String>) {
        val names = HashSet<String>()
        for (firstOption in firstOptions) {
            DropDownOptions.validateOptionValue(firstOption)
            if (!names.add(firstOption)) {
                throw ServiceException("级联下拉一级选项重复：$firstOption")
            }
        }
    }

    private fun dropDownWithSheet(helper: DataValidationHelper, workbook: Workbook, sheet: Sheet, celIndex: Int, value: List<String>) {
        val tmpOptionsSheetName = OPTIONS_SHEET_NAME + "_" + currentOptionsColumnIndex
        val safeName = WorkbookUtil.createSafeSheetName(tmpOptionsSheetName)
        val simpleDataSheet = workbook.getSheet(safeName) ?: workbook.createSheet(safeName)
        workbook.setSheetHidden(workbook.getSheetIndex(simpleDataSheet), true)
        for (i in value.indices) {
            val row = simpleDataSheet.getRow(i) ?: simpleDataSheet.createRow(i)
            val cell = row.getCell(0) ?: row.createCell(0)
            cell.setCellValue(value[i])
        }
        val name = workbook.createName()
        val nameName = String.format("%s_%d", tmpOptionsSheetName, celIndex)
        name.nameName = nameName
        val function = String.format(
            "%s!${'$'}%s${'$'}1:${'$'}%s${'$'}%d",
            tmpOptionsSheetName, getExcelColumnName(0), getExcelColumnName(0), value.size
        )
        name.refersToFormula = function
        markOptionsToSheet(helper, sheet, celIndex, helper.createFormulaListConstraint(nameName))
        currentOptionsColumnIndex++
    }

    private fun markOptionsToSheet(helper: DataValidationHelper, sheet: Sheet, celIndex: Int, constraint: DataValidationConstraint) {
        val addressList = CellRangeAddressList(FIRST_DATA_ROW_INDEX, LAST_DATA_ROW_INDEX, celIndex, celIndex)
        markDataValidationToSheet(helper, sheet, constraint, addressList)
    }

    private fun markLinkedOptionsToSheet(helper: DataValidationHelper, sheet: Sheet, rowIndex: Int, celIndex: Int, constraint: DataValidationConstraint) {
        val addressList = CellRangeAddressList(rowIndex, rowIndex, celIndex, celIndex)
        markDataValidationToSheet(helper, sheet, constraint, addressList)
    }

    private fun markDataValidationToSheet(helper: DataValidationHelper, sheet: Sheet, constraint: DataValidationConstraint, addressList: CellRangeAddressList) {
        val dataValidation = helper.createValidation(constraint, addressList)
        if (dataValidation is XSSFDataValidation) {
            dataValidation.setSuppressDropDownArrow(true)
            dataValidation.errorStyle = DataValidation.ErrorStyle.STOP
            dataValidation.createErrorBox("提示", "此值与单元格定义数据不一致")
            dataValidation.setShowErrorBox(true)
            dataValidation.createPromptBox("填写说明：", "填写内容只能为下拉中数据，其他数据将导致导入失败")
            dataValidation.setShowPromptBox(true)
        } else {
            dataValidation.setSuppressDropDownArrow(false)
        }
        sheet.addValidationData(dataValidation)
    }

    private fun getExcelColumnName(columnIndex: Int): String = CellReference.convertNumToColString(columnIndex)

    private fun getDictService(): DictService {
        if (dictService == null) {
            dictService = Arc.container().instance(DictService::class.java).get()
        }
        return dictService!!
    }

    companion object {
        private const val FIRST_DATA_ROW_INDEX = 1
        private const val LAST_DATA_ROW_INDEX = 1000
        private const val OPTIONS_SHEET_NAME = "options"
        private const val LINKED_OPTIONS_SHEET_NAME = "linkedOptions"
    }
}