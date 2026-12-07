package com.example.ui.components

import android.graphics.Bitmap
import android.graphics.Canvas as AndroidCanvas
import android.graphics.Color as AndroidColor
import android.graphics.Paint as AndroidPaint
import android.graphics.Path as AndroidPath
import android.graphics.RadialGradient
import android.graphics.Shader
import androidx.compose.foundation.Canvas
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.rotate
import kotlin.math.cos
import kotlin.math.sin

enum class ShurikenEyeStyle(
    val id: String,
    val titleAr: String,
    val subtitleAr: String,
    val primaryColor: Color,
    val accentColor: Color,
) {
    FOUR_BLADE_SHURIKEN(
        id = "four_blade",
        titleAr = "شوريكان ناري",
        subtitleAr = "شفرات نينجا حادة دوارة",
        primaryColor = Color(0xFFE61E2A),
        accentColor = Color(0xFFFFC145),
    ),
    SHARINGAN_TOMOE(
        id = "sharingan_tomoe",
        titleAr = "شارينغان ثلاثي",
        subtitleAr = "عين الشارينغان الكلاسيكية",
        primaryColor = Color(0xFFE61E2A),
        accentColor = Color(0xFF111111),
    ),
    MANGEKYO_SHURIKEN(
        id = "mangekyo_shuriken",
        titleAr = "مانجيكيو شوريكان",
        subtitleAr = "دوامة الشفرات القرمزية",
        primaryColor = Color(0xFFD90429),
        accentColor = Color(0xFF0B0B0F),
    ),
    RINNEGAN_RIPPLE(
        id = "rinnegan",
        titleAr = "رينغان الأسطوري",
        subtitleAr = "حلقات التشاكرا البنفسجية",
        primaryColor = Color(0xFF9D4EDD),
        accentColor = Color(0xFFE0AAFF),
    ),
    SIX_STAR_SHURIKEN(
        id = "six_star",
        titleAr = "شوريكان النجم السداسي",
        subtitleAr = "ست شفرات ذهبية قرمزية",
        primaryColor = Color(0xFFFF5400),
        accentColor = Color(0xFFFFD166),
    ),
}

@Composable
fun ShurikenEyeBadge(
    style: ShurikenEyeStyle,
    rotationDegrees: Float,
    modifier: Modifier = Modifier,
    glowEnabled: Boolean = true,
) {
    Canvas(modifier = modifier) {
        drawShurikenEye(
            center = center,
            radius = size.minDimension * 0.44f,
            style = style,
            rotationDegrees = rotationDegrees,
            opacity = 1f,
            glowEnabled = glowEnabled,
        )
    }
}

