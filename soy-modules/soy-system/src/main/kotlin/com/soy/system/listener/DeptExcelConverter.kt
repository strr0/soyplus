package com.soy.system.listener

import cn.hutool.core.lang.tree.Tree
import com.github.benmanes.caffeine.cache.Cache
import com.github.benmanes.caffeine.cache.Caffeine
import com.soy.common.core.exception.ServiceException
import com.soy.common.core.utils.StringUtils
import com.soy.common.core.utils.TreeBuildUtils
import com.soy.system.domain.bo.SysDeptBo
import com.soy.system.service.ISysDeptService
import io.quarkus.arc.Arc
import org.apache.fesod.sheet.converters.Converter
import org.apache.fesod.sheet.enums.CellDataTypeEnum
import org.apache.fesod.sheet.metadata.GlobalConfiguration
import org.apache.fesod.sheet.metadata.data.ReadCellData
import org.apache.fesod.sheet.metadata.data.WriteCellData
import org.apache.fesod.sheet.metadata.property.ExcelContentProperty
import java.util.concurrent.TimeUnit
import java.util.function.Function

/**
 * Excel 部门转换处理
 */
class DeptExcelConverter : Converter<Long> {
    private val deptMaps: DeptMaps
        /**
         * 获取部门导入导出映射缓存。
         *
         * @return 部门 ID 与部门路径名称互转映射
         */
        get() {
            val deptService: ISysDeptService = Arc.container().instance(ISysDeptService::class.java).get()
            return DEPT_CACHE.get(CACHE_KEY, Function { k: String ->
                val deptPathToTreeMap = buildDeptPathMap(deptService)
                val idToName: MutableMap<Long, String> = HashMap<Long, String>()
                val nameToId: MutableMap<String, Long> = HashMap<String, Long>()
                deptPathToTreeMap.forEach { (name: String, treeNode: Tree<Long>) ->
                    val deptId = treeNode.getId()
                    idToName[deptId] = name
                    nameToId[name] = deptId
                }
                DeptMaps(idToName, nameToId)
            })
        }

    /**
     * 构建部门路径 → 树节点映射，供 Converter 和 Options 共用
     */
    private fun buildDeptPathMap(deptService: ISysDeptService): Map<String, Tree<Long>> {
        return TreeBuildUtils.buildTreeNodeMap(deptService.selectDeptTreeList(SysDeptBo()), "/") { it.name }
    }

    /**
     * 指定 Java 类型：Long（部门ID）
     */
    override fun supportJavaTypeKey(): Class<*> {
        return Long::class.java
    }

    /**
     * 指定 Excel 类型：字符串
     */
    override fun supportExcelTypeKey(): CellDataTypeEnum {
        return CellDataTypeEnum.STRING
    }

    /**
     * 【导入】Excel 填写的部门完整路径 → 转为 ID
     */
    override fun convertToJavaData(
        cellData: ReadCellData<*>,
        contentProperty: ExcelContentProperty,
        globalConfiguration: GlobalConfiguration
    ): Long? {
        val deptName: String? = cellData.stringValue
        if (StringUtils.isBlank(deptName)) {
            return null
        }
        val deptId: Long? = this.deptMaps.nameToId[deptName]
        if (deptId == null) {
            throw ServiceException("部门不存在：" + deptName)
        }
        return deptId
    }

    /**
     * 【导出】部门 ID → 转为 Excel 显示的完整路径名称
     */
    override fun convertToExcelData(
        value: Long?,
        contentProperty: ExcelContentProperty,
        globalConfiguration: GlobalConfiguration
    ): WriteCellData<*> {
        if (value == null) {
            return WriteCellData<Any>("")
        }
        val deptName = this.deptMaps.idToName.getOrDefault(value, "")
        return WriteCellData<Any>(deptName)
    }

    /**
     * 部门导入导出映射缓存。
     *
     * @param idToName 部门 ID 到部门名称的映射
     * @param nameToId 部门名称到部门 ID 的映射
     */
    @JvmRecord
    private data class DeptMaps(val idToName: Map<Long, String>, val nameToId: Map<String, Long>)

    companion object {
        private const val CACHE_KEY = "dept:excel"

        /**
         * Caffeine 缓存：key=CACHE_KEY，value=[idToName, nameToId]，5分钟过期
         */
        private val DEPT_CACHE: Cache<String, DeptMaps> = Caffeine.newBuilder()
            .expireAfterWrite(30, TimeUnit.SECONDS)
            .build<String, DeptMaps>()
    }
}
