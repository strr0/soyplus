package com.soy.common.json.jackson

import com.fasterxml.jackson.databind.module.SimpleModule
import com.fasterxml.jackson.databind.ser.std.ToStringSerializer
import com.fasterxml.jackson.datatype.jsr310.ser.LocalDateTimeSerializer
import java.math.BigDecimal
import java.math.BigInteger
import java.time.LocalDateTime
import java.time.format.DateTimeFormatter
import java.util.Date

/**
 * Jackson 全局序列化规则（对齐 RuoYi JacksonConfig）：
 * 大数 Long→String、BigDecimal→String、LocalDateTime yyyy-MM-dd HH:mm:ss。
 * 由 [SoyObjectMapperCustomizer] 注册进默认 ObjectMapper。
 */
class SoyJacksonModule : SimpleModule("soy-jackson") {

    init {
        // Kotlin 的 Long::class.java 是原始 long.TYPE，装箱类型须用 javaObjectType
        addSerializer(Long::class.javaObjectType, BigNumberSerializer.INSTANCE)
        addSerializer(Long::class.javaPrimitiveType, BigNumberSerializer.INSTANCE)
        addSerializer(BigInteger::class.java, BigNumberSerializer.INSTANCE)
        addSerializer(BigDecimal::class.java, ToStringSerializer.instance)
        addSerializer(
            LocalDateTime::class.java,
            LocalDateTimeSerializer(DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss")),
        )
        addDeserializer(LocalDateTime::class.java, LenientDateParser.LocalDateTimeDeserializer())
        addDeserializer(Date::class.java, LenientDateParser.DateDeserializer())
    }
}