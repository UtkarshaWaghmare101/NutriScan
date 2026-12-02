package com.utkarsha.nutriscan.ui.screens

import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import com.utkarsha.nutriscan.model.UserProfile
import com.utkarsha.nutriscan.ui.components.HealthSurveyForm

@Composable
fun OnboardingScreen(
    initialProfile: UserProfile = UserProfile(isSetupCompleted = false),
    onCompleted: (UserProfile) -> Unit,
    modifier: Modifier = Modifier
) {
    HealthSurveyForm(
        initialProfile = initialProfile,
        isFirstTimeOnboarding = true,
        onSaveProfile = onCompleted,
        modifier = modifier
    )
}
