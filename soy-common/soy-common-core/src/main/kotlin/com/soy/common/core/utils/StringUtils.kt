package com.soy.common.core.utils

import com.soy.common.core.constant.Constants

/**
 * 字符串工具（仅移植迁移所需方法，语义对齐 RuoYi StringUtils / hutool StrUtil）。
 */
object StringUtils {

    const val SEPARATOR = ","
    const val COLON = ":"

    @JvmStatic
    fun isEmpty(cs: CharSequence?): Boolean = cs == null || cs.isEmpty()

    @JvmStatic
    fun isNotEmpty(cs: CharSequence?): Boolean = !isEmpty(cs)

    @JvmStatic
    fun isBlank(cs: CharSequence?): Boolean {
        if (isEmpty(cs)) {
            return true
        }
        for (i in cs!!.indices) {
            if (!Character.isWhitespace(cs[i])) {
                return false
            }
        }
        return true
    }

    @JvmStatic
    fun isNotBlank(cs: CharSequence?): Boolean = !isBlank(cs)

    /**
     * 驼峰转下划线（对齐 hutool StrUtil.toUnderlineCase），如 userName -> user_name。
     */
    @JvmStatic
    fun toUnderScoreCase(str: String?): String? {
        if (str == null) {
            return null
        }
        val sb = StringBuilder(str.length + 4)
        for (i in str.indices) {
            val c = str[i]
            if (Character.isUpperCase(c) && i > 0) {
                val prev = str[i - 1]
                val prevLowerOrDigit = !Character.isUpperCase(prev) && prev != '_'
                val nextLower = i + 1 < str.length && Character.isLowerCase(str[i + 1])
                if (prevLowerOrDigit || (Character.isUpperCase(prev) && nextLower)) {
                    sb.append('_')
                }
            }
            sb.append(Character.toLowerCase(c))
        }
        return sb.toString()
    }

    @JvmStatic
    fun trimToEmpty(str: String?): String = str?.trim() ?: ""

    /**
     * 首字母转大写（对齐 commons-lang3 StringUtils.capitalize），null/空串原样返回。
     */
    @JvmStatic
    fun capitalize(str: String?): String? {
        if (str.isNullOrEmpty()) {
            return str
        }
        return str[0].titlecaseChar() + str.substring(1)
    }

    /**
     * 是否为 http(s):// 开头的链接（用于菜单内链/外链判定）。
     */
    @JvmStatic
    fun ishttp(link: String?): Boolean = startWithAnyIgnoreCase(link, Constants.HTTP, Constants.HTTPS)

    /**
     * 不区分大小写检查是否以任一前缀开头（对齐 RuoYi StringUtils.startWithAnyIgnoreCase）。
     */
    @JvmStatic
    fun startWithAnyIgnoreCase(str: CharSequence?, vararg prefixes: CharSequence?): Boolean {
        if (str == null) {
            return false
        }
        val text = str.toString()
        for (prefix in prefixes) {
            if (prefix != null && text.startsWith(prefix.toString(), ignoreCase = true)) {
                return true
            }
        }
        return false
    }

    /**
     * 同步替换：从左到右扫描，在每个位置按 searchList 顺序匹配首个命中项并替换为对应 replacementList 项
     * （对齐 commons-lang3 StringUtils.replaceEach 的非链式语义，用于内链域名特殊字符替换）。
     */
    @JvmStatic
    fun replaceEach(text: String?, searchList: Array<String>, replacementList: Array<String>): String? {
        if (text.isNullOrEmpty() || searchList.isEmpty()) {
            return text
        }
        val sb = StringBuilder(text.length)
        var i = 0
        while (i < text.length) {
            var matched = false
            for (j in searchList.indices) {
                val search = searchList[j]
                if (search.isNotEmpty() && text.startsWith(search, i)) {
                    sb.append(replacementList[j])
                    i += search.length
                    matched = true
                    break
                }
            }
            if (!matched) {
                sb.append(text[i])
                i++
            }
        }
        return sb.toString()
    }
}