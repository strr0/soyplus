package com.soy.common.json.jackson

import com.fasterxml.jackson.core.JsonParser
import com.fasterxml.jackson.databind.DeserializationContext
import com.fasterxml.jackson.databind.JsonDeserializer
import java.time.Instant
import java.time.LocalDate
import java.time.LocalDateTime
import java.time.ZoneId
import java.time.format.DateTimeFormatter
import java.time.format.DateTimeParseException
import java.util.Date

/**
 * 宽松日期解析（对齐 RuoYi CustomLocalDateTimeDeserializer 的 hutool DateUtil.parse 语义，
 * 不引入 Hutool）：支持常见日期时间格式与毫秒时间戳，空串返回 null。
 */
object LenientDateParser {

    private val DATE_TIME_FORMATS = listOf(
        DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss"),
        DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm"),
        DateTimeFormatter.ofPattern("yyyy/MM/dd HH:mm:ss"),
        DateTimeFormatter.ofPattern("yyyy/MM/dd HH:mm"),
        DateTimeFormatter.ISO_LOCAL_DATE_TIME,
    )

    private val DATE_FORMATS = listOf(
        DateTimeFormatter.ofPattern("yyyy-MM-dd"),
        DateTimeFormatter.ofPattern("yyyy/MM/dd"),
        DateTimeFormatter.ofPattern("yyyyMMdd"),
    )

    @JvmStatic
    fun parseLocalDateTime(text: String?): LocalDateTime? {
        if (text.isNullOrBlank()) {
            return null
        }
        val trimmed = text.trim()
        if (trimmed.all { Character.isDigit(it) }) {
            return LocalDateTime.ofInstant(Instant.ofEpochMilli(trimmed.toLong()), ZoneId.systemDefault())
        }
        for (formatter in DATE_TIME_FORMATS) {
            try {
                return LocalDateTime.parse(trimmed, formatter)
            } catch (ignored: DateTimeParseException) {
            }
        }
        for (formatter in DATE_FORMATS) {
            try {
                return LocalDate.parse(trimmed, formatter).atStartOfDay()
            } catch (ignored: DateTimeParseException) {
            }
        }
        throw IllegalArgumentException("无法解析日期时间: $text")
    }

    @JvmStatic
    fun parseDate(text: String?): Date? {
        val dateTime = parseLocalDateTime(text) ?: return null
        return Date.from(dateTime.atZone(ZoneId.systemDefault()).toInstant())
    }

    class LocalDateTimeDeserializer : JsonDeserializer<LocalDateTime>() {
        override fun deserialize(p: JsonParser, ctxt: DeserializationContext): LocalDateTime? =
            parseLocalDateTime(p.valueAsString)
    }

    class DateDeserializer : JsonDeserializer<Date>() {
        override fun deserialize(p: JsonParser, ctxt: DeserializationContext): Date? =
            parseDate(p.valueAsString)
    }
}