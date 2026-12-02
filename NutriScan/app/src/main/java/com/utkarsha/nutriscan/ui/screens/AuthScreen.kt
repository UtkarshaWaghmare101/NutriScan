package com.utkarsha.nutriscan.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.utkarsha.nutriscan.ui.components.NutriCard
import com.utkarsha.nutriscan.ui.theme.*

@Composable
fun AuthScreen(
    onGoogleSignInSuccess: () -> Unit,
    onEmailSignInSuccess: () -> Unit,
    modifier: Modifier = Modifier
) {
    var email by remember { mutableStateOf("") }
    var password by remember { mutableStateOf("") }
    var isEmailMode by remember { mutableStateOf(false) }

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(NutriBackground)
            .padding(horizontal = 24.dp, vertical = 28.dp),
        verticalArrangement = Arrangement.SpaceBetween,
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        // App Branding Header
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(10.dp),
            modifier = Modifier.padding(top = 20.dp)
        ) {
            Box(
                contentAlignment = Alignment.Center,
                modifier = Modifier
                    .size(68.dp)
                    .clip(RoundedCornerShape(22.dp))
                    .background(NutriGreenPrimary)
            ) {
                Text(
                    text = "N",
                    fontSize = 36.sp,
                    fontWeight = FontWeight.ExtraBold,
                    color = Color.White
                )
            }

            Text(
                text = "NutriScan",
                style = MaterialTheme.typography.headlineLarge,
                fontWeight = FontWeight.ExtraBold,
                color = NutriTextPrimary
            )

            Surface(
                shape = RoundedCornerShape(12.dp),
                color = NutriGreenBgLight,
                border = androidx.compose.foundation.BorderStroke(1.dp, NutriGreenPrimary.copy(alpha = 0.3f))
            ) {
                Text(
                    text = "✨ AI-Powered Nutrition & Ingredient Safety",
                    fontSize = 11.sp,
                    fontWeight = FontWeight.Bold,
                    color = NutriGreenDeep,
                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp)
                )
            }
        }

        // Auth Card Form
        NutriCard(
            cornerRadius = 28.dp,
            elevation = 6.dp
        ) {
            Column(verticalArrangement = Arrangement.spacedBy(14.dp)) {
                Text(
                    text = if (isEmailMode) "Sign In with Email" else "Welcome to NutriScan",
                    style = MaterialTheme.typography.titleLarge,
                    fontWeight = FontWeight.Bold
                )

                Text(
                    text = "Personalized ingredient scanning tailored to your health conditions & allergies.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = NutriTextSecondary
                )

                if (isEmailMode) {
                    OutlinedTextField(
                        value = email,
                        onValueChange = { email = it },
                        label = { Text("Email address") },
                        shape = RoundedCornerShape(14.dp),
                        modifier = Modifier.fillMaxWidth(),
                        singleLine = true
                    )

                    OutlinedTextField(
                        value = password,
                        onValueChange = { password = it },
                        label = { Text("Password") },
                        shape = RoundedCornerShape(14.dp),
                        modifier = Modifier.fillMaxWidth(),
                        singleLine = true
                    )

                    Button(
                        onClick = onEmailSignInSuccess,
                        shape = RoundedCornerShape(16.dp),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = NutriGreenPrimary,
                            contentColor = Color.White
                        ),
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(50.dp)
                    ) {
                        Text(text = "Continue →", fontWeight = FontWeight.Bold)
                    }

                    Text(
                        text = "← Back to Google Sign In",
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Bold,
                        color = NutriGreenPrimary,
                        modifier = Modifier
                            .align(Alignment.CenterHorizontally)
                            .clickable { isEmailMode = false }
                    )
                } else {
                    // Google Sign-In Button (Standard Firebase Auth)
                    Surface(
                        onClick = onGoogleSignInSuccess,
                        shape = RoundedCornerShape(16.dp),
                        color = Color.White,
                        border = androidx.compose.foundation.BorderStroke(1.dp, Color(0xFFE5E7EB)),
                        shadowElevation = 2.dp,
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(52.dp)
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxSize()
                                .padding(horizontal = 16.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.Center
                        ) {
                            Text(text = "🌐", fontSize = 18.sp)
                            Spacer(modifier = Modifier.width(10.dp))
                            Text(
                                text = "Continue with Google",
                                fontSize = 14.sp,
                                fontWeight = FontWeight.Bold,
                                color = Color(0xFF1F2937)
                            )
                        }
                    }

                    // Email / Password Fallback Link
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.Center,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "Or use ",
                            fontSize = 12.sp,
                            color = NutriTextSecondary
                        )
                        Text(
                            text = "Email & Password",
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Bold,
                            color = NutriGreenPrimary,
                            modifier = Modifier.clickable { isEmailMode = true }
                        )
                    }
                }
            }
        }

        // Trust & Framing Footer
        Text(
            text = "🔒 Your health profile is private and never shared.",
            fontSize = 11.sp,
            color = NutriTextMuted,
            modifier = Modifier.padding(bottom = 10.dp)
        )
    }
}
