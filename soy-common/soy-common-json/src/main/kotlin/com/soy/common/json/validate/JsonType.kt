package com.soy.common.json.validate

/**
 * JSON 类型枚举（对齐 RuoYi JsonType）。
 */
enum class JsonType {

    /** JSON 对象，例如 {"a":1} */
    OBJECT,

    /** JSON 数组，例如 [1,2,3] */
    ARRAY,

    /** 任意 JSON 类型，对象或数组都可以 */
    ANY,
}