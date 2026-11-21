package com.soy.common.excel.utils

import cn.hutool.core.collection.CollUtil
import cn.hutool.core.collection.ListUtil
import cn.hutool.core.io.resource.ClassPathResource
import cn.hutool.core.util.CharsetUtil
import cn.hutool.core.util.IdUtil
import cn.hutool.core.util.StrUtil
import cn.hutool.core.util.ZipUtil
import com.soy.common.core.utils.StringUtils
import com.soy.common.excel.convert.ExcelBigNumberConvert
import com.soy.common.excel.core.CellMergeStrategy
import com.soy.common.excel.core.DefaultExcelListener
import com.soy.common.excel.core.DropDownOptions
import com.soy.common.excel.core.ExcelDownHandler
import com.soy.common.excel.core.ExcelListener
import com.soy.common.excel.core.ExcelResult
import com.soy.common.excel.handler.DataWriteHandler
import jakarta.ws.rs.core.HttpHeaders
import jakarta.ws.rs.core.Response
import org.apache.fesod.sheet.ExcelWriter
import org.apache.fesod.sheet.FesodSheet
import org.apache.fesod.sheet.converters.Converter
import org.apache.fesod.sheet.read.builder.ExcelReaderBuilder
import org.apache.fesod.sheet.read.builder.ExcelReaderSheetBuilder
import org.apache.fesod.sheet.write.builder.ExcelWriterBuilder
import org.apache.fesod.sheet.write.builder.ExcelWriterSheetBuilder
import org.apache.fesod.sheet.write.handler.WriteHandler
import org.apache.fesod.sheet.write.metadata.fill.FillConfig
import org.apache.fesod.sheet.write.metadata.fill.FillWrapper
import org.apache.fesod.sheet.write.style.column.LongestMatchColumnWidthStyleStrategy
import org.apache.fesod.sheet.write.style.column.SimpleColumnWidthStyleStrategy
import org.apache.fesod.sheet.write.style.row.SimpleRowHeightStyleStrategy
import java.io.ByteArrayOutputStream
import java.io.IOException
import java.io.InputStream
import java.io.OutputStream
import java.net.URLEncoder
import java.nio.charset.StandardCharsets
import java.util.function.Consumer
import java.util.zip.ZipEntry

private const val DEFAULT_SHEET_NAME = "sheet1"
private const val DEFAULT_ZIP_PAGE_SIZE = 999
private const val XLSX_CONTENT_TYPE = "application/vnd.openxmlformats-officedocument.spreadsheetml.sheet;charset=UTF-8"

private fun percentEncode(s: String): String =
    URLEncoder.encode(s, StandardCharsets.UTF_8).replace("+", "%20")

private fun encodingFilename(filename: String, ext: String): String =
    IdUtil.fastSimpleUUID() + "_" + filename + ext

/**
 * 构建下载响应（JAX-RS 适配，替代 RuoYi 的 HttpServletResponse 写出）。
 */
private fun buildResponse(bytes: ByteArray, filename: String, contentType: String, ext: String): Response {
    val percentEncodedFileName = percentEncode(encodingFilename(filename, ext))
    val contentDispositionValue = "attachment; filename=$percentEncodedFileName;filename*=utf-8''$percentEncodedFileName"
    return Response.ok(bytes)
        .header(HttpHeaders.CONTENT_TYPE, contentType)
        .header("Content-disposition", contentDispositionValue)
        .header("download-filename", percentEncodedFileName)
        .header("Access-Control-Expose-Headers", "Content-Disposition,download-filename")
        .build()
}

/**
 * Excel 导出构造器（对齐 RuoYi ExcelBuilder，HTTP 写出改为返回 JAX-RS Response）。
 */
