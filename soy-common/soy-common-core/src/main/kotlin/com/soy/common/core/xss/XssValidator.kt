package com.soy.common.core.xss

import com.soy.common.core.utils.StringUtils
import com.soy.common.core.utils.XssUtil
import jakarta.validation.ConstraintValidator
import jakarta.validation.ConstraintValidatorContext

/**
 * 自定义 XSS 校验注解实现（对齐 RuoYi XssValidator）。
 */
class XssValidator : ConstraintValidator<Xss, String> {

    override fun isValid(value: String?, context: ConstraintValidatorContext?): Boolean {
        if (StringUtils.isBlank(value)) {
            return true
        }
        return !XssUtil.containsHtmlTag(value!!)
    }
}