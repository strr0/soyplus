package com.soy.common.core.enums

/**
 * 推送消息类型枚举
 */
enum class PushTypeEnum(val type: String) {
    MESSAGE("message"),
    NOTICE("notice"),
    LLM("llm"),
    CUSTOM("custom"),
}
