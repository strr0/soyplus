package com.soy.common.satoken.json

import cn.dev33.satoken.exception.SaJsonConvertException
import cn.dev33.satoken.json.SaJsonTemplate
import com.fasterxml.jackson.core.JsonProcessingException
import com.fasterxml.jackson.databind.ObjectMapper

/**
 * Jackson 版 JSON 转换器（sa-token 1.46 接口）。
 */
class SaJsonTemplateForJackson(private val objectMapper: ObjectMapper) : SaJsonTemplate {

    override fun objectToJson(obj: Any?): String = try {
        objectMapper.writeValueAsString(obj)
    } catch (e: JsonProcessingException) {
        throw SaJsonConvertException(e)
    }

    override fun <T> jsonToObject(json: String?, classType: Class<T>): T = try {
        objectMapper.readValue(json, classType)
    } catch (e: JsonProcessingException) {
        throw SaJsonConvertException(e)
    }
}