package com.nutriscan.app.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.nutriscan.app.data.UserMedicalProfile
import com.nutriscan.app.ui.theme.LocalNutriColors

@Composable
fun AboutScreen(
    userProfile: UserMedicalProfile,
    onProfileChange: (UserMedicalProfile) -> Unit,
    isDarkMode: Boolean,
    onToggleDarkMode: (Boolean) -> Unit
) {
    val colors = LocalNutriColors.current

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .padding(horizontal = 16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        item { Spacer(modifier = Modifier.height(8.dp)) }

        // Header Title
        item {
            Text(
                text = "Settings & About",
                fontSize = 22.sp,
                fontWeight = FontWeight.ExtraBold,
                color = colors.textPrimary
            )
            Text(
                text = "Theme preferences, health bio-profile & integrity checks",
                fontSize = 13.sp,
                color = colors.textMuted
            )
        }

        // 1. DEDICATED APPEARANCE SECTION (Dark Mode Toggle as requested!)
        item {
            Card(
                shape = RoundedCornerShape(22.dp),
                colors = CardDefaults.cardColors(containerColor = colors.surface),
                border = androidx.compose.foundation.BorderStroke(1.5.dp, colors.accentEmerald.copy(alpha = 0.5f))
            ) {
                Column(modifier = Modifier.padding(18.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Box(
                                modifier = Modifier
                                    .size(42.dp)
                                    .clip(CircleShape)
                                    .background(colors.accentEmerald.copy(alpha = 0.15f)),
                                contentAlignment = Alignment.Center
                            ) {
                                Text(if (isDarkMode) "🌙" else "☀️", fontSize = 20.sp)
                            }
                            Spacer(modifier = Modifier.width(12.dp))
                            Column {
                                Text(
                                    text = "Appearance",
                                    fontSize = 16.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = colors.textPrimary
                                )
                                Text(
                                    text = if (isDarkMode) "Obsidian Dark Mode Active" else "Crisp Light Mode Active",
                                    fontSize = 12.sp,
                                    color = colors.accentEmerald,
                                    fontWeight = FontWeight.SemiBold
                                )
                            }
                        }

                        // Interactive Dark Mode Toggle Switch
                        Switch(
                            checked = isDarkMode,
                            onCheckedChange = { onToggleDarkMode(it) },
                            colors = SwitchDefaults.colors(
                                checkedThumbColor = Color.White,
                                checkedTrackColor = colors.accentEmerald,
                                uncheckedThumbColor = Color.White,
                                uncheckedTrackColor = colors.cardBorder
                            )
                        )
                    }

                    Spacer(modifier = Modifier.height(10.dp))
                    Text(
                        text = "Toggle between high-contrast dark graphite and clean light daylight interface.",
                        fontSize = 12.sp,
                        color = colors.textMuted
                    )
                }
            }
        }

        // 2. Personal Health Matrix
        item {
            Card(
                shape = RoundedCornerShape(20.dp),
                colors = CardDefaults.cardColors(containerColor = colors.surface),
                border = androidx.compose.foundation.BorderStroke(1.dp, colors.cardBorder)
            ) {
                Column(modifier = Modifier.padding(18.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Text("🛡️", fontSize = 16.sp)
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = "Health Bio-Filters",
                            fontSize = 15.sp,
                            fontWeight = FontWeight.Bold,
                            color = colors.textPrimary
                        )
                    }
                    Text(
                        text = "Configures real-time C++ rule evaluations against all scanned foods.",
                        fontSize = 12.sp,
                        color = colors.textMuted
                    )

                    Spacer(modifier = Modifier.height(14.dp))

                    ProfileSwitchRow("Diabetic Mode", userProfile.isDiabetic) {
                        onProfileChange(userProfile.copy(isDiabetic = it))
                    }
                    ProfileSwitchRow("Hypertension (DASH) Mode", userProfile.isHypertensive) {
                        onProfileChange(userProfile.copy(isHypertensive = it))
                    }
                    ProfileSwitchRow("Celiac (Gluten-Free)", userProfile.isCeliac) {
                        onProfileChange(userProfile.copy(isCeliac = it))
                    }
                    ProfileSwitchRow("Strict Vegan", userProfile.isVegan) {
                        onProfileChange(userProfile.copy(isVegan = it))
                    }

                    Spacer(modifier = Modifier.height(10.dp))
                    HorizontalDivider(color = colors.cardBorder, thickness = 1.dp)
                    Spacer(modifier = Modifier.height(10.dp))

                    Text(
                        text = "Active Medicine Cabinet: ${userProfile.activeMedicines.joinToString(", ")}",
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Medium,
                        color = colors.accentEmerald
                    )
                }
            }
        }

        // 3. Security & Integrity Badge
        item {
            Card(
                shape = RoundedCornerShape(20.dp),
                colors = CardDefaults.cardColors(containerColor = colors.surface),
                border = androidx.compose.foundation.BorderStroke(1.dp, colors.cardBorder)
            ) {
                Column(modifier = Modifier.padding(18.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Text("🛡️", fontSize = 16.sp)
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = "C++ Native NDK Architecture",
                            fontSize = 15.sp,
                            fontWeight = FontWeight.Bold,
                            color = colors.textPrimary
                        )
                    }
                    Spacer(modifier = Modifier.height(8.dp))
                    Text(
                        text = "• Version: 5.0.1 (Release)\n• Vulnerability Shield: Active\n• AES-256 Health Data Vault\n• Zero Ads • 100% Free Public Resource",
                        fontSize = 12.sp,
                        color = colors.textSecondary,
                        lineHeight = 18.sp
                    )
                }
            }
        }

        // 4. Official Copyright Footer
        item {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 12.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Text(
                    text = "© 2026 NutriScan Inc. All rights reserved.",
                    fontSize = 11.sp,
                    fontWeight = FontWeight.Medium,
                    color = colors.textMuted
                )
                Text(
                    text = "Designed for Health Transparency & Open Data",
                    fontSize = 10.sp,
                    color = colors.textMuted
                )
            }
        }

        item { Spacer(modifier = Modifier.height(80.dp)) }
    }
}

@Composable
fun ProfileSwitchRow(
    title: String,
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit
) {
    val colors = LocalNutriColors.current
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 4.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(title, fontSize = 13.sp, color = colors.textPrimary)
        Switch(
            checked = checked,
            onCheckedChange = onCheckedChange,
            colors = SwitchDefaults.colors(
                checkedThumbColor = Color.White,
                checkedTrackColor = colors.accentEmerald,
                uncheckedThumbColor = Color.White,
                uncheckedTrackColor = colors.cardBorder
            )
        )
    }
}
