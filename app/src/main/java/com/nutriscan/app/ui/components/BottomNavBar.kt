package com.nutriscan.app.ui.components

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.*
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.nutriscan.app.ui.theme.LocalNutriColors

enum class AppTab(val title: String) {
    HOME("Home"),
    INSIGHTS("Insights"),
    SCAN("Scan"),
    HISTORY("History"),
    PROFILE("Account"),
    ACCOUNT("Account"),
    // Backwards compatibility aliases
    MORE("Insights"),
    RECENT("History"),
    ABOUT("Account")
}

@Composable
fun NutriBottomBar(
    currentTab: AppTab,
    onTabSelected: (AppTab) -> Unit,
    onScanClick: () -> Unit,
    isVisible: Boolean = true
) {
    val colors = LocalNutriColors.current

    // Tabs mapping: 0=HOME, 1=INSIGHTS, 2=SCAN, 3=HISTORY, 4=ACCOUNT
    val activeIndex = when (currentTab) {
        AppTab.HOME -> 0
        AppTab.INSIGHTS, AppTab.MORE -> 1
        AppTab.SCAN -> 2
        AppTab.HISTORY, AppTab.RECENT -> 3
        AppTab.PROFILE, AppTab.ACCOUNT, AppTab.ABOUT -> 4
    }

    // Smooth hide on scroll down / show on scroll up
    val animatedOffsetY by animateDpAsState(
        targetValue = if (isVisible) 0.dp else 120.dp,
        animationSpec = spring(
            dampingRatio = Spring.DampingRatioNoBouncy,
            stiffness = Spring.StiffnessMedium
        ),
        label = "NavBarScrollOffset"
    )

    Box(
        modifier = Modifier
            .fillMaxWidth()
            .offset(y = animatedOffsetY)
            .padding(horizontal = 16.dp, vertical = 8.dp)
            .navigationBarsPadding(),
        contentAlignment = Alignment.BottomCenter
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(72.dp)
        ) {
            // Custom drawn background with permanent concave scoop in the center for the elevated FAB
            val navBgColor = colors.surfaceContainerLowest
            val navBorderColor = colors.cardBorder

            Canvas(
                modifier = Modifier
                    .fillMaxSize()
                    .shadow(
                        elevation = 14.dp,
                        shape = RoundedCornerShape(36.dp),
                        spotColor = Color.Black.copy(alpha = 0.14f),
                        ambientColor = Color.Black.copy(alpha = 0.08f)
                    )
            ) {
                val cornerRadius = 36.dp.toPx()
                val scoopCenter = size.width / 2f
                val scoopRadius = 46.dp.toPx()
                val scoopDepth = 36.dp.toPx()
                val shoulderMargin = 14.dp.toPx()

                val path = androidx.compose.ui.graphics.Path().apply {
                    // Start top-left
                    moveTo(cornerRadius, 0f)

                    // Line to scoop start
                    val scoopLeft = scoopCenter - scoopRadius - shoulderMargin
                    val scoopRight = scoopCenter + scoopRadius + shoulderMargin

                    lineTo(scoopLeft.coerceAtLeast(cornerRadius), 0f)

                    // Smooth concave cubic scoop down to cradle center
                    cubicTo(
                        scoopCenter - scoopRadius * 0.70f, 0f,
                        scoopCenter - scoopRadius * 0.45f, scoopDepth,
                        scoopCenter, scoopDepth
                    )
                    // Smooth concave cubic scoop up to right shoulder
                    cubicTo(
                        scoopCenter + scoopRadius * 0.45f, scoopDepth,
                        scoopCenter + scoopRadius * 0.70f, 0f,
                        scoopRight.coerceAtMost(size.width - cornerRadius), 0f
                    )

                    // Line to top-right
                    lineTo(size.width - cornerRadius, 0f)

                    // Top-right corner
                    arcTo(
                        rect = androidx.compose.ui.geometry.Rect(
                            size.width - 2 * cornerRadius, 0f,
                            size.width, 2 * cornerRadius
                        ),
                        startAngleDegrees = 270f,
                        sweepAngleDegrees = 90f,
                        forceMoveTo = false
                    )

                    // Right line to bottom-right
                    lineTo(size.width, size.height - cornerRadius)

                    // Bottom-right corner
                    arcTo(
                        rect = androidx.compose.ui.geometry.Rect(
                            size.width - 2 * cornerRadius, size.height - 2 * cornerRadius,
                            size.width, size.height
                        ),
                        startAngleDegrees = 0f,
                        sweepAngleDegrees = 90f,
                        forceMoveTo = false
                    )

                    // Bottom line
                    lineTo(cornerRadius, size.height)

                    // Bottom-left corner
                    arcTo(
                        rect = androidx.compose.ui.geometry.Rect(
                            0f, size.height - 2 * cornerRadius,
                            2 * cornerRadius, size.height
                        ),
                        startAngleDegrees = 90f,
                        sweepAngleDegrees = 90f,
                        forceMoveTo = false
                    )

                    // Left line to top-left
                    lineTo(0f, cornerRadius)

                    // Top-left corner
                    arcTo(
                        rect = androidx.compose.ui.geometry.Rect(
                            0f, 0f,
                            2 * cornerRadius, 2 * cornerRadius
                        ),
                        startAngleDegrees = 180f,
                        sweepAngleDegrees = 90f,
                        forceMoveTo = false
                    )
                    close()
                }

                drawPath(path = path, color = navBgColor)
                drawPath(
                    path = path,
                    color = navBorderColor,
                    style = androidx.compose.ui.graphics.drawscope.Stroke(width = 1.dp.toPx())
                )
            }

            // Navigation Items Row (5 tabs)
            Row(
                modifier = Modifier.fillMaxSize(),
                horizontalArrangement = Arrangement.SpaceEvenly,
                verticalAlignment = Alignment.CenterVertically
            ) {
                // Tab 0: Home
                NavBarItem(
                    icon = Icons.Outlined.Assignment,
                    label = "Home",
                    isSelected = activeIndex == 0,
                    onClick = { onTabSelected(AppTab.HOME) }
                )

                // Tab 1: Insights
                NavBarItem(
                    icon = Icons.Outlined.Eco,
                    label = "Insights",
                    isSelected = activeIndex == 1,
                    onClick = { onTabSelected(AppTab.INSIGHTS) }
                )

                // Tab 2: Center Scan slot (space for elevated FAB and label below)
                Column(
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxHeight()
                        .clickable(
                            interactionSource = remember { MutableInteractionSource() },
                            indication = null
                        ) { onScanClick() },
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.Bottom
                ) {
                    Text(
                        text = "Scan",
                        fontSize = 10.sp,
                        fontWeight = FontWeight.Bold,
                        color = Color(0xFF2E7D52),
                        modifier = Modifier.padding(bottom = 7.dp)
                    )
                }

                // Tab 3: History
                NavBarItem(
                    icon = Icons.Outlined.BookmarkBorder,
                    label = "History",
                    isSelected = activeIndex == 3,
                    onClick = { onTabSelected(AppTab.HISTORY) }
                )

                // Tab 4: Account
                NavBarItem(
                    icon = Icons.Outlined.Person,
                    label = "Account",
                    isSelected = activeIndex == 4,
                    onClick = { onTabSelected(AppTab.PROFILE) }
                )
            }

            // Permanently Elevated Center FAB Button
            Box(
                modifier = Modifier
                    .align(Alignment.TopCenter)
                    .offset(y = (-24).dp)
                    .size(58.dp)
                    .shadow(
                        elevation = 14.dp,
                        shape = CircleShape,
                        spotColor = Color(0xFF1E6E45).copy(alpha = 0.55f),
                        ambientColor = Color(0xFF1E6E45).copy(alpha = 0.35f)
                    )
                    .clip(CircleShape)
                    .background(
                        Brush.linearGradient(
                            colors = listOf(
                                Color(0xFF2E7D52),
                                Color(0xFF1B5E39)
                            )
                        )
                    )
                    .border(3.dp, colors.surfaceContainerLowest, CircleShape)
                    .clickable(
                        interactionSource = remember { MutableInteractionSource() },
                        indication = null
                    ) { onScanClick() },
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = Icons.Outlined.Spa,
                    contentDescription = "Scan",
                    tint = Color.White,
                    modifier = Modifier.size(28.dp)
                )
            }
        }
    }
}

