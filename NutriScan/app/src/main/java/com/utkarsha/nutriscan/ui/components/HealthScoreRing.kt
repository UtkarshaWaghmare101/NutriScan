package com.utkarsha.nutriscan.ui.components

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.size
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.utkarsha.nutriscan.ui.theme.*

/**
 * Standardized NutriScan Score Design Tokens & Accessibility Shapes:
 * - score.good (>= 70): Green (NutriGreenPrimary) + Checkmark symbol '✓'
 * - score.warn (40..69): Amber (NutriAmberWarning) + Warning symbol '!'
 * - score.bad  (< 40):  Red (NutriRedAlert) + Cross symbol '✕'
 */
object ScoreThresholds {
    const val GOOD_MIN = 70
    const val WARN_MIN = 40

    fun isGood(score: Int): Boolean = score >= GOOD_MIN
    fun isWarn(score: Int): Boolean = score in WARN_MIN until GOOD_MIN
    fun isBad(score: Int): Boolean = score < WARN_MIN
}

fun getScoreColor(score: Int): Color {
    return when {
        ScoreThresholds.isGood(score) -> NutriGreenPrimary
        ScoreThresholds.isWarn(score) -> NutriAmberWarning
        else -> NutriRedAlert
    }
}

fun getScoreBgColor(score: Int): Color {
    return when {
        ScoreThresholds.isGood(score) -> NutriGreenBgLight
        ScoreThresholds.isWarn(score) -> NutriAmberBg
        else -> NutriRedBg
    }
}

fun getScoreTextColor(score: Int): Color {
    return when {
        ScoreThresholds.isGood(score) -> NutriGreenDeep
        ScoreThresholds.isWarn(score) -> NutriAmberText
        else -> NutriRedText
    }
}

/**
 * Non-color accessibility indicator to pair with color tier:
 * - Good: '✓' (Checkmark)
 * - Warn: '!' (Alert / Dash)
 * - Bad:  '✕' (Cross)
 */
fun getScoreAccessoryIcon(score: Int): String {
    return when {
        ScoreThresholds.isGood(score) -> "✓"
        ScoreThresholds.isWarn(score) -> "!"
        else -> "✕"
    }
}

fun getScoreLabel(score: Int): String {
    return when {
        ScoreThresholds.isGood(score) -> "Good"
        ScoreThresholds.isWarn(score) -> "Moderate"
        else -> "Risk"
    }
}

fun getScoreDotColor(score: Int, isFuture: Boolean = false, hasScans: Boolean = true): Color {
    if (isFuture || !hasScans) return Color(0xFFE5E7EB) // Neutral empty dot
    return when {
        ScoreThresholds.isGood(score) -> NutriEmeraldOptimal
        ScoreThresholds.isWarn(score) -> NutriAmberWarning
        else -> NutriRedAlert
    }
}

@Composable
fun HealthScoreRing(
    score: Int,
    maxScore: Int = 100,
    modifier: Modifier = Modifier,
    size: Dp = 100.dp,
    strokeWidth: Dp = 8.dp,
    trackColor: Color = Color(0x33FFFFFF),
    progressColor: Color = Color.White,
    textColor: Color = Color.White,
    subtitleColor: Color = Color(0xD9FFFFFF),
    showSubtitle: Boolean = true,
    fontSize: Int = 26
) {
    val sweepAngle = (score.coerceIn(0, maxScore).toFloat() / maxScore.toFloat()) * 360f
    val animatedSweep by animateFloatAsState(
        targetValue = sweepAngle,
        animationSpec = tween(durationMillis = 900),
        label = "ScoreRingProgress"
    )

    Box(
        contentAlignment = Alignment.Center,
        modifier = modifier.size(size)
    ) {
        Canvas(modifier = Modifier.size(size)) {
            // Track background
            drawCircle(
                color = trackColor,
                style = Stroke(width = strokeWidth.toPx(), cap = StrokeCap.Round)
            )
            // Progress arc
            drawArc(
                color = progressColor,
                startAngle = -90f,
                sweepAngle = animatedSweep,
                useCenter = false,
                style = Stroke(width = strokeWidth.toPx(), cap = StrokeCap.Round)
            )
        }

        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text(
                    text = "$score",
                    fontSize = fontSize.sp,
                    fontWeight = FontWeight.ExtraBold,
                    color = textColor,
                    lineHeight = (fontSize + 2).sp
                )
            }
            if (showSubtitle) {
                Text(
                    text = "${getScoreAccessoryIcon(score)} $score / $maxScore",
                    fontSize = 9.sp,
                    fontWeight = FontWeight.Bold,
                    color = subtitleColor
                )
            }
        }
    }
}
