package com.soy.common.json.validate

import com.soy.common.core.utils.StringUtils
import com.soy.common.json.utils.JsonUtils
import jakarta.validation.ConstraintValidator
import jakarta.validation.ConstraintValidatorContext

/**
 * JSON 格式校验器（对齐 RuoYi JsonPatternValidator）。
 */
class JsonPatternValidator : ConstraintValidator<JsonPattern, String> {

    private lateinit var jsonType: JsonType

    override fun initialize(annotation: JsonPattern) {
        jsonType = annotation.type
    }

    override fun isValid(value: String?, context: ConstraintValidatorContext): Boolean {
        if (StringUtils.isBlank(value)) {
            // 交给 @NotBlank 或 @NotNull 控制是否允许为空
            return true
        }
        return when (jsonType) {
            JsonType.ANY -> JsonUtils.isJson(value)
            JsonType.OBJECT -> JsonUtils.isJsonObject(value)
            JsonType.ARRAY -> JsonUtils.isJsonArray(value)
        }
    }
}