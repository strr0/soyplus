package com.soy.common.core.utils

/**
 * XSS 清洗工具（对齐 RuoYi 使用的 hutool HtmlUtil.cleanHtmlTag / RE_HTML_MARK，hutool 5.8.47）。
 */
object XssUtil {

    private val RE_HTML_MARK = Regex("(<[^<]*?>)|(<[\\s]*?/[^<]*?>)|(<[^<]*?/[\\s]*?>)")

    /** 移除内容中的 HTML 标签。 */
    @JvmStatic
    fun cleanHtmlTag(content: String): String = content.replace(RE_HTML_MARK, "")

    /** 是否包含 HTML 标签。 */
    @JvmStatic
    fun containsHtmlTag(value: String): Boolean = RE_HTML_MARK.containsMatchIn(value)
}