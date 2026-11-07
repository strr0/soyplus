package com.soy.common.log.enums

/**
 * 业务操作类型（ordinal 与 RuoYi 一致，入库为序号）。
 */
enum class BusinessType {
    OTHER,
    INSERT,
    UPDATE,
    DELETE,
    GRANT,
    EXPORT,
    IMPORT,
    FORCE,
    GENCODE,
    CLEAN,
}