fun DrawScope.drawShurikenEye(
    center: Offset,
    radius: Float,
    style: ShurikenEyeStyle,
    rotationDegrees: Float,
    opacity: Float = 0.92f,
    glowEnabled: Boolean = true,
) {
    if (radius <= 1f) return

    if (glowEnabled) {
        drawCircle(
            brush = Brush.radialGradient(
                colors = listOf(
                    style.primaryColor.copy(alpha = 0.55f * opacity),
                    style.primaryColor.copy(alpha = 0.18f * opacity),
                    Color.Transparent,
                ),
                center = center,
                radius = radius * 1.65f,
            ),
            radius = radius * 1.65f,
            center = center,
        )
    }

    // Outer dark iris rim
    drawCircle(
        color = Color(0xFF0A0A0E).copy(alpha = 0.95f * opacity),
        radius = radius,
        center = center,
    )

    // Luminous colored iris gradient
    val irisColors = when (style) {
        ShurikenEyeStyle.RINNEGAN_RIPPLE -> listOf(
            Color(0xFFC77DFF).copy(alpha = opacity),
            Color(0xFF7B2CBF).copy(alpha = opacity),
            Color(0xFF3C096C).copy(alpha = opacity),
        )
        ShurikenEyeStyle.SIX_STAR_SHURIKEN -> listOf(
            Color(0xFFFFB703).copy(alpha = opacity),
            Color(0xFFE61E2A).copy(alpha = opacity),
            Color(0xFF5A0912).copy(alpha = opacity),
        )
        else -> listOf(
            Color(0xFFFF3B47).copy(alpha = opacity),
            Color(0xFFD90429).copy(alpha = opacity),
            Color(0xFF4A040E).copy(alpha = opacity),
        )
    }

    drawCircle(
        brush = Brush.radialGradient(
            colors = irisColors,
            center = center,
            radius = radius * 0.94f,
        ),
        radius = radius * 0.92f,
        center = center,
    )

    rotate(degrees = rotationDegrees, pivot = center) {
        when (style) {
            ShurikenEyeStyle.FOUR_BLADE_SHURIKEN -> {
                drawFourBladeShurikenPattern(center, radius, opacity)
            }
            ShurikenEyeStyle.SHARINGAN_TOMOE -> {
                drawThreeTomoeSharinganPattern(center, radius, opacity)
            }
            ShurikenEyeStyle.MANGEKYO_SHURIKEN -> {
                drawMangekyoShurikenPattern(center, radius, opacity)
            }
            ShurikenEyeStyle.RINNEGAN_RIPPLE -> {
                drawRinneganPattern(center, radius, opacity)
            }
            ShurikenEyeStyle.SIX_STAR_SHURIKEN -> {
                drawSixPointShurikenPattern(center, radius, opacity)
            }
        }
    }

    // Specular highlight glint on upper-left of iris
    drawCircle(
        color = Color.White.copy(alpha = 0.35f * opacity),
        radius = radius * 0.11f,
        center = Offset(center.x - radius * 0.34f, center.y - radius * 0.34f),
    )

    // Crisp outer rim stroke
    drawCircle(
        color = Color(0xFF050507).copy(alpha = opacity),
        radius = radius * 0.93f,
        center = center,
        style = Stroke(width = (radius * 0.1f).coerceAtLeast(1.5f)),
    )
}

private fun DrawScope.drawFourBladeShurikenPattern(
    center: Offset,
    radius: Float,
    opacity: Float,
) {
    // Inner ring
    drawCircle(
        color = Color.Black.copy(alpha = 0.7f * opacity),
        radius = radius * 0.52f,
        center = center,
        style = Stroke(width = (radius * 0.06f).coerceAtLeast(1f)),
    )

    val bladePath = Path().apply {
        val outerR = radius * 0.92f
        val innerR = radius * 0.24f
        for (i in 0 until 4) {
            val angle = Math.toRadians((i * 90.0))
            val sideAngle1 = Math.toRadians((i * 90.0 + 36.0))
            val sideAngle2 = Math.toRadians((i * 90.0 - 36.0))
            val tip = Offset(
                center.x + (outerR * cos(angle)).toFloat(),
                center.y + (outerR * sin(angle)).toFloat(),
            )
            val shoulder1 = Offset(
                center.x + (innerR * 1.45f * cos(sideAngle1)).toFloat(),
                center.y + (innerR * 1.45f * sin(sideAngle1)).toFloat(),
            )
            val valley = Offset(
                center.x + (innerR * cos(Math.toRadians(i * 90.0 + 45.0))).toFloat(),
                center.y + (innerR * sin(Math.toRadians(i * 90.0 + 45.0))).toFloat(),
            )
            val shoulder2 = Offset(
                center.x + (innerR * 1.45f * cos(sideAngle2)).toFloat(),
                center.y + (innerR * 1.45f * sin(sideAngle2)).toFloat(),
            )
            if (i == 0) moveTo(shoulder2.x, shoulder2.y) else lineTo(shoulder2.x, shoulder2.y)
            lineTo(tip.x, tip.y)
            lineTo(shoulder1.x, shoulder1.y)
            lineTo(valley.x, valley.y)
        }
        close()
    }

    drawPath(
        path = bladePath,
        color = Color(0xFF0C0C10).copy(alpha = 0.94f * opacity),
    )
    drawPath(
        path = bladePath,
        color = Color(0xFFFFD166).copy(alpha = 0.75f * opacity),
        style = Stroke(width = (radius * 0.045f).coerceAtLeast(1f)),
    )

    // Center shuriken ring hole (glowing crimson/gold core)
    drawCircle(
        color = Color(0xFFFF4B55).copy(alpha = opacity),
        radius = radius * 0.16f,
        center = center,
    )
    drawCircle(
        color = Color.Black.copy(alpha = opacity),
        radius = radius * 0.08f,
        center = center,
    )
}

