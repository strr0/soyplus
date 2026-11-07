package com.soy.common.redis.interceptor

/**
 * 提示文案解析（RuoYi 走 MessageUtils i18n，i18n 随阶段 2 补齐，先内置默认文案）。
 */
internal object GuardMessages {

    fun resolve(message: String): String {
        if (message.startsWith("{") && message.endsWith("}")) {
            return when (val code = message.substring(1, message.length - 1)) {
                "repeat.submit.message" -> "不允许重复提交，请稍候再试"
                "rate.limiter.message" -> "访问过于频繁，请稍候再试"
                else -> code
            }
        }
        return message
    }
}