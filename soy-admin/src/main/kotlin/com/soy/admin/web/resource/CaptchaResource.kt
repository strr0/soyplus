package com.soy.admin.web.resource

import cn.dev33.satoken.annotation.SaIgnore
import cn.hutool.captcha.generator.CodeGenerator
import cn.hutool.captcha.generator.MathGenerator
import cn.hutool.captcha.generator.RandomGenerator
import cn.hutool.core.util.IdUtil
import com.soy.common.core.constant.Constants
import com.soy.common.core.constant.GlobalConstants
import com.soy.common.core.domain.R
import com.soy.common.redis.annotation.RateLimiter
import com.soy.common.redis.enums.LimitType
import com.soy.common.redis.utils.RedisUtils
import com.soy.common.web.core.CaptchaMathEvaluator
import com.soy.common.web.core.WaveAndCircleCaptcha
import jakarta.ws.rs.GET
import jakarta.ws.rs.Path
import jakarta.ws.rs.Produces
import jakarta.ws.rs.core.MediaType
import org.eclipse.microprofile.config.inject.ConfigProperty
import java.awt.Font
import java.time.Duration

/**
 * 验证码操作处理（对齐 RuoYi CaptchaController 的图片验证码部分）。
 *
 * 短信/邮箱验证码待后续阶段补充。
 */
@SaIgnore
@Path("/auth")
@Produces(MediaType.APPLICATION_JSON)
class CaptchaResource(
    @ConfigProperty(name = "captcha.enable", defaultValue = "true") private val enable: Boolean,
    @ConfigProperty(name = "captcha.type", defaultValue = "math") private val type: String,
    @ConfigProperty(name = "captcha.number-length", defaultValue = "1") private val numberLength: Int,
    @ConfigProperty(name = "captcha.char-length", defaultValue = "4") private val charLength: Int,
) {

    /**
     * 获取图片验证码。开关关闭时直接返回 captchaEnabled=false。
     */
    @GET
    @Path("/code")
    @RateLimiter(time = 60, count = 10, limitType = LimitType.IP)
    fun getCode(): R<CaptchaVo> {
        if (!enable) {
            return R.ok(CaptchaVo(false, null, null))
        }
        val uuid = IdUtil.simpleUUID()
        val verifyKey = GlobalConstants.CAPTCHA_CODE_KEY + uuid
        val generator: CodeGenerator = if ("math" == type) {
            MathGenerator(numberLength, false)
        } else {
            RandomGenerator(charLength)
        }
        val captcha = WaveAndCircleCaptcha(160, 60)
        captcha.setFont(Font("Arial", Font.BOLD, 45))
        captcha.setGenerator(generator)
        captcha.createCode()
        var code = captcha.getCode()
        if ("math" == type) {
            code = CaptchaMathEvaluator.evaluate(code)
        }
        RedisUtils.setCacheObject(verifyKey, code, Duration.ofMinutes(Constants.CAPTCHA_EXPIRATION.toLong()))
        return R.ok(CaptchaVo(true, uuid, captcha.getImageBase64()))
    }

    /**
     * 图片验证码响应对象（对齐 RuoYi CaptchaVo record）。
     */
    data class CaptchaVo(val captchaEnabled: Boolean, val uuid: String?, val img: String?)
}