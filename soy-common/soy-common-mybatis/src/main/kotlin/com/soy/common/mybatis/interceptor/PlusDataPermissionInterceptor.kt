package com.soy.common.mybatis.interceptor

import com.baomidou.mybatisplus.core.plugins.InterceptorIgnoreHelper
import com.baomidou.mybatisplus.core.toolkit.PluginUtils
import com.baomidou.mybatisplus.extension.plugins.inner.BaseMultiTableInnerInterceptor
import com.baomidou.mybatisplus.extension.plugins.inner.InnerInterceptor
import com.soy.common.mybatis.handler.PlusDataPermissionHandler
import com.soy.common.mybatis.helper.DataPermissionHelper
import net.sf.jsqlparser.expression.Expression
import net.sf.jsqlparser.schema.Table
import net.sf.jsqlparser.statement.delete.Delete
import net.sf.jsqlparser.statement.select.ParenthesedSelect
import net.sf.jsqlparser.statement.select.PlainSelect
import net.sf.jsqlparser.statement.select.Select
import net.sf.jsqlparser.statement.select.SetOperationList
import net.sf.jsqlparser.statement.update.Update
import org.apache.ibatis.executor.Executor
import org.apache.ibatis.executor.statement.StatementHandler
import org.apache.ibatis.mapping.BoundSql
import org.apache.ibatis.mapping.MappedStatement
import org.apache.ibatis.mapping.SqlCommandType
import org.apache.ibatis.session.ResultHandler
import org.apache.ibatis.session.RowBounds
import java.sql.Connection

class PlusDataPermissionInterceptor(
    private val dataPermissionHandler: PlusDataPermissionHandler,
) : BaseMultiTableInnerInterceptor(), InnerInterceptor {

    override fun beforeQuery(
        executor: Executor,
        ms: MappedStatement,
        parameter: Any?,
        rowBounds: RowBounds,
        resultHandler: ResultHandler<*>?,
        boundSql: BoundSql,
    ) {
        if (willIgnore(ms)) return
        val mpBoundSql = PluginUtils.mpBoundSql(boundSql)
        mpBoundSql.sql(parserSingle(mpBoundSql.sql(), ms.id))
    }

    override fun beforePrepare(sh: StatementHandler, connection: Connection, transactionTimeout: Int?) {
        val statementHandler = PluginUtils.mpStatementHandler(sh)
        val mappedStatement = statementHandler.mappedStatement()
        val commandType = mappedStatement.sqlCommandType
        if (commandType != SqlCommandType.UPDATE && commandType != SqlCommandType.DELETE) return
        if (willIgnore(mappedStatement)) return
        val boundSql = statementHandler.mPBoundSql()
        boundSql.sql(parserMulti(boundSql.sql(), mappedStatement.id))
    }

    private fun willIgnore(ms: MappedStatement): Boolean =
        InterceptorIgnoreHelper.willIgnoreDataPermission(ms.id) ||
            DataPermissionHelper.isIgnoring() ||
            DataPermissionHelper.getPermission() == null

    override fun processSelect(select: Select, index: Int, sql: String, obj: Any?) {
        val mappedStatementId = obj as String
        processSelect(select, mappedStatementId)
    }

    private fun processSelect(select: Select, mappedStatementId: String) {
        when (select) {
            is PlainSelect -> setWhere(select, mappedStatementId)
            is ParenthesedSelect -> processSelect(select.select, mappedStatementId)
            is SetOperationList -> select.selects.forEach { processSelect(it, mappedStatementId) }
        }
    }

    override fun processUpdate(update: Update, index: Int, sql: String, obj: Any?) {
        dataPermissionHandler.getSqlSegment(update.where, false)?.let(update::setWhere)
    }

    override fun processDelete(delete: Delete, index: Int, sql: String, obj: Any?) {
        dataPermissionHandler.getSqlSegment(delete.where, false)?.let(delete::setWhere)
    }

    private fun setWhere(select: PlainSelect, @Suppress("UNUSED_PARAMETER") mappedStatementId: String) {
        dataPermissionHandler.getSqlSegment(select.where, true)?.let(select::setWhere)
    }

    override fun buildTableExpression(table: Table, where: Expression?, whereSegment: String): Expression? =
        dataPermissionHandler.getSqlSegment(table, where, whereSegment)
}
