package com.soy.common.core.utils

/**
 * 字符串格式化（移植 hutool StrFormatter 的 {} 占位符语义，避免引入 Hutool）。
 */
object StrFormatter {

    @JvmStatic
    fun format(strPattern: String?, vararg argArray: Any?): String? {
        if (strPattern == null || argArray.isEmpty()) {
            return strPattern
        }
        val strPatternLength = strPattern.length
        val sbuf = StringBuilder(strPatternLength + 50)
        var handledPosition = 0
        var argIndex = 0
        while (argIndex < argArray.size) {
            val delimIndex = strPattern.indexOf("{}", handledPosition)
            if (delimIndex == -1) {
                if (handledPosition == 0) {
                    return strPattern
                }
                sbuf.append(strPattern, handledPosition, strPatternLength)
                return sbuf.toString()
            }
            if (delimIndex > 0 && strPattern[delimIndex - 1] == '\\') {
                if (delimIndex > 1 && strPattern[delimIndex - 2] == '\\') {
                    sbuf.append(strPattern, handledPosition, delimIndex - 1)
                    sbuf.append(argArray[argIndex])
                    handledPosition = delimIndex + 2
                } else {
                    argIndex--
                    sbuf.append(strPattern, handledPosition, delimIndex - 1)
                    sbuf.append('{')
                    handledPosition = delimIndex + 1
                }
            } else {
                sbuf.append(strPattern, handledPosition, delimIndex)
                sbuf.append(argArray[argIndex])
                handledPosition = delimIndex + 2
            }
            argIndex++
        }
        sbuf.append(strPattern, handledPosition, strPatternLength)
        return sbuf.toString()
    }
}