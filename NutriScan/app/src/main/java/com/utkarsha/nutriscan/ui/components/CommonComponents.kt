package com.utkarsha.nutriscan.ui.components

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.utkarsha.nutriscan.model.DayTimeline
import com.utkarsha.nutriscan.model.NutrientStatItem
import com.utkarsha.nutriscan.model.ProductScan
import com.utkarsha.nutriscan.ui.theme.*

@Composable
fun NutriCard(
    modifier: Modifier = Modifier,
    backgroundColor: Color = NutriCardSurface,
    cornerRadius: Dp = 24.dp,
    elevation: Dp = 4.dp,
    border: Color? = NutriCardBorder,
    content: @Composable ColumnScope.() -> Unit
) {
    Surface(
        modifier = modifier
            .fillMaxWidth()
            .shadow(elevation = elevation, shape = RoundedCornerShape(cornerRadius), ambientColor = Color(0x1A1C3014))
            .then(
                if (border != null) Modifier.border(1.dp, border, RoundedCornerShape(cornerRadius))
                else Modifier
            ),
        shape = RoundedCornerShape(cornerRadius),
        color = backgroundColor
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            content = content
        )
    }
}

@Composable
fun StatCard(
    title: String,
    value: String,
    badgeText: String,
    icon: ImageVector,
    iconBgColor: Color,
    iconTint: Color,
    badgeBgColor: Color,
    badgeTextColor: Color,
    onClick: (() -> Unit)? = null,
    modifier: Modifier = Modifier
) {
    Surface(
        modifier = modifier
            .shadow(elevation = 3.dp, shape = RoundedCornerShape(20.dp), ambientColor = Color(0x141C3014))
            .border(1.dp, NutriCardBorder, RoundedCornerShape(20.dp))
            .then(
                if (onClick != null) Modifier.clickable(onClick = onClick)
                else Modifier
            ),
        shape = RoundedCornerShape(20.dp),
        color = NutriCardSurface
    ) {
        Column(
            modifier = Modifier.padding(14.dp),
            verticalArrangement = Arrangement.SpaceBetween
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Box(
                    contentAlignment = Alignment.Center,
                    modifier = Modifier
                        .size(34.dp)
                        .background(iconBgColor, RoundedCornerShape(10.dp))
                ) {
                    Icon(
                        imageVector = icon,
                        contentDescription = null,
                        tint = iconTint,
                        modifier = Modifier.size(18.dp)
                    )
                }
                Surface(
                    shape = RoundedCornerShape(6.dp),
                    color = badgeBgColor
                ) {
                    Text(
                        text = badgeText,
                        fontSize = 10.sp,
                        fontWeight = FontWeight.Bold,
                        color = badgeTextColor,
                        modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                    )
                }
            }

            Spacer(modifier = Modifier.height(10.dp))

            Column {
                Text(
                    text = value,
                    fontSize = 22.sp,
                    fontWeight = FontWeight.ExtraBold,
                    color = NutriTextPrimary,
                    lineHeight = 24.sp
                )
                Text(
                    text = title,
                    fontSize = 11.sp,
                    fontWeight = FontWeight.Medium,
                    color = NutriTextSecondary
                )
            }
        }
    }
}

@Composable
fun ProductScanItemCard(
    scan: ProductScan,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Surface(
        modifier = modifier
            .fillMaxWidth()
            .clickable(onClick = onClick),
        shape = RoundedCornerShape(20.dp),
        color = NutriCardSurface,
        shadowElevation = 2.dp,
        border = androidx.compose.foundation.BorderStroke(1.dp, NutriCardBorder)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(12.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(12.dp),
                modifier = Modifier.weight(1f)
            ) {
                Box(
                    contentAlignment = Alignment.Center,
                    modifier = Modifier
                        .size(46.dp)
                        .background(getScoreBgColor(scan.score), RoundedCornerShape(14.dp))
                ) {
                    Text(text = scan.emoji, fontSize = 22.sp)
                }

                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = scan.name,
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold
                    )
                    Spacer(modifier = Modifier.height(2.dp))
                    Text(
                        text = scan.brandAndSize,
                        style = MaterialTheme.typography.bodyMedium,
                        color = if (scan.score < 50) NutriRedAlert else NutriTextSecondary,
                        maxLines = 1
                    )
                }
            }

            Spacer(modifier = Modifier.width(8.dp))

            Surface(
                shape = RoundedCornerShape(12.dp),
                color = getScoreBgColor(scan.score)
            ) {
                Text(
                    text = "${scan.score} / 100",
                    fontSize = 12.sp,
                    fontWeight = FontWeight.ExtraBold,
                    color = getScoreTextColor(scan.score),
                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                )
            }
        }
    }
}

