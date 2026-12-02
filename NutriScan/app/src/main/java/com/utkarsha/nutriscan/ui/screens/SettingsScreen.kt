package com.utkarsha.nutriscan.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material.icons.outlined.Lock
import androidx.compose.material.icons.outlined.Person
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.utkarsha.nutriscan.model.UserProfile
import com.utkarsha.nutriscan.ui.components.HealthSurveyForm
import com.utkarsha.nutriscan.ui.components.NutriCard
import com.utkarsha.nutriscan.ui.theme.*

@Composable
fun SettingsScreen(
    userProfile: UserProfile,
    onProfileUpdated: (UserProfile) -> Unit,
    onLogoutClicked: () -> Unit,
    modifier: Modifier = Modifier
) {
    var isEditingHealthProfile by remember { mutableStateOf(false) }

    if (isEditingHealthProfile) {
        HealthSurveyForm(
            initialProfile = userProfile,
            isFirstTimeOnboarding = false,
            onSaveProfile = { updated ->
                onProfileUpdated(updated)
                isEditingHealthProfile = false
            },
            onBackClicked = { isEditingHealthProfile = false },
            modifier = modifier
        )
    } else {
        LazyColumn(
            modifier = modifier
                .fillMaxSize()
                .background(NutriBackground)
                .padding(horizontal = 20.dp),
            contentPadding = PaddingValues(top = 20.dp, bottom = 100.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            // Header
            item {
                Text(
                    text = "Settings & Profile",
                    style = MaterialTheme.typography.headlineMedium,
                    fontWeight = FontWeight.ExtraBold
                )
            }

            // User Profile Card
            item {
                NutriCard(cornerRadius = 24.dp) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(14.dp)
                    ) {
                        Surface(
                            shape = RoundedCornerShape(16.dp),
                            color = NutriGreenBgLight,
                            border = androidx.compose.foundation.BorderStroke(2.dp, NutriGreenPrimary),
                            modifier = Modifier.size(52.dp)
                        ) {
                            Box(contentAlignment = Alignment.Center) {
                                Text(text = "AR", fontSize = 16.sp, fontWeight = FontWeight.ExtraBold, color = NutriGreenDeep)
                            }
                        }

                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = userProfile.name,
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.Bold
                            )
                            Text(
                                text = userProfile.email,
                                style = MaterialTheme.typography.bodyMedium,
                                color = NutriTextSecondary
                            )
                            Spacer(modifier = Modifier.height(2.dp))
                            Text(
                                text = "Goal: ${userProfile.primaryGoal.title}",
                                fontSize = 11.sp,
                                fontWeight = FontWeight.Bold,
                                color = NutriGreenDark
                            )
                        }
                    }
                }
            }

            // Health Profile Edit Action (Reuses Onboarding Survey)
            item {
                NutriCard(cornerRadius = 22.dp) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable { isEditingHealthProfile = true }
                            .padding(vertical = 4.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            Text(text = "🩺", fontSize = 20.sp)
                            Column {
                                Text(
                                    text = "Health Profile & Restrictions",
                                    style = MaterialTheme.typography.labelLarge,
                                    fontWeight = FontWeight.Bold
                                )
                                Text(
                                    text = "${userProfile.allergies.joinToString(", ")} • ${userProfile.dietaryPreference}",
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = NutriTextSecondary
                                )
                            }
                        }

                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.ArrowForward,
                            contentDescription = "Edit Profile",
                            tint = NutriGreenPrimary,
                            modifier = Modifier.size(18.dp)
                        )
                    }
                }
            }

            // Account & Preferences
            item {
                NutriCard(cornerRadius = 22.dp) {
                    Column(verticalArrangement = Arrangement.spacedBy(14.dp)) {
                        Text(
                            text = "Account & Preferences",
                            style = MaterialTheme.typography.titleSmall,
                            fontWeight = FontWeight.Bold
                        )

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(text = "Authentication", style = MaterialTheme.typography.bodyMedium)
                            Text(text = "Google Sign-In (Firebase)", fontSize = 11.sp, fontWeight = FontWeight.Bold, color = NutriGreenDeep)
                        }

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(text = "AI Scoring Engine", style = MaterialTheme.typography.bodyMedium)
                            Text(text = "Explainable v2.1 Active", fontSize = 11.sp, fontWeight = FontWeight.Bold, color = NutriEmeraldOptimal)
                        }
                    }
                }
            }

            // Sign Out Button
            item {
                Button(
                    onClick = onLogoutClicked,
                    shape = RoundedCornerShape(16.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = NutriRedBg,
                        contentColor = NutriRedText
                    ),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(48.dp)
                        .border(1.dp, NutriRedAlert.copy(alpha = 0.2f), RoundedCornerShape(16.dp))
                ) {
                    Text(text = "Sign Out", fontWeight = FontWeight.Bold, fontSize = 13.sp)
                }
            }
        }
    }
}