private fun DrawScope.drawThreeTomoeSharinganPattern(
    center: Offset,
    radius: Float,
    opacity: Float,
) {
    // Inner track ring
    val tomoeRingR = radius * 0.56f
    drawCircle(
        color = Color.Black.copy(alpha = 0.78f * opacity),
        radius = tomoeRingR,
        center = center,
        style = Stroke(width = (radius * 0.055f).coerceAtLeast(1f)),
    )

    // 3 Tomoe commas
    for (i in 0 until 3) {
        val deg = i * 120.0 - 90.0
        val rad = Math.toRadians(deg)
        val tCenter = Offset(
            center.x + (tomoeRingR * cos(rad)).toFloat(),
            center.y + (tomoeRingR * sin(rad)).toFloat(),
        )
        drawCircle(
            color = Color.Black.copy(alpha = 0.95f * opacity),
            radius = radius * 0.13f,
            center = tCenter,
        )
        // Curved tail of tomoe
        val tailAngle = Math.toRadians(deg + 70.0)
        val tailTip = Offset(
            tCenter.x + (radius * 0.22f * cos(tailAngle)).toFloat(),
            tCenter.y + (radius * 0.22f * sin(tailAngle)).toFloat(),
        )
        drawLine(
            color = Color.Black.copy(alpha = 0.95f * opacity),
            start = tCenter,
            end = tailTip,
            strokeWidth = (radius * 0.09f).coerceAtLeast(1.5f),
            cap = StrokeCap.Round,
        )
    }

    // Central pupil
    drawCircle(
        color = Color.Black.copy(alpha = opacity),
        radius = radius * 0.21f,
        center = center,
    )
}

private fun DrawScope.drawMangekyoShurikenPattern(
    center: Offset,
    radius: Float,
    opacity: Float,
) {
    for (i in 0 until 3) {
        val baseAngle = i * 120.0
        val blade = Path().apply {
            val a0 = Math.toRadians(baseAngle)
            val a1 = Math.toRadians(baseAngle + 35.0)
            val a2 = Math.toRadians(baseAngle + 95.0)
            val a3 = Math.toRadians(baseAngle + 55.0)
            val p0 = center
            val c1 = Offset(
                center.x + (radius * 0.75f * cos(a1)).toFloat(),
                center.y + (radius * 0.75f * sin(a1)).toFloat(),
            )
            val tip = Offset(
                center.x + (radius * 0.90f * cos(a2)).toFloat(),
                center.y + (radius * 0.90f * sin(a2)).toFloat(),
            )
            val c2 = Offset(
                center.x + (radius * 0.35f * cos(a3)).toFloat(),
                center.y + (radius * 0.35f * sin(a3)).toFloat(),
            )
            moveTo(p0.x, p0.y)
            quadraticTo(c1.x, c1.y, tip.x, tip.y)
            quadraticTo(c2.x, c2.y, p0.x + (radius * 0.15f * cos(a0)).toFloat(), p0.y + (radius * 0.15f * sin(a0)).toFloat())
            close()
        }
        drawPath(blade, color = Color(0xFF0A0A0E).copy(alpha = 0.95f * opacity))
    }

    drawCircle(
        color = Color(0xFFFF3B47).copy(alpha = opacity),
        radius = radius * 0.14f,
        center = center,
    )
    drawCircle(
        color = Color.Black.copy(alpha = opacity),
        radius = radius * 0.06f,
        center = center,
    )
}

private fun DrawScope.drawRinneganPattern(
    center: Offset,
    radius: Float,
    opacity: Float,
) {
    val rings = listOf(0.80f, 0.62f, 0.44f, 0.26f)
    rings.forEach { factor ->
        drawCircle(
            color = Color(0xFF1A0B2E).copy(alpha = 0.85f * opacity),
            radius = radius * factor,
            center = center,
            style = Stroke(width = (radius * 0.055f).coerceAtLeast(1f)),
        )
    }
    drawCircle(
        color = Color(0xFF120621).copy(alpha = opacity),
        radius = radius * 0.12f,
        center = center,
    )
}