@Composable
private fun RowScope.NavBarItem(
    icon: ImageVector,
    label: String,
    isSelected: Boolean,
    onClick: () -> Unit
) {
    val colors = LocalNutriColors.current
    val itemColor by animateColorAsState(
        targetValue = if (isSelected) Color(0xFF2E7D52) else colors.textMuted.copy(alpha = 0.65f),
        label = "NavItemColor"
    )
    val itemScale by animateFloatAsState(
        targetValue = if (isSelected) 1.08f else 1.0f,
        animationSpec = spring(dampingRatio = Spring.DampingRatioMediumBouncy),
        label = "NavItemScale"
    )

    Column(
        modifier = Modifier
            .weight(1f)
            .fillMaxHeight()
            .clickable(
                interactionSource = remember { MutableInteractionSource() },
                indication = null
            ) { onClick() }
            .padding(top = 8.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Icon(
            imageVector = icon,
            contentDescription = label,
            tint = itemColor,
            modifier = Modifier
                .size(22.dp)
                .scale(itemScale)
        )
        Spacer(modifier = Modifier.height(3.dp))
        Text(
            text = label,
            fontSize = 10.sp,
            fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium,
            color = itemColor,
            maxLines = 1
        )
        Spacer(modifier = Modifier.height(2.dp))
        // Subtle botanical dot indicator under active item
        Box(
            modifier = Modifier
                .size(4.dp)
                .clip(CircleShape)
                .background(if (isSelected) Color(0xFF2E7D52) else Color.Transparent)
        )
    }
}
