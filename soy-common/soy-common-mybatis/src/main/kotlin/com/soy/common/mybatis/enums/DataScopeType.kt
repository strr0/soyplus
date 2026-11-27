package com.soy.common.mybatis.enums

enum class DataScopeType(val code: String) {
    ALL("1"),
    CUSTOM("2"),
    DEPT("3"),
    DEPT_AND_CHILD("4"),
    SELF("5"),
    DEPT_AND_CHILD_OR_SELF("6"),
    ;

    companion object {
        fun fromCode(code: String?): DataScopeType? = entries.firstOrNull { it.code == code }
    }
}
