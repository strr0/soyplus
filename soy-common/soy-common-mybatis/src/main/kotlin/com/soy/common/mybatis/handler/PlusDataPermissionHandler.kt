package com.soy.common.mybatis.handler

import com.soy.common.mybatis.annotation.DataPermission
import com.soy.common.mybatis.core.domain.DataPermissionAccess
import com.soy.common.mybatis.core.domain.RoleDataScope
import com.soy.common.mybatis.enums.DataScopeType
import com.soy.common.mybatis.helper.DataPermissionHelper
import com.soy.common.mybatis.spi.DataPermissionScopeProvider
import net.sf.jsqlparser.expression.Expression
import net.sf.jsqlparser.expression.LongValue
import net.sf.jsqlparser.expression.operators.conditional.AndExpression
import net.sf.jsqlparser.expression.operators.conditional.OrExpression
import net.sf.jsqlparser.expression.operators.relational.EqualsTo
import net.sf.jsqlparser.expression.operators.relational.InExpression
import net.sf.jsqlparser.expression.operators.relational.ParenthesedExpressionList
import net.sf.jsqlparser.schema.Column
import net.sf.jsqlparser.schema.Table

class PlusDataPermissionHandler(
    private val scopeProvider: () -> DataPermissionScopeProvider,
) {

    fun getSqlSegment(table: Table, where: Expression?, whereSegment: String): Expression? = getSqlSegment(where, true)

    fun getSqlSegment(where: Expression?, isSelect: Boolean): Expression? {
        val permission = DataPermissionHelper.getPermission() ?: return where
        if (DataPermissionHelper.isIgnoring() || scopeProvider().isSuperAdmin()) {
            return where
        }
        val access = DataPermissionHelper.getAccess() ?: DataPermissionAccess.EMPTY
        val scopes = DataPermissionHelper.ignore { scopeProvider().getRoleScopes(access) }
        if (scopes.isEmpty()) {
            return if (access.constrained) append(where, falseExpression(), "AND") else where
        }
        if (scopes.any { it.type == DataScopeType.ALL }) {
            return where
        }
        val columns = resolveColumns(permission)
        val join = permission.joinStr.ifBlank { if (isSelect) "OR" else "AND" }
            .also { require(it == "OR" || it == "AND") { "数据权限 joinStr 仅支持 OR 或 AND" } }
        var filter: Expression? = null
        scopes.forEach { scope ->
            filter = append(filter, buildScopeExpression(scope, columns), join)
        }
        val expression = filter?.let(::parenthesize) ?: return where
        return if (where == null) expression else AndExpression(where, expression)
    }

    private fun resolveColumns(permission: DataPermission): Map<String, String> {
        val columns = linkedMapOf<String, String>()
        permission.value.forEach { dataColumn ->
            require(dataColumn.key.size == dataColumn.value.size) { "角色数据范围异常 => key与value长度不匹配" }
            dataColumn.key.zip(dataColumn.value).forEach { (key, value) -> columns[key] = value }
        }
        return columns
    }

    private fun buildScopeExpression(scope: RoleDataScope, columns: Map<String, String>): Expression {
        val deptColumn = columns["deptName"]
        val userColumn = columns["userName"]
        return when (scope.type) {
            DataScopeType.ALL -> trueExpression()
            DataScopeType.CUSTOM -> deptIn(deptColumn, scope.deptIds)
            DataScopeType.DEPT -> deptIn(deptColumn, scope.deptIds, singleValueEquals = true)
            DataScopeType.DEPT_AND_CHILD -> deptIn(deptColumn, scope.deptIds)
            DataScopeType.SELF -> userIn(userColumn, scope.userIds, singleValueEquals = true)
            DataScopeType.DEPT_AND_CHILD_OR_SELF -> {
                val dept = deptColumn?.let { deptIn(it, scope.deptIds) }
                val user = userColumn?.let { userIn(it, scope.userIds, singleValueEquals = true) }
                when {
                    dept != null && user != null -> parenthesize(OrExpression(dept, user))
                    dept != null -> dept
                    user != null -> user
                    else -> falseExpression()
                }
            }
        }
    }

    private fun deptIn(column: String?, values: Set<Long>, singleValueEquals: Boolean = false): Expression {
        if (column == null || values.isEmpty()) return falseExpression()
        val left = column(column)
        return if (singleValueEquals && values.size == 1) EqualsTo(left, LongValue(values.first())) else inExpression(left, values)
    }

    private fun userIn(column: String?, values: Set<Long>, singleValueEquals: Boolean = false): Expression {
        if (column == null || values.isEmpty()) return falseExpression()
        val left = column(column)
        return if (singleValueEquals && values.size == 1) EqualsTo(left, LongValue(values.first())) else inExpression(left, values)
    }

    private fun inExpression(left: Expression, values: Set<Long>): Expression =
        InExpression(left, ParenthesedExpressionList(values.sorted().map(::LongValue)))

    private fun append(left: Expression?, right: Expression, join: String): Expression = when {
        left == null -> right
        join == "OR" -> OrExpression(left, right)
        else -> AndExpression(left, right)
    }

    private fun column(name: String): Column = Column(name.split('.'))

    private fun parenthesize(expression: Expression): Expression = ParenthesedExpressionList<Expression>(expression)

    private fun falseExpression(): Expression = EqualsTo(LongValue(1), LongValue(0))

    private fun trueExpression(): Expression = EqualsTo(LongValue(1), LongValue(1))
}