private fun DrawScope.drawSixPointShurikenPattern(
    center: Offset,
    radius: Float,
    opacity: Float,
) {
    val starPath = Path().apply {
        val points = 6
        val outerR = radius * 0.91f
        val innerR = radius * 0.36f
        for (i in 0 until points * 2) {
            val r = if (i % 2 == 0) outerR else innerR
            val angle = Math.toRadians(i * 30.0 - 90.0)
            val x = center.x + (r * cos(angle)).toFloat()
            val y = center.y + (r * sin(angle)).toFloat()
            if (i == 0) moveTo(x, y) else lineTo(x, y)
        }
        close()
    }
    drawPath(starPath, color = Color(0xFF12090A).copy(alpha = 0.92f * opacity))
    drawPath(
        starPath,
        color = Color(0xFFFFC145).copy(alpha = 0.85f * opacity),
        style = Stroke(width = (radius * 0.045f).coerceAtLeast(1f)),
    )
    drawCircle(
        color = Color(0xFFFFC145).copy(alpha = opacity),
        radius = radius * 0.17f,
        center = center,
    )
    drawCircle(
        color = Color.Black.copy(alpha = opacity),
        radius = radius * 0.08f,
        center = center,
    )
}

/**
 * Renders the enchanted Shuriken eyes directly onto a copy of [sourceBitmap]
 * for saving to gallery or sharing.
 */
fun renderEnchantedBitmap(
    sourceBitmap: Bitmap,
    leftEyeNorm: Offset?,
    rightEyeNorm: Offset?,
    eyeRadiusRatio: Float,
    style: ShurikenEyeStyle,
    rotationDegrees: Float,
    opacity: Float,
    glowEnabled: Boolean,
): Bitmap {
    val output = sourceBitmap.copy(Bitmap.Config.ARGB_8888, true)
    val canvas = AndroidCanvas(output)
    val minDim = minOf(output.width, output.height).toFloat()
    val eyeRadius = minDim * eyeRadiusRatio

    listOfNotNull(leftEyeNorm, rightEyeNorm).forEach { norm ->
        val cx = norm.x * output.width
        val cy = norm.y * output.height
        drawAndroidShurikenEye(
            canvas = canvas,
            cx = cx,
            cy = cy,
            radius = eyeRadius,
            style = style,
            rotationDegrees = rotationDegrees,
            opacity = opacity,
            glowEnabled = glowEnabled,
        )
    }
    return output
}

