package com.soy.common.web.core

/**
 * 数学验证码算式求值（替代 RuoYi 的 Spring SpEL，Quarkus 无 Spring 表达式引擎）。
 *
 * hutool MathGenerator 仅生成二元整数算式（如 `3+5=`），结果为整数，
 * 与 RuoYi 存入 Redis 的 SpEL 求值结果一致。
 */
object CaptchaMathEvaluator {

    private val PATTERN = Regex("""(\d+)\s*([+\-*×])\s*(\d+)""")

    /**
     * 求值算式并返回整数字符串，去除末尾 `=`。
     */
    fun evaluate(expression: String): String {
        val expr = expression.removeSuffix("=").trim()
        val match = PATTERN.find(expr)
            ?: throw IllegalArgumentException("无法解析验证码算式: $expression")
        val left = match.groupValues[1].toLong()
        val operator = match.groupValues[2]
        val right = match.groupValues[3].toLong()
        val result = when (operator) {
            "+" -> left + right
            "-" -> left - right
            "*", "×" -> left * right
            else -> throw IllegalArgumentException("不支持的验证码运算符: $operator")
        }
        return result.toString()
    }
}