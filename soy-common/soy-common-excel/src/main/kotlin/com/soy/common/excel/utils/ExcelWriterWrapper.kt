package com.soy.common.excel.utils

import org.apache.fesod.sheet.ExcelWriter
import org.apache.fesod.sheet.FesodSheet
import org.apache.fesod.sheet.context.WriteContext
import org.apache.fesod.sheet.write.builder.ExcelWriterSheetBuilder
import org.apache.fesod.sheet.write.builder.ExcelWriterTableBuilder
import org.apache.fesod.sheet.write.metadata.WriteSheet
import org.apache.fesod.sheet.write.metadata.WriteTable
import org.apache.fesod.sheet.write.metadata.fill.FillConfig
import java.util.function.Supplier

/**
 * ExcelWriter 写出包装器（对齐 RuoYi ExcelWriterWrapper）。
 * 提供与 ExcelWriter 一一对应的写出方法，避免直接暴露 ExcelWriter 导致的不可控问题（如提前关闭 IO 流）。
 */
class ExcelWriterWrapper<T>(val excelWriter: ExcelWriter) {

    fun write(data: Collection<T>, writeSheet: WriteSheet) {
        excelWriter.write(data, writeSheet)
    }

    fun write(supplier: Supplier<Collection<T>>, writeSheet: WriteSheet) {
        excelWriter.write(supplier.get(), writeSheet)
    }

    fun write(data: Collection<T>, writeSheet: WriteSheet, writeTable: WriteTable) {
        excelWriter.write(data, writeSheet, writeTable)
    }

    fun write(supplier: Supplier<Collection<T>>, writeSheet: WriteSheet, writeTable: WriteTable) {
        excelWriter.write(supplier.get(), writeSheet, writeTable)
    }

    fun fill(data: Any, writeSheet: WriteSheet) {
        excelWriter.fill(data, writeSheet)
    }

    fun fill(data: Any, fillConfig: FillConfig, writeSheet: WriteSheet) {
        excelWriter.fill(data, fillConfig, writeSheet)
    }

    fun fill(supplier: Supplier<Any>, writeSheet: WriteSheet) {
        excelWriter.fill(supplier, writeSheet)
    }

    fun fill(supplier: Supplier<Any>, fillConfig: FillConfig, writeSheet: WriteSheet) {
        excelWriter.fill(supplier, fillConfig, writeSheet)
    }

    fun writeContext(): WriteContext = excelWriter.writeContext()

    companion object {
        @JvmStatic
        fun <T> of(excelWriter: ExcelWriter): ExcelWriterWrapper<T> = ExcelWriterWrapper(excelWriter)

        @JvmStatic
        fun buildSheet(sheetNo: Int?, sheetName: String?): WriteSheet = sheetBuilder(sheetNo, sheetName).build()

        @JvmStatic
        fun buildSheet(sheetNo: Int?): WriteSheet = sheetBuilder(sheetNo).build()

        @JvmStatic
        fun buildSheet(sheetName: String?): WriteSheet = sheetBuilder(sheetName).build()

        @JvmStatic
        fun buildSheet(): WriteSheet = sheetBuilder().build()

        @JvmStatic
        fun sheetBuilder(sheetNo: Int?, sheetName: String?): ExcelWriterSheetBuilder = FesodSheet.writerSheet(sheetNo, sheetName)

        @JvmStatic
        fun sheetBuilder(sheetNo: Int?): ExcelWriterSheetBuilder = FesodSheet.writerSheet(sheetNo)

        @JvmStatic
        fun sheetBuilder(sheetName: String?): ExcelWriterSheetBuilder = FesodSheet.writerSheet(sheetName)

        @JvmStatic
        fun sheetBuilder(): ExcelWriterSheetBuilder = FesodSheet.writerSheet()

        @JvmStatic
        fun buildTable(tableNo: Int?): WriteTable = tableBuilder(tableNo).build()

        @JvmStatic
        fun buildTable(): WriteTable = tableBuilder().build()

        @JvmStatic
        fun tableBuilder(tableNo: Int?): ExcelWriterTableBuilder = FesodSheet.writerTable(tableNo)

        @JvmStatic
        fun tableBuilder(): ExcelWriterTableBuilder = FesodSheet.writerTable()
    }
}