private fun drawAndroidShurikenEye(
    canvas: AndroidCanvas,
    cx: Float,
    cy: Float,
    radius: Float,
    style: ShurikenEyeStyle,
    rotationDegrees: Float,
    opacity: Float,
    glowEnabled: Boolean,
) {
    val alphaInt = (opacity * 255).toInt().coerceIn(0, 255)
    val paint = AndroidPaint(AndroidPaint.ANTI_ALIAS_FLAG)

    if (glowEnabled) {
        val baseColor = when (style) {
            ShurikenEyeStyle.RINNEGAN_RIPPLE -> AndroidColor.rgb(157, 78, 221)
            ShurikenEyeStyle.SIX_STAR_SHURIKEN -> AndroidColor.rgb(255, 84, 0)
            else -> AndroidColor.rgb(230, 30, 42)
        }
        val glowColor = AndroidColor.argb(
            (alphaInt * 0.55f).toInt(),
            AndroidColor.red(baseColor),
            AndroidColor.green(baseColor),
            AndroidColor.blue(baseColor),
        )
        paint.shader = RadialGradient(
            cx,
            cy,
            radius * 1.65f,
            intArrayOf(glowColor, AndroidColor.TRANSPARENT),
            floatArrayOf(0.25f, 1f),
            Shader.TileMode.CLAMP,
        )
        canvas.drawCircle(cx, cy, radius * 1.65f, paint)
        paint.shader = null
    }

    // Dark iris base
    paint.style = AndroidPaint.Style.FILL
    paint.color = AndroidColor.argb(alphaInt, 10, 10, 14)
    canvas.drawCircle(cx, cy, radius, paint)

    // Iris gradient
    val innerC = when (style) {
        ShurikenEyeStyle.RINNEGAN_RIPPLE -> AndroidColor.argb(alphaInt, 199, 125, 255)
        ShurikenEyeStyle.SIX_STAR_SHURIKEN -> AndroidColor.argb(alphaInt, 255, 183, 3)
        else -> AndroidColor.argb(alphaInt, 255, 59, 71)
    }
    val outerC = when (style) {
        ShurikenEyeStyle.RINNEGAN_RIPPLE -> AndroidColor.argb(alphaInt, 60, 9, 108)
        ShurikenEyeStyle.SIX_STAR_SHURIKEN -> AndroidColor.argb(alphaInt, 90, 9, 18)
        else -> AndroidColor.argb(alphaInt, 74, 4, 14)
    }
    paint.shader = RadialGradient(
        cx,
        cy,
        radius * 0.92f,
        innerC,
        outerC,
        Shader.TileMode.CLAMP,
    )
    canvas.drawCircle(cx, cy, radius * 0.92f, paint)
    paint.shader = null

    canvas.save()
    canvas.rotate(rotationDegrees, cx, cy)
    when (style) {
        ShurikenEyeStyle.FOUR_BLADE_SHURIKEN -> {
            val path = AndroidPath()
            val outerR = radius * 0.92f
            val innerR = radius * 0.24f
            for (i in 0 until 4) {
                val angle = Math.toRadians(i * 90.0)
                val side1 = Math.toRadians(i * 90.0 + 36.0)
                val side2 = Math.toRadians(i * 90.0 - 36.0)
                val valleyA = Math.toRadians(i * 90.0 + 45.0)
                val sx2 = cx + (innerR * 1.45f * cos(side2)).toFloat()
                val sy2 = cy + (innerR * 1.45f * sin(side2)).toFloat()
                if (i == 0) path.moveTo(sx2, sy2) else path.lineTo(sx2, sy2)
                path.lineTo(cx + (outerR * cos(angle)).toFloat(), cy + (outerR * sin(angle)).toFloat())
                path.lineTo(cx + (innerR * 1.45f * cos(side1)).toFloat(), cy + (innerR * 1.45f * sin(side1)).toFloat())
                path.lineTo(cx + (innerR * cos(valleyA)).toFloat(), cy + (innerR * sin(valleyA)).toFloat())
            }
            path.close()
            paint.color = AndroidColor.argb(alphaInt, 12, 12, 16)
            canvas.drawPath(path, paint)
            paint.style = AndroidPaint.Style.STROKE
            paint.strokeWidth = (radius * 0.045f).coerceAtLeast(1.5f)
            paint.color = AndroidColor.argb((alphaInt * 0.8f).toInt(), 255, 209, 102)
            canvas.drawPath(path, paint)
            paint.style = AndroidPaint.Style.FILL
            paint.color = AndroidColor.argb(alphaInt, 255, 75, 85)
            canvas.drawCircle(cx, cy, radius * 0.16f, paint)
            paint.color = AndroidColor.argb(alphaInt, 0, 0, 0)
            canvas.drawCircle(cx, cy, radius * 0.08f, paint)
        }
        ShurikenEyeStyle.SHARINGAN_TOMOE -> {
            val ringR = radius * 0.56f
            paint.style = AndroidPaint.Style.STROKE
            paint.strokeWidth = (radius * 0.055f).coerceAtLeast(1.5f)
            paint.color = AndroidColor.argb((alphaInt * 0.8f).toInt(), 0, 0, 0)
            canvas.drawCircle(cx, cy, ringR, paint)
            paint.style = AndroidPaint.Style.FILL
            paint.color = AndroidColor.argb(alphaInt, 0, 0, 0)
            for (i in 0 until 3) {
                val deg = i * 120.0 - 90.0
                val rad = Math.toRadians(deg)
                val tx = cx + (ringR * cos(rad)).toFloat()
                val ty = cy + (ringR * sin(rad)).toFloat()
                canvas.drawCircle(tx, ty, radius * 0.13f, paint)
                val tailA = Math.toRadians(deg + 70.0)
                paint.strokeWidth = (radius * 0.09f).coerceAtLeast(2f)
                paint.strokeCap = AndroidPaint.Cap.ROUND
                canvas.drawLine(
                    tx,
                    ty,
                    tx + (radius * 0.22f * cos(tailA)).toFloat(),
                    ty + (radius * 0.22f * sin(tailA)).toFloat(),
                    paint,
                )
            }
            canvas.drawCircle(cx, cy, radius * 0.21f, paint)
        }
        ShurikenEyeStyle.MANGEKYO_SHURIKEN -> {
            paint.style = AndroidPaint.Style.FILL
            paint.color = AndroidColor.argb(alphaInt, 10, 10, 14)
            for (i in 0 until 3) {
                val base = i * 120.0
                val p = AndroidPath()
                val a0 = Math.toRadians(base)
                val a1 = Math.toRadians(base + 35.0)
                val a2 = Math.toRadians(base + 95.0)
                val a3 = Math.toRadians(base + 55.0)
                p.moveTo(cx, cy)
                p.quadTo(
                    cx + (radius * 0.75f * cos(a1)).toFloat(),
                    cy + (radius * 0.75f * sin(a1)).toFloat(),
                    cx + (radius * 0.90f * cos(a2)).toFloat(),
                    cy + (radius * 0.90f * sin(a2)).toFloat(),
                )
                p.quadTo(
                    cx + (radius * 0.35f * cos(a3)).toFloat(),
                    cy + (radius * 0.35f * sin(a3)).toFloat(),
                    cx + (radius * 0.15f * cos(a0)).toFloat(),
                    cy + (radius * 0.15f * sin(a0)).toFloat(),
                )
                p.close()
                canvas.drawPath(p, paint)
            }
            paint.color = AndroidColor.argb(alphaInt, 255, 59, 71)
            canvas.drawCircle(cx, cy, radius * 0.14f, paint)
            paint.color = AndroidColor.argb(alphaInt, 0, 0, 0)
            canvas.drawCircle(cx, cy, radius * 0.06f, paint)
        }
        ShurikenEyeStyle.RINNEGAN_RIPPLE -> {
            paint.style = AndroidPaint.Style.STROKE
            paint.strokeWidth = (radius * 0.055f).coerceAtLeast(1.5f)
            paint.color = AndroidColor.argb((alphaInt * 0.85f).toInt(), 26, 11, 46)
            listOf(0.80f, 0.62f, 0.44f, 0.26f).forEach { factor ->
                canvas.drawCircle(cx, cy, radius * factor, paint)
            }
            paint.style = AndroidPaint.Style.FILL
            paint.color = AndroidColor.argb(alphaInt, 18, 6, 33)
            canvas.drawCircle(cx, cy, radius * 0.12f, paint)
        }
        ShurikenEyeStyle.SIX_STAR_SHURIKEN -> {
            val star = AndroidPath()
            for (i in 0 until 12) {
                val r = if (i % 2 == 0) radius * 0.91f else radius * 0.36f
                val a = Math.toRadians(i * 30.0 - 90.0)
                val x = cx + (r * cos(a)).toFloat()
                val y = cy + (r * sin(a)).toFloat()
                if (i == 0) star.moveTo(x, y) else star.lineTo(x, y)
            }
            star.close()
            paint.style = AndroidPaint.Style.FILL
            paint.color = AndroidColor.argb(alphaInt, 18, 9, 10)
            canvas.drawPath(star, paint)
            paint.style = AndroidPaint.Style.STROKE
            paint.strokeWidth = (radius * 0.045f).coerceAtLeast(1.5f)
            paint.color = AndroidColor.argb((alphaInt * 0.85f).toInt(), 255, 193, 69)
            canvas.drawPath(star, paint)
            paint.style = AndroidPaint.Style.FILL
            paint.color = AndroidColor.argb(alphaInt, 255, 193, 69)
            canvas.drawCircle(cx, cy, radius * 0.17f, paint)
            paint.color = AndroidColor.argb(alphaInt, 0, 0, 0)
            canvas.drawCircle(cx, cy, radius * 0.08f, paint)
        }
    }
    canvas.restore()

    // Specular highlight & border
    paint.style = AndroidPaint.Style.FILL
    paint.color = AndroidColor.argb((alphaInt * 0.35f).toInt(), 255, 255, 255)
    canvas.drawCircle(cx - radius * 0.34f, cy - radius * 0.34f, radius * 0.11f, paint)

    paint.style = AndroidPaint.Style.STROKE
    paint.strokeWidth = (radius * 0.1f).coerceAtLeast(1.5f)
    paint.color = AndroidColor.argb(alphaInt, 5, 5, 7)
    canvas.drawCircle(cx, cy, radius * 0.93f, paint)
}
