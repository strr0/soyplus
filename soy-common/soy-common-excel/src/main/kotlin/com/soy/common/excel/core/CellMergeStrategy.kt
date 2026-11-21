package com.soy.common.excel.core

import cn.hutool.core.collection.CollUtil
import org.apache.fesod.sheet.metadata.Head
import org.apache.fesod.sheet.write.handler.SheetWriteHandler
import org.apache.fesod.sheet.write.merge.AbstractMergeStrategy
import org.apache.fesod.sheet.write.metadata.holder.WriteSheetHolder
import org.apache.fesod.sheet.write.metadata.holder.WriteWorkbookHolder
import org.apache.poi.ss.usermodel.Cell
import org.apache.poi.ss.usermodel.Sheet
import org.apache.poi.ss.util.CellRangeAddress

/**
 * 列值重复合并策略（对齐 RuoYi CellMergeStrategy）。
 */
class CellMergeStrategy : AbstractMergeStrategy, SheetWriteHandler {

    private val cellList: List<CellRangeAddress>

    constructor(cellList: List<CellRangeAddress>) {
        this.cellList = cellList
    }

    constructor(list: List<*>, hasTitle: Boolean) {
        this.cellList = CellMergeHandler.of(hasTitle).handle(list)
    }

    constructor(list: List<*>, hasTitle: Boolean, rowIndex: Int) {
        this.cellList = CellMergeHandler.of(hasTitle, rowIndex).handle(list)
    }

    override fun merge(sheet: Sheet, cell: Cell, head: Head?, relativeRowIndex: Int?) {
        if (CollUtil.isEmpty(cellList)) {
            return
        }
        // 单元格写入了，遍历合并区域，如果该 Cell 在区域内但非首行，则清空
        val rowIndex = cell.rowIndex
        for (cellAddresses in cellList) {
            val firstRow = cellAddresses.firstRow
            if (cellAddresses.isInRange(cell) && rowIndex != firstRow) {
                cell.setBlank()
            }
        }
    }

    override fun afterSheetCreate(writeWorkbookHolder: WriteWorkbookHolder, writeSheetHolder: WriteSheetHolder) {
        if (CollUtil.isEmpty(cellList)) {
            return
        }
        // 在 Sheet 创建时提前写入合并区域；后续写入只会影响首格，不会移除合并
        val sheet = writeSheetHolder.sheet
        for (item in cellList) {
            sheet.addMergedRegion(item)
        }
    }
}