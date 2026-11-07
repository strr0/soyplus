package com.soy.common.web.core

import cn.hutool.captcha.AbstractCaptcha
import cn.hutool.captcha.generator.CodeGenerator
import cn.hutool.captcha.generator.RandomGenerator
import cn.hutool.core.img.GraphicsUtil
import cn.hutool.core.img.ImgUtil
import cn.hutool.core.util.ObjectUtil
import cn.hutool.core.util.RandomUtil
import java.awt.BasicStroke
import java.awt.Color
import java.awt.Graphics
import java.awt.Graphics2D
import java.awt.Image
import java.awt.RenderingHints
import java.awt.image.BufferedImage
import java.util.concurrent.ThreadLocalRandom
import kotlin.math.max
import kotlin.math.min
import kotlin.math.sin

/**
 * 带干扰线、波浪和圆形干扰元素的验证码实现（对齐 RuoYi WaveAndCircleCaptcha）。
 *
 * 纯 AWT 渲染；native 下需注册字体与 java.awt 相关类（见 soy-admin NativeReflectionConfig）。
 */
class WaveAndCircleCaptcha : AbstractCaptcha {

    constructor(width: Int, height: Int) : this(width, height, 4)

    constructor(width: Int, height: Int, codeCount: Int) : this(width, height, codeCount, 6)

    constructor(width: Int, height: Int, codeCount: Int, interfereCount: Int) :
        this(width, height, RandomGenerator(codeCount), interfereCount)

    constructor(width: Int, height: Int, generator: CodeGenerator, interfereCount: Int) :
        super(width, height, generator, interfereCount)

    constructor(width: Int, height: Int, codeCount: Int, interfereCount: Int, size: Float) :
        super(width, height, RandomGenerator(codeCount), interfereCount, size)

    override fun createImage(code: String): Image {
        val image = BufferedImage(
            width,
            height,
            if (background == null) BufferedImage.TYPE_4BYTE_ABGR else BufferedImage.TYPE_INT_RGB
        )
        val g = ImgUtil.createGraphics(image, background)
        try {
            drawString(g, code)
            shear(g, width, height, ObjectUtil.defaultIfNull(background, Color.WHITE))
            drawInterfere(g)
        } finally {
            g.dispose()
        }
        return image
    }

    private fun drawString(g: Graphics2D, code: String) {
        g.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON)
        g.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_ON)
        if (textAlpha != null) {
            g.composite = textAlpha
        }
        GraphicsUtil.drawStringColourful(g, code, font, width, height)
    }

    private fun drawInterfere(g: Graphics2D) {
        val random = RandomUtil.getRandom()
        val circleCount = max(0, interfereCount - 1)
        for (i in 0 until circleCount) {
            g.color = ImgUtil.randomColor(random)
            val x = random.nextInt(width)
            val y = random.nextInt(height)
            val w = random.nextInt(height shr 1)
            val h = random.nextInt(height shr 1)
            g.drawOval(x, y, w, h)
        }
        if (interfereCount >= 1) {
            g.color = getRandomColor(120, 230, random)
            drawSmoothWave(g, random)
        }
    }

    private fun drawSmoothWave(g: Graphics2D, random: ThreadLocalRandom) {
        val amplitude = random.nextInt(8) + 5
        val wavelength = random.nextInt(40) + 30
        val phase = random.nextDouble() * Math.PI * 2
        val centerY = height / 2
        val verticalJitter = max(5, height / 6)
        val baseY = centerY - verticalJitter + random.nextInt(verticalJitter * 2)

        g.stroke = BasicStroke(2.5f)

        val xPoints = IntArray(width)
        val yPoints = IntArray(width)
        for (x in 0 until width) {
            var y = baseY + (amplitude * sin(x.toDouble() / wavelength * 2 * Math.PI + phase)).toInt()
            y = max(amplitude, min(y, height - amplitude))
            xPoints[x] = x
            yPoints[x] = y
        }
        g.drawPolyline(xPoints, yPoints, width)
    }

    private fun getRandomColor(min: Int, max: Int, random: ThreadLocalRandom): Color {
        val range = max - min
        return Color(min + random.nextInt(range), min + random.nextInt(range), min + random.nextInt(range))
    }

    private fun shear(g: Graphics, w1: Int, h1: Int, color: Color) {
        shearX(g, w1, h1, color)
        shearY(g, w1, h1, color)
    }

    private fun shearX(g: Graphics, w1: Int, h1: Int, color: Color) {
        val period = RandomUtil.randomInt(width)
        val frames = 1
        val phase = RandomUtil.randomInt(2)
        for (i in 0 until h1) {
            val d = (period shr 1).toDouble() * sin(i.toDouble() / period + (6.2831853071795862 * phase) / frames)
            g.copyArea(0, i, w1, 1, d.toInt(), 0)
            g.color = color
            g.drawLine(d.toInt(), i, 0, i)
            g.drawLine(d.toInt() + w1, i, w1, i)
        }
    }

    private fun shearY(g: Graphics, w1: Int, h1: Int, color: Color) {
        val period = RandomUtil.randomInt(height shr 1)
        val frames = 20
        val phase = 7
        for (i in 0 until w1) {
            val d = (period shr 1).toDouble() * sin(i.toDouble() / period + (6.2831853071795862 * phase) / frames)
            g.copyArea(i, 0, 1, h1, 0, d.toInt())
            g.color = color
            g.drawLine(i, d.toInt(), i, 0)
            g.drawLine(i, d.toInt() + h1, i, h1)
        }
    }
}