@Composable
fun TimelineDaySelector(
    days: List<DayTimeline>,
    onDayClick: (DayTimeline) -> Unit,
    modifier: Modifier = Modifier
) {
    Surface(
        modifier = modifier
            .fillMaxWidth()
            .shadow(elevation = 2.dp, shape = RoundedCornerShape(20.dp))
            .border(1.dp, NutriCardBorder, RoundedCornerShape(20.dp)),
        shape = RoundedCornerShape(20.dp),
        color = NutriCardSurface
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(6.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            days.forEach { item ->
                val isSelected = item.isToday
                val dotColor = getScoreDotColor(item.score, item.isFuture)

                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    modifier = Modifier
                        .weight(1f)
                        .clip(RoundedCornerShape(14.dp))
                        .background(if (isSelected) NutriGreenPrimary else Color.Transparent)
                        .clickable(enabled = !item.isFuture) { onDayClick(item) }
                        .padding(vertical = 8.dp)
                ) {
                    Text(
                        text = if (isSelected) "Today" else item.dayOfWeek,
                        fontSize = 10.sp,
                        fontWeight = FontWeight.SemiBold,
                        color = if (isSelected) Color.White else NutriTextMuted
                    )
                    Spacer(modifier = Modifier.height(2.dp))
                    Text(
                        text = "${item.dateNumber}",
                        fontSize = 13.sp,
                        fontWeight = if (isSelected) FontWeight.ExtraBold else FontWeight.Bold,
                        color = if (isSelected) Color.White else if (item.isFuture) NutriTextMuted.copy(alpha = 0.4f) else NutriTextPrimary
                    )
                    Spacer(modifier = Modifier.height(4.dp))
                    // Recolor per day based on that day's score threshold: Green (70+), Amber (40-69), Red (<40)
                    Box(
                        modifier = Modifier
                            .size(6.dp)
                            .background(
                                color = if (isSelected) Color.White else dotColor,
                                shape = CircleShape
                            )
                    )
                }
            }
        }
    }
}

@Composable
fun Sparkline(
    points: List<Float>,
    lineColor: Color,
    modifier: Modifier = Modifier
) {
    Canvas(modifier = modifier) {
        if (points.size < 2) return@Canvas
        val width = size.width
        val height = size.height
        val min = points.minOrNull() ?: 0f
        val max = points.maxOrNull() ?: 1f
        val range = (max - min).coerceAtLeast(1f)

        val path = Path()
        val stepX = width / (points.size - 1)

        points.forEachIndexed { index, value ->
            val x = index * stepX
            val y = height - ((value - min) / range * height)
            if (index == 0) path.moveTo(x, y) else path.lineTo(x, y)
        }

        drawPath(
            path = path,
            color = lineColor,
            style = Stroke(width = 3.dp.toPx(), cap = StrokeCap.Round)
        )
    }
}

@Composable
fun RiskBarChart(
    items: List<NutrientStatItem>,
    modifier: Modifier = Modifier
) {
    Row(
        modifier = modifier
            .fillMaxWidth()
            .height(140.dp)
            .padding(horizontal = 4.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.Bottom
    ) {
        items.forEach { stat ->
            val barHeight = (stat.score.toFloat() / 100f) * 100
            val barColor = getScoreColor(stat.score)

            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.Bottom,
                modifier = Modifier.weight(1f)
            ) {
                Box(
                    modifier = Modifier
                        .width(18.dp)
                        .height(barHeight.dp)
                        .clip(RoundedCornerShape(topStart = 6.dp, topEnd = 6.dp))
                        .background(barColor)
                        .then(
                            if (stat.isToday) Modifier.border(2.dp, NutriGreenDark, RoundedCornerShape(topStart = 6.dp, topEnd = 6.dp))
                            else Modifier
                        )
                )
                Spacer(modifier = Modifier.height(6.dp))
                Text(
                    text = stat.day,
                    fontSize = 10.sp,
                    fontWeight = if (stat.isToday) FontWeight.ExtraBold else FontWeight.Medium,
                    color = if (stat.isToday) NutriTextPrimary else NutriTextSecondary
                )
            }
        }
    }
}
