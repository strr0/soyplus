package com.soy.common.core.utils

/**
 * Ant 风格路径匹配（对齐 RuoYi StringUtils.isMatch 使用的 Spring AntPathMatcher）。
 * ? 匹配单个字符；* 匹配单层路径内任意字符；** 匹配任意层路径。
 */
object AntPathMatcher {

    @JvmStatic
    fun matches(str: String?, patterns: List<String>?): Boolean {
        if (str.isNullOrEmpty() || patterns.isNullOrEmpty()) {
            return false
        }
        return patterns.any { match(it, str) }
    }

    @JvmStatic
    fun match(pattern: String, path: String): Boolean {
        if (pattern == path) {
            return true
        }
        val pattDirs = tokenize(pattern)
        val pathDirs = tokenize(path)
        var pattStart = 0
        var pathStart = 0
        var pattEnd = pattDirs.size - 1
        var pathEnd = pathDirs.size - 1

        while (pattStart <= pattEnd && pathStart <= pathEnd) {
            if (pattDirs[pattStart] == "**") break
            if (!matchSegment(pattDirs[pattStart], pathDirs[pathStart])) return false
            pattStart++
            pathStart++
        }
        if (pathStart > pathEnd) {
            return pattDirs.drop(pattStart).all { it == "**" }
        }
        if (pattStart > pattEnd) {
            return false
        }

        while (pattStart <= pattEnd && pathStart <= pathEnd) {
            if (pattDirs[pattEnd] == "**") break
            if (!matchSegment(pattDirs[pattEnd], pathDirs[pathEnd])) return false
            pattEnd--
            pathEnd--
        }
        if (pathStart > pathEnd) {
            return (pattStart..pattEnd).all { pattDirs[it] == "**" }
        }

        while (pattStart != pattEnd && pathStart <= pathEnd) {
            var nextDoubleStar = -1
            for (i in pattStart + 1..pattEnd) {
                if (pattDirs[i] == "**") {
                    nextDoubleStar = i
                    break
                }
            }
            if (nextDoubleStar == pattStart + 1) {
                pattStart++
                continue
            }
            val patLength = nextDoubleStar - pattStart - 1
            val strLength = pathEnd - pathStart + 1
            var foundIdx = -1
            outer@ for (i in 0..strLength - patLength) {
                for (j in 0 until patLength) {
                    if (!matchSegment(pattDirs[pattStart + j + 1], pathDirs[pathStart + i + j])) {
                        continue@outer
                    }
                }
                foundIdx = pathStart + i
                break
            }
            if (foundIdx == -1) {
                return false
            }
            pattStart = nextDoubleStar
            pathStart = foundIdx + patLength
        }
        return (pattStart..pattEnd).all { pattDirs[it] == "**" }
    }

    private fun tokenize(path: String): List<String> =
        path.split('/').filter { it.isNotEmpty() }

    private fun matchSegment(pattern: String, str: String): Boolean {
        var patIdx = 0
        var strIdx = 0
        var patStar = -1
        var strStar = -1
        while (strIdx < str.length) {
            when {
                patIdx < pattern.length && (pattern[patIdx] == '?' || pattern[patIdx] == str[strIdx]) -> {
                    patIdx++
                    strIdx++
                }
                patIdx < pattern.length && pattern[patIdx] == '*' -> {
                    patStar = patIdx++
                    strStar = strIdx
                }
                patStar != -1 -> {
                    patIdx = patStar + 1
                    strIdx = ++strStar
                }
                else -> return false
            }
        }
        while (patIdx < pattern.length && pattern[patIdx] == '*') {
            patIdx++
        }
        return patIdx == pattern.length
    }
}