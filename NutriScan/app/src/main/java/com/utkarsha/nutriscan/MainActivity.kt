package com.utkarsha.nutriscan

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Scaffold
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import com.utkarsha.nutriscan.data.NutriSampleData
import com.utkarsha.nutriscan.model.ProductScan
import com.utkarsha.nutriscan.model.UserProfile
import com.utkarsha.nutriscan.ui.components.NutriBottomBar
import com.utkarsha.nutriscan.ui.components.NutriNavTab
import com.utkarsha.nutriscan.ui.screens.*
import com.utkarsha.nutriscan.ui.theme.NutriBackground
import com.utkarsha.nutriscan.ui.theme.NutriScanTheme

sealed class AppScreen {
    object Splash : AppScreen()
    object Auth : AppScreen()
    object Onboarding : AppScreen()
    object MainNav : AppScreen()
    object Scanner : AppScreen()
    data class ScoreResult(val scan: ProductScan) : AppScreen()
    data class Comparison(val scan: ProductScan) : AppScreen()
}

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            NutriScanTheme {
                NutriScanApp()
            }
        }
    }
}

@Composable
fun NutriScanApp() {
    // Start with isSetupCompleted = false so login + survey flow triggers first
    var userProfile by remember { 
        mutableStateOf(
            UserProfile(
                name = "",
                isSetupCompleted = false
            )
        ) 
    }
    
    // Start directly on Login page at the very first moment opening the app
    var currentScreen by remember { mutableStateOf<AppScreen>(AppScreen.Auth) }
    var currentTab by remember { mutableStateOf(NutriNavTab.HOME) }

    Scaffold(
        modifier = Modifier.fillMaxSize(),
        containerColor = NutriBackground,
        bottomBar = {
            if (currentScreen is AppScreen.MainNav) {
                NutriBottomBar(
                    currentTab = currentTab,
                    onTabSelected = { currentTab = it },
                    onScanClicked = { currentScreen = AppScreen.Scanner }
                )
            }
        }
    ) { innerPadding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
        ) {
            when (val screen = currentScreen) {
                is AppScreen.Splash -> SplashScreen(
                    onSplashFinished = {
                        if (userProfile.isSetupCompleted) {
                            currentScreen = AppScreen.MainNav
                        } else {
                            currentScreen = AppScreen.Auth
                        }
                    }
                )

                // 1. Login Page at the very first moment
                is AppScreen.Auth -> AuthScreen(
                    onGoogleSignInSuccess = {
                        // After login, immediately open personalized health survey
                        currentScreen = AppScreen.Onboarding
                    },
                    onEmailSignInSuccess = {
                        currentScreen = AppScreen.Onboarding
                    }
                )

                // 2. Personalized Health Survey (Allergies, conditions, diseases, goals)
                is AppScreen.Onboarding -> OnboardingScreen(
                    initialProfile = userProfile,
                    onCompleted = { updatedProfile ->
                        userProfile = updatedProfile
                        // 3. After survey completion, show the main personalized app dashboard
                        currentScreen = AppScreen.MainNav
                    }
                )

                // 3. Main Application Dashboard
                is AppScreen.MainNav -> {
                    when (currentTab) {
                        NutriNavTab.HOME -> HomeScreen(
                            userProfile = userProfile,
                            onScanSelected = { currentScreen = AppScreen.ScoreResult(it) },
                            onViewStatsClicked = { currentTab = NutriNavTab.STATS },
                            onViewHistoryClicked = { currentTab = NutriNavTab.HISTORY },
                            onProfileClicked = { currentTab = NutriNavTab.PROFILE },
                            onScanNowClicked = { currentScreen = AppScreen.Scanner },
                            onShoppingListClicked = { currentScreen = AppScreen.Comparison(NutriSampleData.sampleScans[1]) }
                        )
                        NutriNavTab.HISTORY -> HistoryScreen(
                            onScanSelected = { currentScreen = AppScreen.ScoreResult(it) }
                        )
                        NutriNavTab.SCAN -> {
                            currentScreen = AppScreen.Scanner
                        }
                        NutriNavTab.STATS -> StatsScreen(
                            onBackClicked = { currentTab = NutriNavTab.HOME }
                        )
                        NutriNavTab.PROFILE -> SettingsScreen(
                            userProfile = userProfile,
                            onProfileUpdated = { updated -> userProfile = updated },
                            onLogoutClicked = {
                                userProfile = userProfile.copy(isSetupCompleted = false)
                                currentScreen = AppScreen.Auth
                            }
                        )
                    }
                }

                is AppScreen.Scanner -> ScanScreen(
                    onScanFinished = { scan -> currentScreen = AppScreen.ScoreResult(scan) },
                    onBackClicked = { currentScreen = AppScreen.MainNav }
                )

                is AppScreen.ScoreResult -> ScoreResultScreen(
                    scan = screen.scan,
                    onBackClicked = { currentScreen = AppScreen.MainNav },
                    onCompareAlternativeClicked = { scan -> currentScreen = AppScreen.Comparison(scan) }
                )

                is AppScreen.Comparison -> ComparisonScreen(
                    scan = screen.scan,
                    onBackClicked = { currentScreen = AppScreen.ScoreResult(screen.scan) },
                    onSwapConfirmed = {
                        currentTab = NutriNavTab.HISTORY
                        currentScreen = AppScreen.MainNav
                    }
                )
            }
        }
    }
}

@Preview(showBackground = true)
@Composable
fun NutriScanAppPreview() {
    NutriScanTheme {
        NutriScanApp()
    }
}