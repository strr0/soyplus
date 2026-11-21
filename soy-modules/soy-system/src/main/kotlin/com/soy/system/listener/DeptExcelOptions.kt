package com.soy.system.listener

import cn.hutool.core.lang.tree.Tree
import com.soy.common.core.utils.TreeBuildUtils
import com.soy.common.excel.core.ExcelOptionsProvider
import com.soy.system.domain.bo.SysDeptBo
import com.soy.system.service.ISysDeptService
import io.quarkus.arc.Arc
import jakarta.enterprise.context.ApplicationScoped
import io.quarkus.arc.Unremovable

/**
 * Excel 部门下拉选项数据源
 */
@Unremovable
@ApplicationScoped
class DeptExcelOptions : ExcelOptionsProvider {
    /**
     * 获取下拉选项数据
     */
    override fun getOptions(): Set<String> {
        val deptService: ISysDeptService = Arc.container().instance(ISysDeptService::class.java).get()
        val trees: List<Tree<Long>> = deptService.selectDeptTreeList(SysDeptBo())
        return TreeBuildUtils.buildTreeNodeMap(trees, "/") { it.name }.keys
    }
}
