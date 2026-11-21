package com.soy.common.json.utils

import cn.hutool.core.lang.Dict
import com.fasterxml.jackson.core.type.TypeReference
import com.fasterxml.jackson.databind.JsonNode
import com.fasterxml.jackson.databind.ObjectMapper
import com.fasterxml.jackson.databind.node.ObjectNode
import com.soy.common.core.utils.StringUtils
import io.quarkus.arc.Arc

/**
 * JSON 工具类（对齐 RuoYi JsonUtils，适配 Jackson 2 + Quarkus Arc）。
 */
object JsonUtils {

    private val MAPPER: ObjectMapper by lazy {
        Arc.container().instance(ObjectMapper::class.java).get()
    }

    @JvmStatic
    fun getObjectMapper(): ObjectMapper = MAPPER

    @JvmStatic
    fun toJsonString(obj: Any?): String? {
        if (obj == null) {
            return null
        }
        return MAPPER.writeValueAsString(obj)
    }

    @JvmStatic
    fun <T> parseObject(text: String?, clazz: Class<T>): T? {
        if (StringUtils.isEmpty(text)) {
            return null
        }
        return MAPPER.readValue(text, clazz)
    }

    @JvmStatic
    fun <T> parseObject(bytes: ByteArray?, clazz: Class<T>): T? {
        if (bytes == null || bytes.isEmpty()) {
            return null
        }
        return MAPPER.readValue(bytes, clazz)
    }

    @JvmStatic
    fun <T> parseObject(text: String?, typeReference: TypeReference<T>): T? {
        if (StringUtils.isBlank(text)) {
            return null
        }
        return MAPPER.readValue(text, typeReference)
    }

    @JvmStatic
    fun parseMap(text: String?): Dict? {
        if (StringUtils.isBlank(text)) {
            return null
        }
        return MAPPER.readValue(text, Dict::class.java)
    }

    @JvmStatic
    fun parseArrayMap(text: String?): List<Dict>? {
        if (StringUtils.isBlank(text)) {
            return null
        }
        val type = MAPPER.typeFactory.constructCollectionType(List::class.java, Dict::class.java)
        return MAPPER.readValue<List<Dict>>(text, type)
    }

    @JvmStatic
    fun <T> parseArray(text: String?, clazz: Class<T>): List<T> {
        if (StringUtils.isEmpty(text)) {
            return ArrayList()
        }
        val type = MAPPER.typeFactory.constructCollectionType(List::class.java, clazz)
        return MAPPER.readValue<List<T>>(text, type)
    }

    @JvmStatic
    fun toJsonStringExcludeFields(obj: Any?, vararg fieldNames: String): String? {
        if (obj == null) {
            return null
        }
        val node = MAPPER.valueToTree<JsonNode>(obj)
        removeFields(node, *fieldNames)
        return toJsonString(node)
    }

    @JvmStatic
    fun removeFields(node: JsonNode?, vararg fieldNames: String): JsonNode? {
        if (node == null || fieldNames.isEmpty()) {
            return node
        }
        if (node.isObject) {
            val objectNode = node as ObjectNode
            for (fieldName in fieldNames) {
                if (StringUtils.isNotBlank(fieldName)) {
                    objectNode.remove(fieldName)
                }
            }
        }
        for (child in node) {
            removeFields(child, *fieldNames)
        }
        return node
    }

    @JvmStatic
    fun isJson(str: String?): Boolean {
        val node = readTreeQuietly(str)
        return node != null && (node.isObject || node.isArray)
    }

    @JvmStatic
    fun isJsonObject(str: String?): Boolean {
        val node = readTreeQuietly(str)
        return node != null && node.isObject
    }

    @JvmStatic
    fun isJsonArray(str: String?): Boolean {
        if (StringUtils.isBlank(str)) {
            return false
        }
        val node = readTreeQuietly(str)
        return node != null && node.isArray
    }

    private fun readTreeQuietly(str: String?): JsonNode? {
        if (StringUtils.isBlank(str)) {
            return null
        }
        return try {
            MAPPER.readTree(str)
        } catch (e: Exception) {
            null
        }
    }
}