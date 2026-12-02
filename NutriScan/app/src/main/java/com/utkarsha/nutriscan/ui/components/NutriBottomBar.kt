package com.utkarsha.nutriscan.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.outlined.DateRange
import androidx.compose.material.icons.outlined.Insights
import androidx.compose.material.icons.outlined.Person
import androidx.compose.material.icons.outlined.QrCodeScanner
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.utkarsha.nutriscan.ui.theme.*

enum class NutriNavTab {
    HOME,
    HISTORY,
    SCAN,
    STATS,
    PROFILE
}

@Composable
fun NutriBottomBar(
    currentTab: NutriNavTab,
    onTabSelected: (NutriNavTab) -> Unit,
    onScanClicked: () -> Unit,
    modifier: Modifier = Modifier
) {
    Box(
        modifier = modifier
            .fillMaxWidth()
            .height(84.dp)
    ) {
        // Bottom Bar Surface
        Surface(
            modifier = Modifier
                .fillMaxWidth()
                .height(68.dp)
                .align(Alignment.BottomCenter)
                .shadow(elevation = 16.dp, shape = RoundedCornerShape(topStart = 24.dp, topEnd = 24.dp)),
            color = NutriCardSurface,
            shape = RoundedCornerShape(topStart = 24.dp, topEnd = 24.dp)
        ) {
            Row(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(horizontal = 12.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceAround
            ) {
                // Tab 1: Home
                NavTabItem(
                    label = "Home",
                    icon = Icons.Filled.Home,
                    isSelected = currentTab == NutriNavTab.HOME,
                    onClick = { onTabSelected(NutriNavTab.HOME) }
                )

                // Tab 2: History
                NavTabItem(
                    label = "History",
                    icon = Icons.Outlined.DateRange,
                    isSelected = currentTab == NutriNavTab.HISTORY,
                    onClick = { onTabSelected(NutriNavTab.HISTORY) }
                )

                // Space for Center Raised Button
                Spacer(modifier = Modifier.width(60.dp))

                // Tab 3: Stats / Insights
                NavTabItem(
                    label = "Insights",
                    icon = Icons.Outlined.Insights,
                    isSelected = currentTab == NutriNavTab.STATS,
                    onClick = { onTabSelected(NutriNavTab.STATS) }
                )

                // Tab 4: Profile
                NavTabItem(
                    label = "Profile",
                    icon = Icons.Outlined.Person,
                    isSelected = currentTab == NutriNavTab.PROFILE,
                    onClick = { onTabSelected(NutriNavTab.PROFILE) }
                )
            }
        }

        // Center Raised Floating Scan Button with Camera/Barcode Icon
        FloatingScanButton(
            onClick = onScanClicked,
            modifier = Modifier.align(Alignment.TopCenter)
        )
    }
}

@Composable
fun NavTabItem(
    label: String,
    icon: ImageVector,
    isSelected: Boolean,
    onClick: () -> Unit
) {
    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center,
        modifier = Modifier
            .clip(RoundedCornerShape(12.dp))
            .clickable(onClick = onClick)
            .padding(horizontal = 12.dp, vertical = 6.dp)
    ) {
        Icon(
            imageVector = icon,
            contentDescription = label,
            tint = if (isSelected) NutriGreenPrimary else NutriTextMuted,
            modifier = Modifier.size(22.dp)
        )
        Spacer(modifier = Modifier.height(2.dp))
        Text(
            text = label,
            fontSize = 10.sp,
            fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium,
            color = if (isSelected) NutriGreenPrimary else NutriTextMuted
        )
    }
}

@Composable
fun FloatingScanButton(
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Box(
        contentAlignment = Alignment.Center,
        modifier = modifier
            .size(62.dp)
            .shadow(
                elevation = 10.dp,
                shape = CircleShape,
                ambientColor = NutriGreenPrimary,
                spotColor = NutriGreenPrimary
            )
            .background(NutriBackground, CircleShape)
            .padding(4.dp)
    ) {
        Button(
            onClick = onClick,
            shape = CircleShape,
            colors = ButtonDefaults.buttonColors(
                containerColor = NutriGreenPrimary,
                contentColor = Color.White
            ),
            contentPadding = PaddingValues(0.dp),
            modifier = Modifier.fillMaxSize()
        ) {
            Icon(
                imageVector = Icons.Outlined.QrCodeScanner,
                contentDescription = "Scan",
                modifier = Modifier.size(28.dp),
                tint = Color.White
            )
        }
    }
}
