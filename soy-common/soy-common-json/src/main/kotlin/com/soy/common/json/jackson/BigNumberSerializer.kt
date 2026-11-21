package com.soy.common.json.jackson

import com.fasterxml.jackson.core.JsonGenerator
import com.fasterxml.jackson.databind.SerializerProvider
import com.fasterxml.jackson.databind.ser.std.NumberSerializer

/**
 * 超出 JS 安全整数范围的 Long/BigInteger 序列化为字符串（对齐 RuoYi BigNumberSerializer）。
 */
class BigNumberSerializer(rawType: Class<out Number>) : NumberSerializer(rawType) {

    override fun serialize(value: Number, gen: JsonGenerator, provider: SerializerProvider) {
        val longValue = value.toLong()
        if (longValue in MIN_SAFE_INTEGER..MAX_SAFE_INTEGER) {
            super.serialize(value, gen, provider)
        } else {
            gen.writeString(value.toString())
        }
    }

    companion object {
        @JvmField
        val INSTANCE = BigNumberSerializer(Number::class.java)

        private const val MAX_SAFE_INTEGER = 9007199254740991L
        private const val MIN_SAFE_INTEGER = -9007199254740991L
    }
}