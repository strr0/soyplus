package com.soy.common.core.enums

/**
 * 推送消息来源枚举
 */
enum class PushSourceEnum(val source: String) {
    BACKEND("backend"),
    NOTICE("notice"),
    WORKFLOW("workflow"),
    LLM("llm"),
    CLIENT("client"),
}
