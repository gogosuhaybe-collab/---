package com.example.ui.jutsu

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.TextUnit
import androidx.compose.ui.unit.sp
import com.example.model.HandSeal
import kotlin.math.cos
import kotlin.math.sin

/**
 * Draws a stylized shinobi hand seal emblem combining geometric finger silhouette
 * cues with the seal's authentic Kanji symbol and chakra aura ring.
 */
@Composable
fun HandSealEmblem(
    seal: HandSeal,
    modifier: Modifier = Modifier,
    kanjiSize: TextUnit = 20.sp,
    isHighlighted: Boolean = false,
) {
    Box(modifier = modifier, contentAlignment = Alignment.Center) {
        Canvas(modifier = Modifier.fillMaxSize()) {
            val r = size.minDimension * 0.45f
            // Chakra aura glow
            drawCircle(
                brush = Brush.radialGradient(
                    colors = listOf(
                        seal.accentColor.copy(alpha = if (isHighlighted) 0.42f else 0.22f),
                        Color.Transparent,
                    ),
                    center = center,
                    radius = r * 1.15f,
                ),
                radius = r * 1.15f,
                center = center,
            )

            // Outer octagonal shinobi ring
            val ringPath = Path().apply {
                for (i in 0 until 8) {
                    val a = Math.toRadians(i * 45.0 + 22.5)
                    val px = center.x + (r * cos(a)).toFloat()
                    val py = center.y + (r * sin(a)).toFloat()
                    if (i == 0) moveTo(px, py) else lineTo(px, py)
                }
                close()
            }
            drawPath(
                path = ringPath,
                color = Color(0xFF141824),
            )
            drawPath(
                path = ringPath,
                color = seal.accentColor.copy(alpha = if (isHighlighted) 1f else 0.72f),
                style = Stroke(width = if (isHighlighted) 4f else 2.2f),
            )

            // Stylized crossed hand-finger silhouette cue in subtle background
            val palmW = r * 0.56f
            val palmH = r * 0.40f
            drawRoundRect(
                color = seal.accentColor.copy(alpha = 0.18f),
                topLeft = Offset(center.x - palmW / 2f, center.y - palmH / 2f + r * 0.12f),
                size = Size(palmW, palmH),
                cornerRadius = CornerRadius(6f, 6f),
            )

            // Distinct finger posture lines per seal
            val fingerColor = seal.accentColor.copy(alpha = 0.45f)
            when (seal) {
                HandSeal.TORA, HandSeal.HITSUJI -> {
                    // Two upright fingers (Tiger / Ram)
                    drawLine(
                        color = fingerColor,
                        start = Offset(center.x - r * 0.12f, center.y + r * 0.1f),
                        end = Offset(center.x - r * 0.12f, center.y - r * 0.55f),
                        strokeWidth = 4.5f,
                        cap = StrokeCap.Round,
                    )
                    drawLine(
                        color = fingerColor,
                        start = Offset(center.x + r * 0.12f, center.y + r * 0.1f),
                        end = Offset(center.x + r * 0.12f, center.y - r * 0.55f),
                        strokeWidth = 4.5f,
                        cap = StrokeCap.Round,
                    )
                }
                HandSeal.UMA -> {
                    // Triangle index fingers (Horse)
                    drawLine(
                        color = fingerColor,
                        start = Offset(center.x - r * 0.35f, center.y + r * 0.15f),
                        end = Offset(center.x, center.y - r * 0.52f),
                        strokeWidth = 4f,
                        cap = StrokeCap.Round,
                    )
                    drawLine(
                        color = fingerColor,
                        start = Offset(center.x + r * 0.35f, center.y + r * 0.15f),
                        end = Offset(center.x, center.y - r * 0.52f),
                        strokeWidth = 4f,
                        cap = StrokeCap.Round,
                    )
                }
                HandSeal.TORI -> {
                    // Winged V posture (Rooster)
                    drawLine(
                        color = fingerColor,
                        start = Offset(center.x, center.y + r * 0.1f),
                        end = Offset(center.x - r * 0.42f, center.y - r * 0.42f),
                        strokeWidth = 4f,
                        cap = StrokeCap.Round,
                    )
                    drawLine(
                        color = fingerColor,
                        start = Offset(center.x, center.y + r * 0.1f),
                        end = Offset(center.x + r * 0.42f, center.y - r * 0.42f),
                        strokeWidth = 4f,
                        cap = StrokeCap.Round,
                    )
                }
                else -> {
                    // Interlocked horizontal/vertical seal bars
                    drawLine(
                        color = fingerColor,
                        start = Offset(center.x - r * 0.45f, center.y),
                        end = Offset(center.x + r * 0.45f, center.y),
                        strokeWidth = 3.5f,
                        cap = StrokeCap.Round,
                    )
                    drawLine(
                        color = fingerColor,
                        start = Offset(center.x, center.y - r * 0.42f),
                        end = Offset(center.x, center.y + r * 0.42f),
                        strokeWidth = 3.5f,
                        cap = StrokeCap.Round,
                    )
                }
            }
        }

        Text(
            text = seal.kanji,
            color = Color.White,
            fontSize = kanjiSize,
            fontWeight = FontWeight.Bold,
        )
    }
}