class ExcelBuilder<T> private constructor(
    private val data: List<T>?,
    private val headType: Class<T>,
) {
    private var sheetName: String = DEFAULT_SHEET_NAME
    private var sheetNo: Int? = null
    private var merge: Boolean = false
    private var options: List<DropDownOptions>? = null
    private var zip: Boolean = false
    private var pageSize: Int = DEFAULT_ZIP_PAGE_SIZE
    private var password: String? = null
    private var needHead: Boolean? = null
    private var automaticMergeHead: Boolean? = null
    private var includeFields: Collection<String>? = null
    private var excludeFields: Collection<String>? = null
    private var includeIndexes: Collection<Int>? = null
    private var excludeIndexes: Collection<Int>? = null
    private var orderByIncludeColumn: Boolean? = null
    private var columnWidth: Int? = null
    private var headRowHeight: Short? = null
    private var contentRowHeight: Short? = null
    private var writeHandlers: MutableList<WriteHandler>? = null
    private var converters: MutableList<Converter<*>>? = null

    fun sheetName(sheetName: String?): ExcelBuilder<T> {
        this.sheetName = StrUtil.blankToDefault(sheetName, DEFAULT_SHEET_NAME)
        return this
    }

    fun sheetNo(sheetNo: Int?): ExcelBuilder<T> {
        this.sheetNo = sheetNo
        return this
    }

    fun merge(): ExcelBuilder<T> = merge(true)

    fun merge(merge: Boolean): ExcelBuilder<T> {
        this.merge = merge
        return this
    }

    fun options(options: List<DropDownOptions>?): ExcelBuilder<T> {
        this.options = options
        return this
    }

    fun password(password: String?): ExcelBuilder<T> {
        this.password = password
        return this
    }

    fun needHead(needHead: Boolean): ExcelBuilder<T> {
        this.needHead = needHead
        return this
    }

    fun automaticMergeHead(automaticMergeHead: Boolean): ExcelBuilder<T> {
        this.automaticMergeHead = automaticMergeHead
        return this
    }

    fun includeFields(includeFields: Collection<String>?): ExcelBuilder<T> {
        this.includeFields = includeFields
        return this
    }

    fun excludeFields(excludeFields: Collection<String>?): ExcelBuilder<T> {
        this.excludeFields = excludeFields
        return this
    }

    fun includeIndexes(includeIndexes: Collection<Int>?): ExcelBuilder<T> {
        this.includeIndexes = includeIndexes
        return this
    }

    fun excludeIndexes(excludeIndexes: Collection<Int>?): ExcelBuilder<T> {
        this.excludeIndexes = excludeIndexes
        return this
    }

    fun orderByIncludeColumn(orderByIncludeColumn: Boolean): ExcelBuilder<T> {
        this.orderByIncludeColumn = orderByIncludeColumn
        return this
    }

    fun columnWidth(columnWidth: Int?): ExcelBuilder<T> {
        if (columnWidth != null && columnWidth <= 0) {
            throw IllegalArgumentException("columnWidth 必须大于 0")
        }
        this.columnWidth = columnWidth
        return this
    }

    fun rowHeight(headRowHeight: Short, contentRowHeight: Short): ExcelBuilder<T> {
        if (headRowHeight <= 0 || contentRowHeight <= 0) {
            throw IllegalArgumentException("rowHeight 必须大于 0")
        }
        this.headRowHeight = headRowHeight
        this.contentRowHeight = contentRowHeight
        return this
    }

    fun registerWriteHandler(writeHandler: WriteHandler?): ExcelBuilder<T> {
        if (writeHandler == null) {
            return this
        }
        if (writeHandlers == null) {
            writeHandlers = ArrayList()
        }
        writeHandlers!!.add(writeHandler)
        return this
    }

    fun registerConverter(converter: Converter<*>?): ExcelBuilder<T> {
        if (converter == null) {
            return this
        }
        if (converters == null) {
            converters = ArrayList()
        }
        converters!!.add(converter)
        return this
    }

    fun zip(): ExcelBuilder<T> = zip(DEFAULT_ZIP_PAGE_SIZE)

    fun zip(pageSize: Int): ExcelBuilder<T> {
        if (pageSize <= 0) {
            throw IllegalArgumentException("pageSize 必须大于 0")
        }
        this.zip = true
        this.pageSize = pageSize
        return this
    }

    /**
     * 写出为 JAX-RS 下载响应。
     */
    fun toResponse(): Response {
        if (zip) {
            return exportZipToResponse()
        }
        val bos = ByteArrayOutputStream()
        writeSheet(bos)
        return buildResponse(bos.toByteArray(), sheetName, XLSX_CONTENT_TYPE, ".xlsx")
    }

    /**
     * 写入输出流。
     */
    fun toStream(outputStream: OutputStream) {
        if (zip) {
            throw UnsupportedOperationException("ZIP导出请使用 toResponse()")
        }
        writeSheet(outputStream)
    }

    /**
     * 使用自定义写出逻辑写入输出流。
     */
    fun toStream(outputStream: OutputStream, consumer: Consumer<ExcelWriterWrapper<T>>) {
        val writer = createWriter(outputStream)
        try {
            consumer.accept(ExcelWriterWrapper.of(writer))
        } catch (e: Exception) {
            throw RuntimeException(e)
        } finally {
            writer.finish()
        }
    }

    /**
     * 使用自定义写出逻辑写出为 JAX-RS 下载响应。
     */
    fun toResponse(consumer: Consumer<ExcelWriterWrapper<T>>): Response {
        val bos = ByteArrayOutputStream()
        toStream(bos, consumer)
        return buildResponse(bos.toByteArray(), sheetName, XLSX_CONTENT_TYPE, ".xlsx")
    }

    private fun writeSheet(outputStream: OutputStream) {
        val builder = createSheetBuilder(createWriterBuilder(outputStream))
        if (merge) {
            builder.registerWriteHandler(CellMergeStrategy(data ?: emptyList<Any>(), true))
        }
        builder.doWrite(data)
    }

    private fun createWriter(outputStream: OutputStream): ExcelWriter = createWriterBuilder(outputStream).build()

    private fun createWriterBuilder(outputStream: OutputStream): ExcelWriterBuilder {
        val builder = FesodSheet.write(outputStream, headType)
            .autoCloseStream(false)
            .registerConverter(ExcelBigNumberConvert())
            .registerWriteHandler(DataWriteHandler(headType))
        if (columnWidth == null) {
            builder.registerWriteHandler(LongestMatchColumnWidthStyleStrategy())
        } else {
            builder.registerWriteHandler(SimpleColumnWidthStyleStrategy(columnWidth!!))
        }
        if (headRowHeight != null || contentRowHeight != null) {
            builder.registerWriteHandler(SimpleRowHeightStyleStrategy(headRowHeight, contentRowHeight))
        }
        builder.registerWriteHandler(ExcelDownHandler(options ?: emptyList()))
        if (StringUtils.isNotBlank(password)) {
            builder.password(password)
        }
        if (needHead != null) {
            builder.needHead(needHead!!)
        }
        if (automaticMergeHead != null) {
            builder.automaticMergeHead(automaticMergeHead!!)
        }
        if (CollUtil.isNotEmpty(includeFields)) {
            builder.includeColumnFieldNames(includeFields)
        }
        if (CollUtil.isNotEmpty(excludeFields)) {
            builder.excludeColumnFieldNames(excludeFields)
        }
        if (CollUtil.isNotEmpty(includeIndexes)) {
            builder.includeColumnIndexes(includeIndexes)
        }
        if (CollUtil.isNotEmpty(excludeIndexes)) {
            builder.excludeColumnIndexes(excludeIndexes)
        }
        if (orderByIncludeColumn != null) {
            builder.orderByIncludeColumn(orderByIncludeColumn!!)
        }
        if (CollUtil.isNotEmpty(converters)) {
            converters!!.forEach { builder.registerConverter(it) }
        }
        if (CollUtil.isNotEmpty(writeHandlers)) {
            writeHandlers!!.forEach { builder.registerWriteHandler(it) }
        }
        return builder
    }

    private fun createSheetBuilder(builder: ExcelWriterBuilder): ExcelWriterSheetBuilder =
        if (sheetNo != null) builder.sheet(sheetNo, sheetName) else builder.sheet(sheetName)

    private fun exportZipToResponse(): Response {
        if (pageSize <= 0) {
            throw IllegalArgumentException("pageSize 必须大于 0")
        }
        val pageList = ListUtil.partition(data ?: emptyList(), pageSize)
        if (pageList.size <= 1) {
            zip = false
            return toResponse()
        }
        val bos = ByteArrayOutputStream()
        try {
            ZipUtil.getZipOutputStream(bos, CharsetUtil.CHARSET_UTF_8).use { zipOut ->
                for (i in pageList.indices) {
                    val pageNum = i + 1
                    val exportSheetName = sheetName + "_第" + pageNum + "页"
                    val bytes = buildZipEntry(pageList[i], exportSheetName)
                    zipOut.putNextEntry(ZipEntry(exportSheetName + ".xlsx"))
                    zipOut.write(bytes)
                    zipOut.closeEntry()
                }
            }
        } catch (e: IOException) {
            throw RuntimeException("导出Zip异常", e)
        }
        return buildResponse(bos.toByteArray(), sheetName, "application/zip", ".zip")
    }

    private fun buildZipEntry(pageData: List<T>, exportSheetName: String): ByteArray {
        val bos = ByteArrayOutputStream()
        val builder = of(pageData, headType).sheetName(exportSheetName)
        copyOptionsTo(builder)
        builder.toStream(bos)
        return bos.toByteArray()
    }

    private fun copyOptionsTo(builder: ExcelBuilder<T>) {
        builder.merge = merge
        builder.options = options
        builder.password = password
        builder.needHead = needHead
        builder.automaticMergeHead = automaticMergeHead
        builder.includeFields = includeFields
        builder.excludeFields = excludeFields
        builder.includeIndexes = includeIndexes
        builder.excludeIndexes = excludeIndexes
        builder.orderByIncludeColumn = orderByIncludeColumn
        builder.columnWidth = columnWidth
        builder.headRowHeight = headRowHeight
        builder.contentRowHeight = contentRowHeight
        builder.writeHandlers = writeHandlers
        builder.converters = converters
    }

    /**
     * Excel 导入读取构造器。
     */
    class ReadBuilder<T> internal constructor(
        private val inputStream: InputStream,
        private val headType: Class<T>,
    ) {
        private var validate: Boolean = true
        private var failFast: Boolean = true
        private var listener: ExcelListener<T>? = null
        private var sheetNo: Int? = null
        private var sheetName: String? = null
        private var headRowNumber: Int? = null
        private var ignoreEmptyRow: Boolean? = null
        private var password: String? = null
        private var autoTrim: Boolean? = null
        private var autoStrip: Boolean? = null
        private var numRows: Int? = null
        private var converters: MutableList<Converter<*>>? = null

        fun validate(validate: Boolean): ReadBuilder<T> {
            this.validate = validate
            return this
        }

        fun failFast(failFast: Boolean): ReadBuilder<T> {
            this.failFast = failFast
            return this
        }

        fun listener(listener: ExcelListener<T>?): ReadBuilder<T> {
            this.listener = listener
            return this
        }

        fun sheetNo(sheetNo: Int?): ReadBuilder<T> {
            this.sheetNo = sheetNo
            return this
        }

        fun sheetName(sheetName: String?): ReadBuilder<T> {
            this.sheetName = sheetName
            return this
        }

        fun headRowNumber(headRowNumber: Int?): ReadBuilder<T> {
            if (headRowNumber != null && headRowNumber < 0) {
                throw IllegalArgumentException("headRowNumber 不能小于 0")
            }
            this.headRowNumber = headRowNumber
            return this
        }

        fun ignoreEmptyRow(ignoreEmptyRow: Boolean): ReadBuilder<T> {
            this.ignoreEmptyRow = ignoreEmptyRow
            return this
        }

        fun password(password: String?): ReadBuilder<T> {
            this.password = password
            return this
        }

        fun autoTrim(autoTrim: Boolean): ReadBuilder<T> {
            this.autoTrim = autoTrim
            return this
        }

        fun autoStrip(autoStrip: Boolean): ReadBuilder<T> {
            this.autoStrip = autoStrip
            return this
        }

        fun numRows(numRows: Int?): ReadBuilder<T> {
            if (numRows != null && numRows <= 0) {
                throw IllegalArgumentException("numRows 必须大于 0")
            }
            this.numRows = numRows
            return this
        }

        fun registerConverter(converter: Converter<*>?): ReadBuilder<T> {
            if (converter == null) {
                return this
            }
            if (converters == null) {
                converters = ArrayList()
            }
            converters!!.add(converter)
            return this
        }

        fun doReadSync(): List<T> = createSheetBuilder(createReaderBuilder(null)).doReadSync()

        fun doRead(): ExcelResult<T> {
            val readListener = listener ?: DefaultExcelListener(validate, failFast)
            createSheetBuilder(createReaderBuilder(readListener)).doRead()
            return readListener.getExcelResult()
        }

        fun doReadAll(): ExcelResult<T> {
            val readListener = listener ?: DefaultExcelListener(validate, failFast)
            createReaderBuilder(readListener).doReadAll()
            return readListener.getExcelResult()
        }

        fun doReadAllSync(): List<T> = createReaderBuilder(null).doReadAllSync()

        private fun createReaderBuilder(readListener: ExcelListener<T>?): ExcelReaderBuilder {
            val builder = FesodSheet.read(inputStream)
                .head(headType)
                .autoCloseStream(false)
            if (readListener != null) {
                builder.registerReadListener(readListener)
            }
            if (headRowNumber != null) {
                builder.headRowNumber(headRowNumber!!)
            }
            if (ignoreEmptyRow != null) {
                builder.ignoreEmptyRow(ignoreEmptyRow!!)
            }
            if (StringUtils.isNotBlank(password)) {
                builder.password(password)
            }
            if (autoTrim != null) {
                builder.autoTrim(autoTrim!!)
            }
            if (autoStrip != null) {
                builder.autoStrip(autoStrip!!)
            }
            if (numRows != null) {
                builder.numRows(numRows!!)
            }
            if (CollUtil.isNotEmpty(converters)) {
                converters!!.forEach { builder.registerConverter(it) }
            }
            return builder
        }

        private fun createSheetBuilder(builder: ExcelReaderBuilder): ExcelReaderSheetBuilder {
            val sheetBuilder = when {
                sheetNo != null && StringUtils.isNotBlank(sheetName) -> builder.sheet(sheetNo, sheetName)
                sheetNo != null -> builder.sheet(sheetNo)
                StringUtils.isNotBlank(sheetName) -> builder.sheet(sheetName)
                else -> builder.sheet()
            }
            if (numRows != null) {
                sheetBuilder.numRows(numRows!!)
            }
            return sheetBuilder
        }
    }

    /**
     * Excel 模板导出构造器。
     */
    class TemplateBuilder internal constructor(private val templatePath: String) {
        private var filename: String = DEFAULT_SHEET_NAME
        private var mode: TemplateMode? = null
        private var data: Any? = null

        fun filename(filename: String?): TemplateBuilder {
            this.filename = StrUtil.blankToDefault(filename, DEFAULT_SHEET_NAME)
            return this
        }

        fun <T> data(data: List<T>): TemplateBuilder {
            this.mode = TemplateMode.LIST
            this.data = data
            return this
        }

        fun multiList(data: Map<String, Any>): TemplateBuilder {
            this.mode = TemplateMode.MULTI_LIST
            this.data = data
            return this
        }

        fun multiSheet(data: List<Map<String, Any>>): TemplateBuilder {
            this.mode = TemplateMode.MULTI_SHEET
            this.data = data
            return this
        }

        fun toResponse(): Response {
            validateData()
            val bos = ByteArrayOutputStream()
            toStream(bos)
            return buildResponse(bos.toByteArray(), filename, XLSX_CONTENT_TYPE, ".xlsx")
        }

        fun toStream(outputStream: OutputStream) {
            validateData()
            val templateResource = ClassPathResource(templatePath)
            try {
                templateResource.stream.use { templateStream ->
                    val excelWriter = FesodSheet.write(outputStream)
                        .withTemplate(templateStream)
                        .autoCloseStream(false)
                        .registerConverter(ExcelBigNumberConvert())
                        .build()
                    try {
                        fill(excelWriter)
                    } finally {
                        excelWriter.finish()
                    }
                }
            } catch (e: IOException) {
                throw RuntimeException("读取Excel模板异常", e)
            }
        }

        @Suppress("UNCHECKED_CAST")
        private fun fill(excelWriter: ExcelWriter) {
            when (mode) {
                TemplateMode.LIST -> {
                    val writeSheet = FesodSheet.writerSheet().build()
                    val fillConfig = FillConfig.builder().forceNewRow(true).build()
                    for (item in data as List<*>) {
                        excelWriter.fill(item, fillConfig, writeSheet)
                    }
                }
                TemplateMode.MULTI_LIST -> {
                    val writeSheet = FesodSheet.writerSheet().build()
                    for ((key, value) in data as Map<String, Any>) {
                        val fillConfig = FillConfig.builder().forceNewRow(true).build()
                        if (value is Collection<*>) {
                            excelWriter.fill(FillWrapper(key, value), fillConfig, writeSheet)
                        } else {
                            excelWriter.fill(value, fillConfig, writeSheet)
                        }
                    }
                }
                TemplateMode.MULTI_SHEET -> {
                    val sheetData = data as List<Map<String, Any>>
                    for (i in sheetData.indices) {
                        val writeSheet = FesodSheet.writerSheet(i).build()
                        for ((key, value) in sheetData[i]) {
                            val fillConfig = FillConfig.builder().forceNewRow(true).build()
                            if (value is Collection<*>) {
                                excelWriter.fill(FillWrapper(key, value), fillConfig, writeSheet)
                            } else {
                                excelWriter.fill(value, writeSheet)
                            }
                        }
                    }
                }
                null -> {}
            }
        }

        private fun validateData() {
            if (mode == null || data == null) {
                throw IllegalArgumentException("数据为空")
            }
            if (data is Collection<*> && CollUtil.isEmpty(data as Collection<*>)) {
                throw IllegalArgumentException("数据为空")
            }
            if (data is Map<*, *> && CollUtil.isEmpty(data as Map<*, *>)) {
                throw IllegalArgumentException("数据为空")
            }
        }

        private enum class TemplateMode {
            LIST, MULTI_LIST, MULTI_SHEET
        }
    }

    companion object {
        @JvmStatic
        fun <T> of(data: List<T>, headType: Class<T>): ExcelBuilder<T> = ExcelBuilder(data, headType)

        @JvmStatic
        fun <T> writer(headType: Class<T>): ExcelBuilder<T> = ExcelBuilder(null, headType)

        @JvmStatic
        fun template(templatePath: String): TemplateBuilder = TemplateBuilder(templatePath)

        @JvmStatic
        fun <T> read(inputStream: InputStream, clazz: Class<T>): ReadBuilder<T> = ReadBuilder(inputStream, clazz)
    }
}