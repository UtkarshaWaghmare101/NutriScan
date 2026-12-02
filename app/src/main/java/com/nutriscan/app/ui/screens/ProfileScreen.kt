package com.nutriscan.app.ui.screens

import android.net.Uri
import android.widget.Toast
import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.ArrowForwardIos
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.nutriscan.app.data.UserMedicalProfile
import com.nutriscan.app.ui.theme.LocalNutriColors
import kotlinx.coroutines.launch

data class AppNotification(
    val id: String,
    val title: String,
    val message: String,
    val timestamp: String,
    val isRead: Boolean,
    val type: NotificationType = NotificationType.SYSTEM
)

enum class NotificationType {
    UPDATE,
    ALERT,
    SYSTEM
}

enum class AccountSubPage {
    PERSONAL_INFO,
    HEALTH_PROFILE,
    DATA_STORAGE,
    PRIVACY_POLICY,
    TERMS_CONDITIONS,
    NOTIFICATIONS
}

/**
 * NutriScan Profile & Account Hub
 * Departmentalized into card buttons with dedicated subpages:
 * - Personal Information Subpage (Avatar picker, First Name, Last Name, Locked Google Email)
 * - Health & Wellness Profile Subpage
 * - Data & Storage Subpage
 * - Privacy Policy Subpage
 * - Terms & Conditions Subpage
 * - Notifications Subpage (with unread badge indicator)
 * - Appearance (Dark Mode toggle directly before Account Actions)
 * - Account Security & Actions (Log Out, Delete Account)
 */
@Composable
fun ProfileScreen(
    userProfile: UserMedicalProfile,
    onProfileChange: (UserMedicalProfile) -> Unit,
    isDarkMode: Boolean,
    onToggleDarkMode: (Boolean) -> Unit,
    onResetVault: () -> Unit = {},
    onSignOut: () -> Unit = {}
) {
    val context = androidx.compose.ui.platform.LocalContext.current
    val savedGoogleUser = remember { com.nutriscan.app.auth.GoogleAuthManager.getSavedUser(context) }
    val colors = LocalNutriColors.current

    var showPurgeDialog by remember { mutableStateOf(false) }
    var showSignOutDialog by remember { mutableStateOf(false) }
    var showDeleteAccountDialog by remember { mutableStateOf(false) }
    var isDeletingAccount by remember { mutableStateOf(false) }

    var healthConnectSync by remember { mutableStateOf(true) }

    val coroutineScope = rememberCoroutineScope()
    var currentUser by remember { mutableStateOf(savedGoogleUser) }
    var activeSubPage by remember { mutableStateOf<AccountSubPage?>(null) }

    // Dynamic Notifications list & unread state
    var notifications by remember {
        mutableStateOf(
            listOf(
                AppNotification(
                    id = "1",
                    title = "NutriScan v5.0.1 Update",
                    message = "Refined allergen detection engines, updated offline databases and privacy controls are now live.",
                    timestamp = "Just now",
                    isRead = false,
                    type = NotificationType.UPDATE
                ),
                AppNotification(
                    id = "2",
                    title = "Health Guard Active",
                    message = "Smart filters for critical allergens and metabolic thresholds are safeguarding scans in real-time.",
                    timestamp = "3 hours ago",
                    isRead = false,
                    type = NotificationType.ALERT
                ),
                AppNotification(
                    id = "3",
                    title = "Health Vault Secured",
                    message = "Encrypted preferences saved safely on device with zero third-party data sharing.",
                    timestamp = "Yesterday",
                    isRead = true,
                    type = NotificationType.SYSTEM
                )
            )
        )
    }

    val hasUnreadNotifications = remember(notifications) {
        notifications.any { !it.isRead }
    }

    // Intercept physical or gesture back button when inside a subpage
    BackHandler(enabled = activeSubPage != null) {
        activeSubPage = null
    }

    when (activeSubPage) {
        AccountSubPage.PERSONAL_INFO -> {
            PersonalInfoSubScreen(
                currentUser = currentUser,
                userProfile = userProfile,
                onBack = { activeSubPage = null },
                onUserUpdated = { updated ->
                    currentUser = updated
                }
            )
        }
        AccountSubPage.HEALTH_PROFILE -> {
            HealthProfileSubScreen(
                userProfile = userProfile,
                onProfileChange = onProfileChange,
                onBack = { activeSubPage = null }
            )
        }
        AccountSubPage.DATA_STORAGE -> {
            DataStorageSubScreen(
                healthConnectSync = healthConnectSync,
                onHealthConnectSyncChange = { healthConnectSync = it },
                onResetVault = { showPurgeDialog = true },
                onBack = { activeSubPage = null }
            )
        }
        AccountSubPage.PRIVACY_POLICY -> {
            PrivacyPolicySubScreen(
                onBack = { activeSubPage = null }
            )
        }
        AccountSubPage.TERMS_CONDITIONS -> {
            TermsConditionsSubScreen(
                onBack = { activeSubPage = null }
            )
        }
        AccountSubPage.NOTIFICATIONS -> {
            NotificationsSubScreen(
                notifications = notifications,
                onMarkAllAsRead = {
                    notifications = notifications.map { it.copy(isRead = true) }
                },
                onClearAll = {
                    notifications = emptyList()
                },
                onBack = { activeSubPage = null }
            )
        }
        null -> {
            MainAccountScreen(
                currentUser = currentUser,
                userProfile = userProfile,
                isDarkMode = isDarkMode,
                onToggleDarkMode = onToggleDarkMode,
                hasUnreadNotifications = hasUnreadNotifications,
                onNavigateToSubPage = { page -> activeSubPage = page },
                onSignOutClick = { showSignOutDialog = true },
                onDeleteAccountClick = { showDeleteAccountDialog = true },
                onPurgeVaultClick = { showPurgeDialog = true }
            )
        }
    }

    // =========================================================
    // SIGN OUT CONFIRMATION DIALOG
    // =========================================================
    if (showSignOutDialog) {
        AlertDialog(
            onDismissRequest = { showSignOutDialog = false },
            containerColor = colors.surface,
            titleContentColor = colors.textPrimary,
            textContentColor = colors.textPrimary,
            shape = RoundedCornerShape(22.dp),
            title = {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(
                        imageVector = Icons.Default.ExitToApp,
                        contentDescription = null,
                        tint = Color(0xFFF97316),
                        modifier = Modifier.size(22.dp)
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text("Sign out of NutriScan?", fontWeight = FontWeight.Bold, fontSize = 18.sp)
                }
            },
            text = {
                Text(
                    text = "You will be returned to the sign-in screen. All your health preferences and cached nutrition records remain safely encrypted on device.",
                    fontSize = 13.5.sp,
                    color = colors.textPrimary,
                    lineHeight = 18.sp
                )
            },
            confirmButton = {
                Button(
                    onClick = {
                        showSignOutDialog = false
                        com.nutriscan.app.auth.GoogleAuthManager.signOut(context) {
                            onSignOut()
                        }
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = Color(0xFFF97316))
                ) {
                    Text("Sign Out", color = Color.White, fontWeight = FontWeight.Bold)
                }
            },
            dismissButton = {
                TextButton(onClick = { showSignOutDialog = false }) {
                    Text("Cancel", color = colors.textSecondary)
                }
            }
        )
    }

    // =========================================================
    // DELETE ACCOUNT & ALL DATA DIALOG
    // =========================================================
    if (showDeleteAccountDialog) {
        AlertDialog(
            onDismissRequest = { if (!isDeletingAccount) showDeleteAccountDialog = false },
            containerColor = colors.surface,
            titleContentColor = colors.textPrimary,
            textContentColor = colors.textPrimary,
            shape = RoundedCornerShape(22.dp),
            title = {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(
                        imageVector = Icons.Default.Warning,
                        contentDescription = null,
                        tint = colors.accentRed,
                        modifier = Modifier.size(22.dp)
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text("Delete Account & All Data?", fontWeight = FontWeight.Bold, color = colors.accentRed, fontSize = 18.sp)
                }
            },
            text = {
                Text(
                    text = "This will PERMANENTLY erase your account profile, all cloud-synced scan audits, logged meals, and medical conditions from cloud servers and this phone.\n\nThis operation CANNOT be undone.",
                    fontSize = 13.sp,
                    color = colors.textPrimary,
                    lineHeight = 18.sp
                )
            },
            confirmButton = {
                Button(
                    enabled = !isDeletingAccount,
                    onClick = {
                        isDeletingAccount = true
                        coroutineScope.launch {
                            currentUser?.id?.let { uid ->
                                com.nutriscan.app.network.CloudflareClient.deleteUserAccount(uid)
                            }
                            onResetVault()
                            com.nutriscan.app.auth.GoogleAuthManager.signOut(context) {
                                isDeletingAccount = false
                                showDeleteAccountDialog = false
                                onSignOut()
                            }
                        }
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = colors.accentRed)
                ) {
                    if (isDeletingAccount) {
                        CircularProgressIndicator(modifier = Modifier.size(16.dp), color = Color.White, strokeWidth = 2.dp)
                    } else {
                        Text("Delete Everything", color = Color.White, fontWeight = FontWeight.Bold)
                    }
                }
            },
            dismissButton = {
                TextButton(
                    enabled = !isDeletingAccount,
                    onClick = { showDeleteAccountDialog = false }
                ) {
                    Text("Cancel", color = colors.textSecondary)
                }
            }
        )
    }

    // =========================================================
    // PURGE LOCAL VAULT DIALOG
    // =========================================================
    if (showPurgeDialog) {
        AlertDialog(
            onDismissRequest = { showPurgeDialog = false },
            containerColor = colors.surface,
            titleContentColor = colors.textPrimary,
            textContentColor = colors.textPrimary,
            shape = RoundedCornerShape(22.dp),
            title = {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(
                        imageVector = Icons.Default.DeleteSweep,
                        contentDescription = null,
                        tint = colors.accentRed,
                        modifier = Modifier.size(22.dp)
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text("Purge Local Vault?", fontWeight = FontWeight.Bold, fontSize = 18.sp)
                }
            },
            text = {
                Text(
                    text = "This will erase all cached nutrition scans and reset local preferences to standard defaults. This action cannot be undone.",
                    fontSize = 13.sp,
                    color = colors.textPrimary,
                    lineHeight = 18.sp
                )
            },
            confirmButton = {
                Button(
                    onClick = {
                        showPurgeDialog = false
                        onResetVault()
                        Toast.makeText(context, "Local cache purged", Toast.LENGTH_SHORT).show()
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = colors.accentRed)
                ) {
                    Text("Purge Vault", color = Color.White, fontWeight = FontWeight.Bold)
                }
            },
            dismissButton = {
                TextButton(onClick = { showPurgeDialog = false }) {
                    Text("Cancel", color = colors.textSecondary)
                }
            }
        )
    }
}

// =========================================================================
// 1. MAIN ACCOUNT SCREEN (Departmentalized with Card Buttons)
// =========================================================================
@Composable
private fun MainAccountScreen(
    currentUser: com.nutriscan.app.auth.GoogleUserData?,
    userProfile: UserMedicalProfile,
    isDarkMode: Boolean,
    onToggleDarkMode: (Boolean) -> Unit,
    hasUnreadNotifications: Boolean,
    onNavigateToSubPage: (AccountSubPage) -> Unit,
    onSignOutClick: () -> Unit,
    onDeleteAccountClick: () -> Unit,
    onPurgeVaultClick: () -> Unit
) {
    val colors = LocalNutriColors.current

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .background(colors.background)
            .padding(horizontal = 16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        item {
            Spacer(modifier = Modifier.windowInsetsTopHeight(WindowInsets.statusBars))
            Spacer(modifier = Modifier.height(2.dp))
        }

        // Top App Bar: "Account" with Notification Bell and Profile Avatar
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Box(
                        modifier = Modifier
                            .size(34.dp)
                            .clip(RoundedCornerShape(10.dp))
                            .background(colors.accentEmerald.copy(alpha = 0.15f)),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Default.Person,
                            contentDescription = "Account",
                            tint = colors.accentEmerald,
                            modifier = Modifier.size(19.dp)
                        )
                    }
                    Spacer(modifier = Modifier.width(10.dp))
                    Text(
                        text = "Account",
                        fontSize = 20.sp,
                        fontWeight = FontWeight.Bold,
                        color = colors.textPrimary,
                        letterSpacing = (-0.3).sp
                    )
                }

                Row(verticalAlignment = Alignment.CenterVertically) {
                    // Notification Icon with dynamic unread dot indicator
                    Box(
                        modifier = Modifier
                            .size(38.dp)
                            .clip(CircleShape)
                            .background(colors.surfaceVariant)
                            .clickable { onNavigateToSubPage(AccountSubPage.NOTIFICATIONS) },
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Default.Notifications,
                            contentDescription = "Notifications",
                            tint = colors.textPrimary,
                            modifier = Modifier.size(20.dp)
                        )
                        // Dot is ONLY shown when there are unread notifications
                        if (hasUnreadNotifications) {
                            Box(
                                modifier = Modifier
                                    .size(8.dp)
                                    .align(Alignment.TopEnd)
                                    .offset(x = (-5).dp, y = 5.dp)
                                    .clip(CircleShape)
                                    .background(colors.accentRed)
                            )
                        }
                    }

                    Spacer(modifier = Modifier.width(10.dp))

                    // Top right user avatar with Google image or initial
                    Box(
                        modifier = Modifier
                            .size(38.dp)
                            .clip(CircleShape)
                            .background(colors.accentEmerald.copy(alpha = 0.15f))
                            .border(1.5.dp, colors.accentEmerald, CircleShape)
                            .clickable { onNavigateToSubPage(AccountSubPage.PERSONAL_INFO) },
                        contentAlignment = Alignment.Center
                    ) {
                        if (!currentUser?.photoUrl.isNullOrBlank()) {
                            coil.compose.AsyncImage(
                                model = currentUser?.photoUrl,
                                contentDescription = "Profile Photo",
                                modifier = Modifier
                                    .fillMaxSize()
                                    .clip(CircleShape),
                                contentScale = androidx.compose.ui.layout.ContentScale.Crop
                            )
                        } else {
                            val initial = (currentUser?.displayName ?: userProfile.userName).take(1).uppercase()
                            Text(
                                text = initial,
                                color = colors.accentEmerald,
                                fontWeight = FontWeight.Bold,
                                fontSize = 16.sp
                            )
                        }
                    }
                }
            }
        }

        // 1. User Account Hub Card (Profile Photo, Name, Email, Edit Button, Biometric Strip)
        item {
            Card(
                shape = RoundedCornerShape(18.dp),
                colors = CardDefaults.cardColors(containerColor = colors.surface),
                border = androidx.compose.foundation.BorderStroke(1.2.dp, colors.cardBorder)
            ) {
                Column(modifier = Modifier.padding(18.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        // User Avatar
                        Box(
                            modifier = Modifier
                                .size(64.dp)
                                .clip(CircleShape)
                                .background(colors.accentEmerald.copy(alpha = 0.12f))
                                .border(2.dp, colors.accentEmerald, CircleShape)
                                .clickable { onNavigateToSubPage(AccountSubPage.PERSONAL_INFO) },
                            contentAlignment = Alignment.Center
                        ) {
                            if (!currentUser?.photoUrl.isNullOrBlank()) {
                                coil.compose.AsyncImage(
                                    model = currentUser?.photoUrl,
                                    contentDescription = "Avatar",
                                    modifier = Modifier
                                        .fillMaxSize()
                                        .clip(CircleShape),
                                    contentScale = androidx.compose.ui.layout.ContentScale.Crop
                                )
                            } else {
                                Text(
                                    text = "🌿",
                                    fontSize = 30.sp
                                )
                            }
                        }

                        Spacer(modifier = Modifier.width(14.dp))

                        Column(modifier = Modifier.weight(1f)) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Text(
                                    text = currentUser?.displayName ?: userProfile.userName,
                                    fontSize = 18.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = colors.textPrimary,
                                    modifier = Modifier.weight(1f, fill = false)
                                )

                                // Modern Edit Profile Button
                                Surface(
                                    color = colors.surfaceVariant,
                                    shape = RoundedCornerShape(8.dp),
                                    border = androidx.compose.foundation.BorderStroke(1.dp, colors.cardBorder),
                                    modifier = Modifier.clickable { onNavigateToSubPage(AccountSubPage.PERSONAL_INFO) }
                                ) {
                                    Row(
                                        verticalAlignment = Alignment.CenterVertically,
                                        modifier = Modifier.padding(horizontal = 9.dp, vertical = 4.dp)
                                    ) {
                                        Icon(
                                            imageVector = Icons.Default.Edit,
                                            contentDescription = "Edit Profile",
                                            tint = colors.accentEmerald,
                                            modifier = Modifier.size(13.dp)
                                        )
                                        Spacer(modifier = Modifier.width(4.dp))
                                        Text(
                                            text = "Edit",
                                            fontSize = 11.5.sp,
                                            fontWeight = FontWeight.Bold,
                                            color = colors.accentEmerald
                                        )
                                    }
                                }
                            }

                            Text(
                                text = currentUser?.email ?: "Offline Local Guest",
                                fontSize = 12.5.sp,
                                color = colors.textMuted
                            )

                            Spacer(modifier = Modifier.height(4.dp))

                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Box(
                                    modifier = Modifier
                                        .size(6.dp)
                                        .clip(CircleShape)
                                        .background(colors.accentEmerald)
                                )
                                Spacer(modifier = Modifier.width(6.dp))
                                Text(
                                    text = "Active & Verified",
                                    fontSize = 11.sp,
                                    fontWeight = FontWeight.SemiBold,
                                    color = colors.accentEmerald
                                )
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(14.dp))

                    // Quick Health & Profile Highlights Strip (Clean single line, no wrapping, no truncation dots)
                    val dietHeadline = remember(userProfile.dietaryPhilosophy) {
                        val raw = userProfile.dietaryPhilosophy.trim()
                        when {
                            raw.contains("Whole Foods", ignoreCase = true) -> "Clean Whole Foods"
                            raw.contains("Keto", ignoreCase = true) -> "Ketogenic"
                            raw.contains("Protein", ignoreCase = true) -> "High Protein"
                            raw.contains("Plant", ignoreCase = true) || raw.contains("Vegan", ignoreCase = true) -> "Plant-Based"
                            raw.contains("Paleo", ignoreCase = true) -> "Paleo Protocol"
                            raw.contains("Balanced", ignoreCase = true) -> "Balanced Diet"
                            raw.contains(",") -> raw.split(",").first().trim()
                            raw.contains("&") -> raw.split("&").first().trim()
                            raw.isNotBlank() -> raw
                            else -> "Clean Whole Foods"
                        }
                    }

                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(12.dp))
                            .background(colors.surfaceVariant.copy(alpha = 0.6f))
                            .padding(vertical = 10.dp, horizontal = 4.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(
                            horizontalAlignment = Alignment.CenterHorizontally,
                            modifier = Modifier.weight(0.9f)
                        ) {
                            Text(
                                text = "HEALTH PROFILE",
                                fontSize = 8.5.sp,
                                fontWeight = FontWeight.Bold,
                                color = colors.textMuted,
                                letterSpacing = 0.2.sp,
                                maxLines = 1,
                                softWrap = false
                            )
                            Spacer(modifier = Modifier.height(2.dp))
                            Text(
                                text = userProfile.guardTier.ifBlank { "Active Guard" },
                                fontSize = 11.sp,
                                fontWeight = FontWeight.Bold,
                                color = colors.accentEmerald,
                                maxLines = 1,
                                softWrap = false
                            )
                        }

                        Box(
                            modifier = Modifier
                                .width(1.dp)
                                .height(26.dp)
                                .background(colors.cardBorder)
                        )

                        Column(
                            horizontalAlignment = Alignment.CenterHorizontally,
                            modifier = Modifier.weight(0.9f)
                        ) {
                            Text(
                                text = "ALLERGENS",
                                fontSize = 8.5.sp,
                                fontWeight = FontWeight.Bold,
                                color = colors.textMuted,
                                letterSpacing = 0.2.sp,
                                maxLines = 1,
                                softWrap = false
                            )
                            Spacer(modifier = Modifier.height(2.dp))
                            Text(
                                text = "${userProfile.allergies.size} Monitored",
                                fontSize = 11.sp,
                                fontWeight = FontWeight.Bold,
                                color = if (userProfile.allergies.isNotEmpty()) colors.accentRed else colors.accentEmerald,
                                maxLines = 1,
                                softWrap = false
                            )
                        }

                        Box(
                            modifier = Modifier
                                .width(1.dp)
                                .height(26.dp)
                                .background(colors.cardBorder)
                        )

                        Column(
                            horizontalAlignment = Alignment.CenterHorizontally,
                            modifier = Modifier.weight(1.4f)
                        ) {
                            Text(
                                text = "DIET PROTOCOL",
                                fontSize = 8.5.sp,
                                fontWeight = FontWeight.Bold,
                                color = colors.textMuted,
                                letterSpacing = 0.2.sp,
                                maxLines = 1,
                                softWrap = false
                            )
                            Spacer(modifier = Modifier.height(2.dp))
                            Text(
                                text = dietHeadline,
                                fontSize = 10.sp,
                                fontWeight = FontWeight.Bold,
                                color = colors.accentBlue,
                                letterSpacing = (-0.3).sp,
                                maxLines = 1,
                                softWrap = false
                            )
                        }
                    }
                }
            }
        }

        // 2. SETTINGS DEPARTMENTS (Card Buttons for subpages)
        item {
            Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                Text(
                    text = "SETTINGS & PREFERENCES",
                    fontSize = 11.sp,
                    fontWeight = FontWeight.Bold,
                    color = colors.textMuted,
                    letterSpacing = 0.5.sp,
                    modifier = Modifier.padding(start = 4.dp)
                )

                SettingsSectionCard {
                    // Button 1: Personal Information Subpage
                    val fullName = currentUser?.displayName ?: userProfile.userName
                    SettingsItemRow(
                        icon = Icons.Default.Person,
                        iconBgColor = Color(0xFF2563EB),
                        title = "Personal Information",
                        subtitle = "$fullName • Avatar & Email",
                        trailing = {
                            Icon(
                                imageVector = Icons.AutoMirrored.Filled.ArrowForwardIos,
                                contentDescription = "Open",
                                tint = colors.textMuted,
                                modifier = Modifier.size(14.dp)
                            )
                        },
                        onClick = { onNavigateToSubPage(AccountSubPage.PERSONAL_INFO) }
                    )

                    SettingsDivider()

                    // Button 2: Health Profile Subpage
                    SettingsItemRow(
                        icon = Icons.Default.MonitorHeart,
                        iconBgColor = Color(0xFFEC4899),
                        title = "Health Profile",
                        subtitle = "Allergies, diagnoses & dietary protocol",
                        trailing = {
                            Icon(
                                imageVector = Icons.AutoMirrored.Filled.ArrowForwardIos,
                                contentDescription = "Open",
                                tint = colors.textMuted,
                                modifier = Modifier.size(14.dp)
                            )
                        },
                        onClick = { onNavigateToSubPage(AccountSubPage.HEALTH_PROFILE) }
                    )

                    SettingsDivider()

                    // Button 3: Data & Storage Subpage
                    SettingsItemRow(
                        icon = Icons.Default.Cloud,
                        iconBgColor = Color(0xFF0EA5E9),
                        title = "Data & Storage",
                        subtitle = "Cloud sync, neural engine & storage",
                        trailing = {
                            Icon(
                                imageVector = Icons.AutoMirrored.Filled.ArrowForwardIos,
                                contentDescription = "Open",
                                tint = colors.textMuted,
                                modifier = Modifier.size(14.dp)
                            )
                        },
                        onClick = { onNavigateToSubPage(AccountSubPage.DATA_STORAGE) }
                    )
                }
            }
        }

        // 3. APPEARANCE SECTION (Directly before Account Actions)
        item {
            Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                Text(
                    text = "APPEARANCE",
                    fontSize = 11.sp,
                    fontWeight = FontWeight.Bold,
                    color = colors.textMuted,
                    letterSpacing = 0.5.sp,
                    modifier = Modifier.padding(start = 4.dp)
                )

                SettingsSectionCard {
                    // Dark Mode Toggle
                    SettingsItemRow(
                        icon = if (isDarkMode) Icons.Default.DarkMode else Icons.Default.LightMode,
                        iconBgColor = Color(0xFF6366F1),
                        title = "Dark Mode",
                        subtitle = if (isDarkMode) "Obsidian Dark Mode Active" else "Paper Botanical Light Mode",
                        trailing = {
                            Switch(
                                checked = isDarkMode,
                                onCheckedChange = { onToggleDarkMode(it) },
                                colors = SwitchDefaults.colors(
                                    checkedThumbColor = Color.White,
                                    checkedTrackColor = colors.accentEmerald,
                                    uncheckedThumbColor = colors.textMuted,
                                    uncheckedTrackColor = colors.surfaceVariant
                                )
                            )
                        },
                        onClick = { onToggleDarkMode(!isDarkMode) }
                    )
                }
            }
        }

        // 4. ACCOUNT ACTIONS & SECURITY (At the very bottom)
        item {
            Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                Text(
                    text = "ACCOUNT ACTIONS & SECURITY",
                    fontSize = 11.sp,
                    fontWeight = FontWeight.Bold,
                    color = colors.textMuted,
                    letterSpacing = 0.5.sp,
                    modifier = Modifier.padding(start = 4.dp)
                )

                SettingsSectionCard {
                    // Log Out
                    SettingsItemRow(
                        icon = Icons.Default.ExitToApp,
                        iconBgColor = Color(0xFFF97316),
                        title = "Log Out",
                        subtitle = "Sign out of your active Google session",
                        trailing = {
                            Icon(
                                imageVector = Icons.AutoMirrored.Filled.ArrowForwardIos,
                                contentDescription = null,
                                tint = colors.textMuted,
                                modifier = Modifier.size(14.dp)
                            )
                        },
                        onClick = onSignOutClick
                    )

                    SettingsDivider()

                    // Delete Account
                    SettingsItemRow(
                        icon = Icons.Default.DeleteForever,
                        iconBgColor = Color(0xFFEF4444),
                        title = "Delete Account",
                        titleColor = colors.accentRed,
                        subtitle = "Permanently purge account, cloud records & local data",
                        subtitleColor = colors.accentRed.copy(alpha = 0.8f),
                        trailing = {
                            Icon(
                                imageVector = Icons.AutoMirrored.Filled.ArrowForwardIos,
                                contentDescription = null,
                                tint = colors.accentRed.copy(alpha = 0.7f),
                                modifier = Modifier.size(14.dp)
                            )
                        },
                        onClick = onDeleteAccountClick
                    )
                }
            }
        }

        // Clean Modern Footer (NutriScan v5.0.1 • Privacy Policy • Terms & Conditions)
        item {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 16.dp),
                horizontalArrangement = Arrangement.Center,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "NutriScan v5.0.1",
                    fontSize = 11.5.sp,
                    color = colors.textMuted,
                    fontWeight = FontWeight.Medium
                )
                Text(
                    text = "•",
                    fontSize = 11.sp,
                    color = colors.textMuted.copy(alpha = 0.5f),
                    modifier = Modifier.padding(horizontal = 7.dp)
                )
                Text(
                    text = "Privacy Policy",
                    fontSize = 11.5.sp,
                    color = colors.accentEmerald,
                    fontWeight = FontWeight.SemiBold,
                    modifier = Modifier.clickable { onNavigateToSubPage(AccountSubPage.PRIVACY_POLICY) }
                )
                Text(
                    text = "•",
                    fontSize = 11.sp,
                    color = colors.textMuted.copy(alpha = 0.5f),
                    modifier = Modifier.padding(horizontal = 7.dp)
                )
                Text(
                    text = "Terms & Conditions",
                    fontSize = 11.5.sp,
                    color = colors.accentEmerald,
                    fontWeight = FontWeight.SemiBold,
                    modifier = Modifier.clickable { onNavigateToSubPage(AccountSubPage.TERMS_CONDITIONS) }
                )
            }
        }

        item { Spacer(modifier = Modifier.height(20.dp)) }
    }
}

// =========================================================================
// 2. PERSONAL INFORMATION DEDICATED SUBPAGE
// =========================================================================
@Composable
private fun PersonalInfoSubScreen(
    currentUser: com.nutriscan.app.auth.GoogleUserData?,
    userProfile: UserMedicalProfile,
    onBack: () -> Unit,
    onUserUpdated: (com.nutriscan.app.auth.GoogleUserData) -> Unit
) {
    val context = androidx.compose.ui.platform.LocalContext.current
    val colors = LocalNutriColors.current
    val coroutineScope = rememberCoroutineScope()

    val initialFullName = currentUser?.displayName ?: userProfile.userName
    val initialParts = initialFullName.split(" ", limit = 2)
    var editFirstName by remember { mutableStateOf(initialParts.getOrElse(0) { "" }) }
    var editLastName by remember { mutableStateOf(initialParts.getOrElse(1) { "" }) }

    // Authentic Google photo resolution - never lost
    val originalGooglePhoto = remember(currentUser) {
        val userEmail = currentUser?.email
        val userName = currentUser?.displayName ?: "User"
        com.nutriscan.app.auth.GoogleAuthManager.getOriginalGmailPhoto(context)
            ?: currentUser?.photoUrl?.takeIf { it.contains("googleusercontent.com") || it.contains("lh3.google") }
            ?: if (!userEmail.isNullOrBlank() && !userEmail.equals("Offline Local Guest", ignoreCase = true)) {
                val nameEncoded = java.net.URLEncoder.encode(userName.ifBlank { "User" }, "UTF-8")
                "https://ui-avatars.com/api/?name=$nameEncoded&background=4285F4&color=ffffff&size=256&bold=true"
            } else null
    }

    var customUploadedPhoto by remember {
        mutableStateOf(
            if (currentUser?.photoUrl?.startsWith("content://") == true || currentUser?.photoUrl?.startsWith("file://") == true) {
                currentUser.photoUrl
            } else ""
        )
    }

    var selectedAvatarIndex by remember { mutableIntStateOf(0) }

    val galleryLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.GetContent()
    ) { uri: Uri? ->
        uri?.let {
            val uriString = it.toString()
            customUploadedPhoto = uriString
            selectedAvatarIndex = 4
        }
    }

    // Curated Avatars List - Google Account + 3 wellness character avatars + 1 custom gallery upload slot
    val avatarChoices = remember(currentUser, originalGooglePhoto, customUploadedPhoto) {
        val list = mutableListOf<Triple<String, String, String>>() // (Label, Emoji/Icon, URL)
        val googleUrl = originalGooglePhoto.orEmpty()
        list.add(Triple("Google Account", "G", googleUrl))
        list.add(Triple("Nutrition Coach", "🥗", "https://images.unsplash.com/photo-1559839734-2b71ea197ec2?w=400"))
        list.add(Triple("Athletic Coach", "🏃", "https://images.unsplash.com/photo-1534528741775-53994a69daeb?w=400"))
        list.add(Triple("Mindful Wellness", "🧘", "https://images.unsplash.com/photo-1544005313-94ddf0286df2?w=400"))
        list.add(Triple("Custom Gallery Photo", "+", customUploadedPhoto))
        list
    }

    val currentPhotoUrl = currentUser?.photoUrl.orEmpty()
    LaunchedEffect(currentPhotoUrl, avatarChoices) {
        val found = avatarChoices.indexOfFirst { it.third == currentPhotoUrl }
        if (found >= 0) {
            selectedAvatarIndex = found
        }
    }
    var isSaving by remember { mutableStateOf(false) }

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .background(colors.background)
            .padding(horizontal = 16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        item {
            Spacer(modifier = Modifier.windowInsetsTopHeight(WindowInsets.statusBars))
            Spacer(modifier = Modifier.height(2.dp))
        }

        // Top App Bar with Back Arrow
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                IconButton(
                    onClick = onBack,
                    modifier = Modifier
                        .size(38.dp)
                        .clip(RoundedCornerShape(10.dp))
                        .background(colors.surfaceVariant)
                ) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                        contentDescription = "Back",
                        tint = colors.textPrimary,
                        modifier = Modifier.size(20.dp)
                    )
                }

                Spacer(modifier = Modifier.width(12.dp))

                Text(
                    text = "Personal Information",
                    fontSize = 20.sp,
                    fontWeight = FontWeight.Bold,
                    color = colors.textPrimary,
                    letterSpacing = (-0.3).sp
                )
            }
        }

        // 1. Avatar Picker Card
        item {
            Card(
                shape = RoundedCornerShape(18.dp),
                colors = CardDefaults.cardColors(containerColor = colors.surface),
                border = androidx.compose.foundation.BorderStroke(1.2.dp, colors.cardBorder)
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(20.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    // Large Preview of Selected Avatar
                    val selectedChoice = avatarChoices.getOrNull(selectedAvatarIndex) ?: avatarChoices[0]
                    Box(
                        modifier = Modifier
                            .size(92.dp)
                            .clip(CircleShape)
                            .background(colors.accentEmerald.copy(alpha = 0.12f))
                            .border(3.dp, colors.accentEmerald, CircleShape),
                        contentAlignment = Alignment.Center
                    ) {
                        if (selectedChoice.first == "Custom Gallery Photo" && selectedChoice.third.isBlank()) {
                            Icon(
                                imageVector = Icons.Default.Add,
                                contentDescription = "Upload Photo",
                                tint = colors.accentEmerald,
                                modifier = Modifier.size(40.dp)
                            )
                        } else if (selectedChoice.third.isNotBlank()) {
                            coil.compose.AsyncImage(
                                model = selectedChoice.third,
                                contentDescription = selectedChoice.first,
                                modifier = Modifier
                                    .fillMaxSize()
                                    .clip(CircleShape),
                                contentScale = androidx.compose.ui.layout.ContentScale.Crop
                            )
                        } else {
                            Text(
                                text = selectedChoice.second,
                                fontSize = 40.sp
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(10.dp))

                    Text(
                        text = selectedChoice.first,
                        fontSize = 16.sp,
                        fontWeight = FontWeight.Bold,
                        color = colors.textPrimary
                    )

                    Text(
                        text = if (selectedChoice.first == "Google Account") "Authenticated Google Profile Photo" else if (selectedChoice.first == "Custom Gallery Photo") "Personal Uploaded Image" else "NutriScan Wellness Character",
                        fontSize = 12.sp,
                        color = colors.textMuted
                    )

                    if (selectedAvatarIndex == 4) {
                        Spacer(modifier = Modifier.height(8.dp))
                        OutlinedButton(
                            onClick = { galleryLauncher.launch("image/*") },
                            shape = RoundedCornerShape(12.dp),
                            border = androidx.compose.foundation.BorderStroke(1.dp, colors.accentEmerald),
                            colors = ButtonDefaults.outlinedButtonColors(contentColor = colors.accentEmerald)
                        ) {
                            Icon(
                                imageVector = Icons.Default.Add,
                                contentDescription = null,
                                modifier = Modifier.size(15.dp),
                                tint = colors.accentEmerald
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(
                                text = if (customUploadedPhoto.isNotBlank()) "Change Gallery Photo" else "Upload from Gallery",
                                fontSize = 12.sp,
                                fontWeight = FontWeight.SemiBold
                            )
                        }
                    }

                    if (selectedAvatarIndex != 0 && !originalGooglePhoto.isNullOrBlank()) {
                        Spacer(modifier = Modifier.height(8.dp))
                        Surface(
                            shape = RoundedCornerShape(16.dp),
                            color = colors.surfaceVariant,
                            border = androidx.compose.foundation.BorderStroke(1.dp, colors.cardBorder),
                            modifier = Modifier.clickable { selectedAvatarIndex = 0 }
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Icon(
                                    imageVector = Icons.Default.Refresh,
                                    contentDescription = "Restore Google Photo",
                                    tint = colors.accentEmerald,
                                    modifier = Modifier.size(13.dp)
                                )
                                Spacer(modifier = Modifier.width(4.dp))
                                Text(
                                    text = "Reset to Google Photo",
                                    fontSize = 11.5.sp,
                                    fontWeight = FontWeight.SemiBold,
                                    color = colors.accentEmerald
                                )
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(16.dp))

                    // Avatar Selection Grid / Row
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceEvenly
                    ) {
                        avatarChoices.forEachIndexed { index, (label, emoji, url) ->
                            val isSelected = selectedAvatarIndex == index
                            val isCustomUpload = index == 4
                            Box(
                                modifier = Modifier
                                    .size(52.dp)
                                    .clip(CircleShape)
                                    .background(if (isSelected) colors.accentEmerald.copy(alpha = 0.2f) else colors.surfaceVariant)
                                    .border(
                                        width = if (isSelected) 2.5.dp else 1.dp,
                                        color = if (isSelected) colors.accentEmerald else colors.cardBorder,
                                        shape = CircleShape
                                    )
                                    .clickable {
                                        if (isCustomUpload && url.isBlank()) {
                                            galleryLauncher.launch("image/*")
                                        } else {
                                            selectedAvatarIndex = index
                                        }
                                    },
                                contentAlignment = Alignment.Center
                            ) {
                                if (label == "Google Account" && url.isNotBlank()) {
                                    coil.compose.AsyncImage(
                                        model = url,
                                        contentDescription = "Google Photo",
                                        modifier = Modifier.fillMaxSize().clip(CircleShape),
                                        contentScale = androidx.compose.ui.layout.ContentScale.Crop
                                    )
                                } else if (isCustomUpload) {
                                    if (url.isNotBlank()) {
                                        coil.compose.AsyncImage(
                                            model = url,
                                            contentDescription = "Custom Photo",
                                            modifier = Modifier.fillMaxSize().clip(CircleShape),
                                            contentScale = androidx.compose.ui.layout.ContentScale.Crop
                                        )
                                    } else {
                                        Icon(
                                            imageVector = Icons.Default.Add,
                                            contentDescription = "Add custom photo",
                                            tint = colors.accentEmerald,
                                            modifier = Modifier.size(24.dp)
                                        )
                                    }
                                } else if (url.isNotBlank()) {
                                    coil.compose.AsyncImage(
                                        model = url,
                                        contentDescription = label,
                                        modifier = Modifier.fillMaxSize().clip(CircleShape),
                                        contentScale = androidx.compose.ui.layout.ContentScale.Crop
                                    )
                                } else {
                                    Text(text = emoji, fontSize = 22.sp)
                                }
                            }
                        }
                    }
                }
            }
        }

        // 2. Personal Details Form Card (First Name, Last Name, Locked Google Email)
        item {
            Card(
                shape = RoundedCornerShape(18.dp),
                colors = CardDefaults.cardColors(containerColor = colors.surface),
                border = androidx.compose.foundation.BorderStroke(1.2.dp, colors.cardBorder)
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(18.dp),
                    verticalArrangement = Arrangement.spacedBy(14.dp)
                ) {
                    Text(
                        text = "Profile Details",
                        fontSize = 14.sp,
                        fontWeight = FontWeight.Bold,
                        color = colors.textPrimary,
                        letterSpacing = (-0.2).sp
                    )

                    // First Name Field (Editable)
                    OutlinedTextField(
                        value = editFirstName,
                        onValueChange = { editFirstName = it },
                        modifier = Modifier.fillMaxWidth(),
                        label = { Text("First Name") },
                        leadingIcon = {
                            Icon(
                                imageVector = Icons.Default.Person,
                                contentDescription = null,
                                tint = colors.accentEmerald,
                                modifier = Modifier.size(19.dp)
                            )
                        },
                        singleLine = true,
                        placeholder = { Text("Enter first name") },
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedBorderColor = colors.accentEmerald,
                            unfocusedBorderColor = colors.cardBorder
                        )
                    )

                    // Last Name Field (Editable)
                    OutlinedTextField(
                        value = editLastName,
                        onValueChange = { editLastName = it },
                        modifier = Modifier.fillMaxWidth(),
                        label = { Text("Last Name") },
                        leadingIcon = {
                            Icon(
                                imageVector = Icons.Default.Badge,
                                contentDescription = null,
                                tint = colors.accentEmerald,
                                modifier = Modifier.size(19.dp)
                            )
                        },
                        singleLine = true,
                        placeholder = { Text("Enter last name") },
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedBorderColor = colors.accentEmerald,
                            unfocusedBorderColor = colors.cardBorder
                        )
                    )

                    // Google Account (Email) - Greyed out / Read-Only
                    OutlinedTextField(
                        value = currentUser?.email ?: if (userProfile.userName.isNotBlank()) "${userProfile.userName.lowercase().replace(" ", "")}@nutriscan.local" else "Guest Account",
                        onValueChange = {},
                        enabled = false,
                        modifier = Modifier.fillMaxWidth(),
                        label = { Text("Google Account (Email)") },
                        leadingIcon = {
                            Icon(
                                imageVector = Icons.Default.Lock,
                                contentDescription = "Locked",
                                tint = colors.textMuted,
                                modifier = Modifier.size(18.dp)
                            )
                        },
                        singleLine = true,
                        colors = OutlinedTextFieldDefaults.colors(
                            disabledTextColor = colors.textMuted,
                            disabledBorderColor = colors.cardBorder.copy(alpha = 0.6f),
                            disabledLabelColor = colors.textMuted,
                            disabledContainerColor = colors.surfaceVariant.copy(alpha = 0.45f)
                        )
                    )

                    Surface(
                        color = colors.surfaceVariant.copy(alpha = 0.5f),
                        shape = RoundedCornerShape(10.dp)
                    ) {
                        Row(
                            modifier = Modifier.padding(10.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(
                                imageVector = Icons.Default.Security,
                                contentDescription = null,
                                tint = colors.accentEmerald,
                                modifier = Modifier.size(16.dp)
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(
                                text = "Your linked Google Account is protected with biometric and session encryption.",
                                fontSize = 11.5.sp,
                                color = colors.textMuted,
                                lineHeight = 16.sp
                            )
                        }
                    }
                }
            }
        }

        // 3. Save Changes Button
        item {
            val combinedName = listOf(editFirstName.trim(), editLastName.trim())
                .filter { it.isNotEmpty() }
                .joinToString(" ")
                .ifEmpty { "NutriScan User" }

            Button(
                enabled = editFirstName.isNotBlank() && !isSaving,
                onClick = {
                    isSaving = true
                    val newPhotoUrl = avatarChoices[selectedAvatarIndex].third
                    val updated = currentUser?.copy(
                        displayName = combinedName,
                        photoUrl = newPhotoUrl
                    ) ?: com.nutriscan.app.auth.GoogleUserData(
                        id = "local_user_${System.currentTimeMillis()}",
                        displayName = combinedName,
                        email = "local@nutriscan.app",
                        photoUrl = newPhotoUrl
                    )

                    // 1. Save locally
                    com.nutriscan.app.auth.GoogleAuthManager.saveUser(context, updated)
                    onUserUpdated(updated)

                    // 2. Sync with cloud
                    coroutineScope.launch {
                        com.nutriscan.app.network.CloudflareClient.updateUserProfile(
                            userId = updated.id,
                            displayName = updated.displayName,
                            photoUrl = updated.photoUrl
                        )
                        isSaving = false
                        Toast.makeText(context, "Personal information updated successfully!", Toast.LENGTH_SHORT).show()
                        onBack()
                    }
                },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(52.dp),
                shape = RoundedCornerShape(14.dp),
                colors = ButtonDefaults.buttonColors(containerColor = colors.accentEmerald)
            ) {
                if (isSaving) {
                    CircularProgressIndicator(modifier = Modifier.size(20.dp), color = Color.White, strokeWidth = 2.5.dp)
                } else {
                    Icon(imageVector = Icons.Default.Check, contentDescription = null, tint = Color.White, modifier = Modifier.size(18.dp))
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = "Save Changes",
                        color = Color.White,
                        fontWeight = FontWeight.Bold,
                        fontSize = 15.sp
                    )
                }
            }
        }

        item { Spacer(modifier = Modifier.height(30.dp)) }
    }
}

// =========================================================================
// 3. HEALTH & WELLNESS PROFILE DEDICATED SUBPAGE
// =========================================================================
// =========================================================================
// 3. HEALTH PROFILE DEDICATED SUBPAGE (ALL 5 ONBOARDING SECTIONS EDITABLE)
// =========================================================================
@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun HealthProfileSubScreen(
    userProfile: UserMedicalProfile,
    onProfileChange: (UserMedicalProfile) -> Unit,
    onBack: () -> Unit
) {
    val colors = LocalNutriColors.current
    val context = androidx.compose.ui.platform.LocalContext.current

    // Dialog States
    var showEditGoalsDialog by remember { mutableStateOf(false) }
    var showEditAllergensDialog by remember { mutableStateOf(false) }
    var showEditDietDialog by remember { mutableStateOf(false) }
    var showEditBiometricsDialog by remember { mutableStateOf(false) }
    var showEditMedicalDialog by remember { mutableStateOf(false) }

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .background(colors.background)
            .padding(horizontal = 16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        item {
            Spacer(modifier = Modifier.windowInsetsTopHeight(WindowInsets.statusBars))
            Spacer(modifier = Modifier.height(2.dp))
        }

        // Top App Bar with Back Arrow
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                IconButton(
                    onClick = onBack,
                    modifier = Modifier
                        .size(38.dp)
                        .clip(RoundedCornerShape(10.dp))
                        .background(colors.surfaceVariant)
                ) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                        contentDescription = "Back",
                        tint = colors.textPrimary,
                        modifier = Modifier.size(20.dp)
                    )
                }

                Spacer(modifier = Modifier.width(12.dp))

                Column {
                    Text(
                        text = "Health Profile",
                        fontSize = 20.sp,
                        fontWeight = FontWeight.Bold,
                        color = colors.textPrimary,
                        letterSpacing = (-0.3).sp
                    )
                    Text(
                        text = "Personalized targets, allergens & health shield",
                        fontSize = 11.5.sp,
                        color = colors.textMuted
                    )
                }
            }
        }

        // SECTION 1: HEALTH GOALS (Step 1)
        item {
            Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "HEALTH GOALS & TARGETS",
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Bold,
                        color = colors.textMuted,
                        letterSpacing = 0.5.sp,
                        modifier = Modifier.padding(start = 4.dp)
                    )
                    Text(
                        text = "Edit",
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Bold,
                        color = colors.accentEmerald,
                        modifier = Modifier
                            .clip(RoundedCornerShape(6.dp))
                            .clickable { showEditGoalsDialog = true }
                            .padding(horizontal = 8.dp, vertical = 2.dp)
                    )
                }

                SettingsSectionCard {
                    SettingsItemRow(
                        icon = Icons.Default.TrackChanges,
                        iconBgColor = Color(0xFF10B981),
                        title = "Active Health Goals",
                        subtitle = userProfile.healthGoals.joinToString(" • ").ifEmpty { "Weight Loss & Caloric Deficit" },
                        trailing = {
                            Icon(
                                imageVector = Icons.Default.Edit,
                                contentDescription = "Edit Goals",
                                tint = colors.textMuted,
                                modifier = Modifier.size(16.dp)
                            )
                        },
                        onClick = { showEditGoalsDialog = true }
                    )
                }
            }
        }

        // SECTION 2: IMMUNOLOGICAL GUARDS & ALLERGENS (Step 2)
        item {
            Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "IMMUNOLOGICAL GUARDS",
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Bold,
                        color = colors.textMuted,
                        letterSpacing = 0.5.sp,
                        modifier = Modifier.padding(start = 4.dp)
                    )
                    Text(
                        text = "Manage",
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Bold,
                        color = colors.accentRed,
                        modifier = Modifier
                            .clip(RoundedCornerShape(6.dp))
                            .clickable { showEditAllergensDialog = true }
                            .padding(horizontal = 8.dp, vertical = 2.dp)
                    )
                }

                SettingsSectionCard {
                    SettingsItemRow(
                        icon = Icons.Default.Warning,
                        iconBgColor = Color(0xFFEF4444),
                        title = "Allergies & Sensitivities",
                        subtitle = userProfile.allergies.joinToString(", ").ifEmpty { "No allergen triggers registered" },
                        subtitleColor = if (userProfile.allergies.isNotEmpty()) colors.accentRed else colors.textSecondary,
                        trailing = {
                            Surface(
                                color = colors.accentRed.copy(alpha = 0.15f),
                                shape = RoundedCornerShape(6.dp)
                            ) {
                                Text(
                                    text = if (userProfile.allergies.isNotEmpty()) "Class IV Alert" else "Clear",
                                    fontSize = 10.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = if (userProfile.allergies.isNotEmpty()) colors.accentRed else colors.accentEmerald,
                                    modifier = Modifier.padding(horizontal = 7.dp, vertical = 3.dp)
                                )
                            }
                        },
                        onClick = { showEditAllergensDialog = true }
                    )
                }
            }
        }

        // SECTION 3: METABOLIC & NUTRITION PROTOCOL (Step 3)
        item {
            Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "METABOLIC & NUTRITION PROTOCOL",
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Bold,
                        color = colors.textMuted,
                        letterSpacing = 0.5.sp,
                        modifier = Modifier.padding(start = 4.dp)
                    )
                    Text(
                        text = "Change",
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Bold,
                        color = colors.accentBlue,
                        modifier = Modifier
                            .clip(RoundedCornerShape(6.dp))
                            .clickable { showEditDietDialog = true }
                            .padding(horizontal = 8.dp, vertical = 2.dp)
                    )
                }

                SettingsSectionCard {
                    SettingsItemRow(
                        icon = Icons.Default.Spa,
                        iconBgColor = Color(0xFF0EA5E9),
                        title = "Dietary Philosophy",
                        subtitle = userProfile.dietaryPhilosophy,
                        trailing = {
                            Icon(
                                imageVector = Icons.Default.Edit,
                                contentDescription = "Edit Diet",
                                tint = colors.textMuted,
                                modifier = Modifier.size(16.dp)
                            )
                        },
                        onClick = { showEditDietDialog = true }
                    )
                }
            }
        }

        // SECTION 4: BIOMETRICS & TARGETS (Step 4)
        item {
            Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "BIOMETRICS & DAILY TARGETS",
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Bold,
                        color = colors.textMuted,
                        letterSpacing = 0.5.sp,
                        modifier = Modifier.padding(start = 4.dp)
                    )
                    Text(
                        text = "Edit",
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Bold,
                        color = colors.accentEmerald,
                        modifier = Modifier
                            .clip(RoundedCornerShape(6.dp))
                            .clickable { showEditBiometricsDialog = true }
                            .padding(horizontal = 8.dp, vertical = 2.dp)
                    )
                }

                SettingsSectionCard {
                    SettingsItemRow(
                        icon = Icons.Default.Person,
                        iconBgColor = Color(0xFF8B5CF6),
                        title = "Age & Gender",
                        subtitle = "${userProfile.age} yrs • ${userProfile.gender}",
                        onClick = { showEditBiometricsDialog = true }
                    )
                    SettingsDivider()
                    SettingsItemRow(
                        icon = Icons.Default.Scale,
                        iconBgColor = Color(0xFF6366F1),
                        title = "Body Weight",
                        subtitle = "${userProfile.weightKg} kg",
                        onClick = { showEditBiometricsDialog = true }
                    )
                    SettingsDivider()
                    SettingsItemRow(
                        icon = Icons.Default.LocalFireDepartment,
                        iconBgColor = Color(0xFFF97316),
                        title = "Daily Caloric Ceiling",
                        subtitle = "${userProfile.targetCalories} kcal / day",
                        onClick = { showEditBiometricsDialog = true }
                    )
                    SettingsDivider()
                    SettingsItemRow(
                        icon = Icons.Default.WaterDrop,
                        iconBgColor = Color(0xFF38BDF8),
                        title = "Daily Hydration Target",
                        subtitle = "${userProfile.targetWaterMl} ml / day",
                        onClick = { showEditBiometricsDialog = true }
                    )
                }
            }
        }

        // SECTION 5: HEALTH CONDITIONS & MEDICATIONS (Step 5)
        item {
            Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "MEDICAL DIAGNOSES & MEDICATIONS",
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Bold,
                        color = colors.textMuted,
                        letterSpacing = 0.5.sp,
                        modifier = Modifier.padding(start = 4.dp)
                    )
                    Text(
                        text = "Modify",
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Bold,
                        color = Color(0xFFEC4899),
                        modifier = Modifier
                            .clip(RoundedCornerShape(6.dp))
                            .clickable { showEditMedicalDialog = true }
                            .padding(horizontal = 8.dp, vertical = 2.dp)
                    )
                }

                SettingsSectionCard {
                    // Medical Diagnoses
                    val conditionsStr = listOfNotNull(
                        if (userProfile.isHypertensive) "Hypertension Stage 1" else null,
                        if (userProfile.isDiabetic) "Type 2 Diabetes" else null,
                        if (userProfile.isCeliac) "Celiac" else null
                    ).ifEmpty { listOf("Normotensive / Managed") }.joinToString(", ")

                    SettingsItemRow(
                        icon = Icons.Default.MonitorHeart,
                        iconBgColor = Color(0xFFEC4899),
                        title = "Medical Diagnoses",
                        subtitle = conditionsStr,
                        onClick = { showEditMedicalDialog = true }
                    )

                    SettingsDivider()

                    // Active Medications
                    val medsStr = userProfile.activeMedicines.joinToString(", ").ifEmpty { "None active" }
                    SettingsItemRow(
                        icon = Icons.Default.Medication,
                        iconBgColor = Color(0xFFF59E0B),
                        title = "Active Medications",
                        subtitle = medsStr,
                        onClick = { showEditMedicalDialog = true }
                    )

                    SettingsDivider()

                    SettingsItemRow(
                        icon = Icons.Default.Shield,
                        iconBgColor = colors.accentEmerald,
                        title = "Health Shield Tier",
                        subtitle = userProfile.guardTier.ifBlank { "Strict (L4)" },
                        onClick = { showEditMedicalDialog = true }
                    )
                }
            }
        }

        item { Spacer(modifier = Modifier.height(30.dp)) }
    }

    // -------------------------------------------------------------------------
    // DIALOG 1: EDIT HEALTH GOALS
    // -------------------------------------------------------------------------
    if (showEditGoalsDialog) {
        val availableGoals = listOf(
            "Weight Loss & Caloric Deficit",
            "Blood Sugar & Diabetic Management",
            "Hypertension & Low Sodium",
            "Muscle Gain & High Protein",
            "Celiac Disease / Strict Gluten-Free",
            "Heart Health & Cardio"
        )
        val selectedGoals = remember { mutableStateListOf(*userProfile.healthGoals.toTypedArray()) }

        AlertDialog(
            onDismissRequest = { showEditGoalsDialog = false },
            title = {
                Text("Select Health Goals", fontWeight = FontWeight.Bold, fontSize = 18.sp, color = colors.textPrimary)
            },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text(
                        "NutriScan will continuously align all food scans, AI answers, and nutrient ceilings to these targets.",
                        fontSize = 12.sp,
                        color = colors.textMuted
                    )
                    Spacer(modifier = Modifier.height(4.dp))
                    availableGoals.forEach { goal ->
                        val isChecked = selectedGoals.contains(goal)
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(10.dp))
                                .background(if (isChecked) colors.primaryContainer.copy(alpha = 0.5f) else colors.surfaceContainerLow)
                                .clickable {
                                    if (isChecked) selectedGoals.remove(goal) else selectedGoals.add(goal)
                                }
                                .padding(horizontal = 12.dp, vertical = 10.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Checkbox(
                                checked = isChecked,
                                onCheckedChange = {
                                    if (it) selectedGoals.add(goal) else selectedGoals.remove(goal)
                                },
                                colors = CheckboxDefaults.colors(checkedColor = colors.primary)
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(goal, fontSize = 13.sp, fontWeight = FontWeight.Medium, color = colors.textPrimary)
                        }
                    }
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        val updated = userProfile.copy(
                            healthGoals = if (selectedGoals.isNotEmpty()) selectedGoals.toList() else listOf("Weight Loss & Caloric Deficit"),
                            isDiabetic = selectedGoals.contains("Blood Sugar & Diabetic Management"),
                            isHypertensive = selectedGoals.contains("Hypertension & Low Sodium"),
                            isCeliac = selectedGoals.contains("Celiac Disease / Strict Gluten-Free")
                        )
                        onProfileChange(updated)
                        showEditGoalsDialog = false
                        Toast.makeText(context, "Health goals updated & saved!", Toast.LENGTH_SHORT).show()
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = colors.accentEmerald)
                ) {
                    Text("Save Goals", color = Color.White)
                }
            },
            dismissButton = {
                TextButton(onClick = { showEditGoalsDialog = false }) {
                    Text("Cancel", color = colors.textMuted)
                }
            },
            containerColor = colors.surfaceContainerLowest,
            shape = RoundedCornerShape(18.dp)
        )
    }

    // -------------------------------------------------------------------------
    // DIALOG 2: EDIT ALLERGENS
    // -------------------------------------------------------------------------
    if (showEditAllergensDialog) {
        val standardAllergens = listOf(
            "Peanuts (Class IV IgE)",
            "Tree Nuts (Severe)",
            "Dairy / Lactose",
            "Gluten / Wheat",
            "Shellfish",
            "Eggs",
            "Soy",
            "Fish",
            "Sesame"
        )
        val selectedAllergies = remember { mutableStateListOf(*userProfile.allergies.toTypedArray()) }
        var customAllergen by remember { mutableStateOf("") }

        AlertDialog(
            onDismissRequest = { showEditAllergensDialog = false },
            title = {
                Text("Allergens & Sensitivities", fontWeight = FontWeight.Bold, fontSize = 18.sp, color = colors.textPrimary)
            },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text(
                        "NutriScan will immediately block and flag any scanned item containing these allergens.",
                        fontSize = 12.sp,
                        color = colors.textMuted
                    )
                    Spacer(modifier = Modifier.height(4.dp))
                    LazyColumn(
                        modifier = Modifier.heightIn(max = 280.dp),
                        verticalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        items(standardAllergens) { allergen ->
                            val isChecked = selectedAllergies.contains(allergen)
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clip(RoundedCornerShape(8.dp))
                                    .background(if (isChecked) colors.accentRed.copy(alpha = 0.12f) else colors.surfaceContainerLow)
                                    .clickable {
                                        if (isChecked) selectedAllergies.remove(allergen) else selectedAllergies.add(allergen)
                                    }
                                    .padding(horizontal = 10.dp, vertical = 8.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Checkbox(
                                    checked = isChecked,
                                    onCheckedChange = {
                                        if (it) selectedAllergies.add(allergen) else selectedAllergies.remove(allergen)
                                    },
                                    colors = CheckboxDefaults.colors(checkedColor = colors.accentRed)
                                )
                                Spacer(modifier = Modifier.width(6.dp))
                                Text(allergen, fontSize = 12.5.sp, fontWeight = FontWeight.Medium, color = colors.textPrimary)
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(4.dp))
                    OutlinedTextField(
                        value = customAllergen,
                        onValueChange = { customAllergen = it },
                        placeholder = { Text("Add custom trigger (e.g. Mustard, Sulfites)", fontSize = 11.sp) },
                        trailingIcon = {
                            if (customAllergen.isNotBlank()) {
                                IconButton(onClick = {
                                    if (customAllergen.isNotBlank() && !selectedAllergies.contains(customAllergen.trim())) {
                                        selectedAllergies.add(customAllergen.trim())
                                        customAllergen = ""
                                    }
                                }) {
                                    Icon(Icons.Default.Add, contentDescription = "Add", tint = colors.accentEmerald)
                                }
                            }
                        },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(10.dp)
                    )
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        val updated = userProfile.copy(allergies = selectedAllergies.toList())
                        onProfileChange(updated)
                        showEditAllergensDialog = false
                        Toast.makeText(context, "Allergens updated & locked!", Toast.LENGTH_SHORT).show()
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = colors.accentEmerald)
                ) {
                    Text("Save Allergens", color = Color.White)
                }
            },
            dismissButton = {
                TextButton(onClick = { showEditAllergensDialog = false }) {
                    Text("Cancel", color = colors.textMuted)
                }
            },
            containerColor = colors.surfaceContainerLowest,
            shape = RoundedCornerShape(18.dp)
        )
    }

    // -------------------------------------------------------------------------
    // DIALOG 3: EDIT DIETARY PHILOSOPHY
    // -------------------------------------------------------------------------
    if (showEditDietDialog) {
        val dietOptions = listOf(
            "Clean Whole Foods, Mediterranean",
            "Low Carb / Ketogenic",
            "High Protein Bodybuilding",
            "Strict Vegan (100% Plant-Based)",
            "Paleolithic / Whole Foods",
            "DASH Cardiovascular Protocol",
            "Intermittent Fasting (16:8)"
        )
        var selectedDiet by remember { mutableStateOf(userProfile.dietaryPhilosophy) }

        AlertDialog(
            onDismissRequest = { showEditDietDialog = false },
            title = {
                Text("Select Dietary Philosophy", fontWeight = FontWeight.Bold, fontSize = 18.sp, color = colors.textPrimary)
            },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text("NutriScan will tailor meal recommendations and AI advice to this eating style.", fontSize = 12.sp, color = colors.textMuted)
                    Spacer(modifier = Modifier.height(4.dp))
                    dietOptions.forEach { opt ->
                        val isSelected = selectedDiet == opt
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(10.dp))
                                .background(if (isSelected) colors.primaryContainer.copy(alpha = 0.5f) else colors.surfaceContainerLow)
                                .clickable { selectedDiet = opt }
                                .padding(horizontal = 12.dp, vertical = 10.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            RadioButton(
                                selected = isSelected,
                                onClick = { selectedDiet = opt },
                                colors = RadioButtonDefaults.colors(selectedColor = colors.primary)
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(opt, fontSize = 13.sp, fontWeight = FontWeight.Medium, color = colors.textPrimary)
                        }
                    }
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        val updated = userProfile.copy(
                            dietaryPhilosophy = selectedDiet,
                            isVegan = selectedDiet.contains("Vegan")
                        )
                        onProfileChange(updated)
                        showEditDietDialog = false
                        Toast.makeText(context, "Dietary philosophy saved!", Toast.LENGTH_SHORT).show()
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = colors.accentEmerald)
                ) {
                    Text("Confirm Diet", color = Color.White)
                }
            },
            dismissButton = {
                TextButton(onClick = { showEditDietDialog = false }) {
                    Text("Cancel", color = colors.textMuted)
                }
            },
            containerColor = colors.surfaceContainerLowest,
            shape = RoundedCornerShape(18.dp)
        )
    }

    // -------------------------------------------------------------------------
    // DIALOG 4: EDIT BIOMETRICS & TARGETS
    // -------------------------------------------------------------------------
    if (showEditBiometricsDialog) {
        var ageText by remember { mutableStateOf(userProfile.age.toString()) }
        var weightText by remember { mutableStateOf(userProfile.weightKg.toString()) }
        var calText by remember { mutableStateOf(userProfile.targetCalories.toString()) }
        var waterText by remember { mutableStateOf(userProfile.targetWaterMl.toString()) }
        var selectedGender by remember { mutableStateOf(userProfile.gender) }

        AlertDialog(
            onDismissRequest = { showEditBiometricsDialog = false },
            title = {
                Text("Edit Biometrics & Daily Goals", fontWeight = FontWeight.Bold, fontSize = 18.sp, color = colors.textPrimary)
            },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        OutlinedTextField(
                            value = ageText,
                            onValueChange = { ageText = it },
                            label = { Text("Age") },
                            suffix = { Text("yrs") },
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                            singleLine = true,
                            modifier = Modifier.weight(1f),
                            shape = RoundedCornerShape(10.dp)
                        )
                        OutlinedTextField(
                            value = weightText,
                            onValueChange = { weightText = it },
                            label = { Text("Weight") },
                            suffix = { Text("kg") },
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                            singleLine = true,
                            modifier = Modifier.weight(1f),
                            shape = RoundedCornerShape(10.dp)
                        )
                    }

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        listOf("Male", "Female", "Other").forEach { g ->
                            FilterChip(
                                selected = selectedGender == g,
                                onClick = { selectedGender = g },
                                label = { Text(g, fontSize = 11.5.sp) }
                            )
                        }
                    }

                    OutlinedTextField(
                        value = calText,
                        onValueChange = { calText = it },
                        label = { Text("Daily Caloric Ceiling") },
                        suffix = { Text("kcal") },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(10.dp)
                    )

                    OutlinedTextField(
                        value = waterText,
                        onValueChange = { waterText = it },
                        label = { Text("Daily Hydration Target") },
                        suffix = { Text("ml") },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(10.dp)
                    )
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        val newAge = ageText.toIntOrNull() ?: userProfile.age
                        val newWeight = weightText.toIntOrNull() ?: userProfile.weightKg
                        val newCals = calText.toIntOrNull() ?: userProfile.targetCalories
                        val newWater = waterText.toIntOrNull() ?: userProfile.targetWaterMl

                        val updated = userProfile.copy(
                            age = newAge,
                            gender = selectedGender,
                            weightKg = newWeight,
                            targetCalories = newCals,
                            targetWaterMl = newWater
                        )
                        onProfileChange(updated)
                        showEditBiometricsDialog = false
                        Toast.makeText(context, "Biometrics & targets saved to database!", Toast.LENGTH_SHORT).show()
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = colors.accentEmerald)
                ) {
                    Text("Save Targets", color = Color.White)
                }
            },
            dismissButton = {
                TextButton(onClick = { showEditBiometricsDialog = false }) {
                    Text("Cancel", color = colors.textMuted)
                }
            },
            containerColor = colors.surfaceContainerLowest,
            shape = RoundedCornerShape(18.dp)
        )
    }

    // -------------------------------------------------------------------------
    // DIALOG 5: EDIT MEDICAL CONDITIONS & MEDICATIONS
    // -------------------------------------------------------------------------
    if (showEditMedicalDialog) {
        var isDiabetic by remember { mutableStateOf(userProfile.isDiabetic) }
        var isHypertensive by remember { mutableStateOf(userProfile.isHypertensive) }
        var isCeliac by remember { mutableStateOf(userProfile.isCeliac) }
        var medsText by remember { mutableStateOf(userProfile.activeMedicines.joinToString(", ")) }
        var shieldTier by remember { mutableStateOf(userProfile.guardTier) }

        AlertDialog(
            onDismissRequest = { showEditMedicalDialog = false },
            title = {
                Text("Medical Diagnoses & Prescriptions", fontWeight = FontWeight.Bold, fontSize = 18.sp, color = colors.textPrimary)
            },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Text(
                        "Nutri AI cross-checks all food scans for safe nutrient combinations.",
                        fontSize = 11.5.sp,
                        color = colors.textMuted
                    )

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text("Type 2 Diabetes (Sugar ceiling)", fontSize = 13.sp, color = colors.textPrimary)
                        Switch(
                            checked = isDiabetic,
                            onCheckedChange = { isDiabetic = it },
                            colors = SwitchDefaults.colors(checkedThumbColor = colors.primary)
                        )
                    }

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text("Hypertension (DASH Sodium limit)", fontSize = 13.sp, color = colors.textPrimary)
                        Switch(
                            checked = isHypertensive,
                            onCheckedChange = { isHypertensive = it },
                            colors = SwitchDefaults.colors(checkedThumbColor = colors.primary)
                        )
                    }

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text("Celiac Disease (Gluten-Free)", fontSize = 13.sp, color = colors.textPrimary)
                        Switch(
                            checked = isCeliac,
                            onCheckedChange = { isCeliac = it },
                            colors = SwitchDefaults.colors(checkedThumbColor = colors.primary)
                        )
                    }

                    Spacer(modifier = Modifier.height(2.dp))

                    OutlinedTextField(
                        value = medsText,
                        onValueChange = { medsText = it },
                        label = { Text("Active Prescriptions (comma-separated)") },
                        placeholder = { Text("e.g. Lisinopril 10mg, Amlodipine 5mg") },
                        singleLine = false,
                        maxLines = 3,
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(10.dp)
                    )
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        val parsedMeds = medsText.split(",")
                            .map { it.trim() }
                            .filter { it.isNotBlank() }

                        val updated = userProfile.copy(
                            isDiabetic = isDiabetic,
                            isHypertensive = isHypertensive,
                            isCeliac = isCeliac,
                            activeMedicines = parsedMeds,
                            guardTier = shieldTier.ifBlank { "Strict (L4)" }
                        )
                        onProfileChange(updated)
                        showEditMedicalDialog = false
                        Toast.makeText(context, "Health profile updated!", Toast.LENGTH_SHORT).show()
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = colors.accentEmerald)
                ) {
                    Text("Save Medical Profile", color = Color.White)
                }
            },
            dismissButton = {
                TextButton(onClick = { showEditMedicalDialog = false }) {
                    Text("Cancel", color = colors.textMuted)
                }
            },
            containerColor = colors.surfaceContainerLowest,
            shape = RoundedCornerShape(18.dp)
        )
    }
}

// =========================================================================
// 4. DATA & STORAGE DEDICATED SUBPAGE
// =========================================================================
@Composable
private fun DataStorageSubScreen(
    healthConnectSync: Boolean,
    onHealthConnectSyncChange: (Boolean) -> Unit,
    onResetVault: () -> Unit,
    onBack: () -> Unit
) {
    val colors = LocalNutriColors.current

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .background(colors.background)
            .padding(horizontal = 16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        item {
            Spacer(modifier = Modifier.windowInsetsTopHeight(WindowInsets.statusBars))
            Spacer(modifier = Modifier.height(2.dp))
        }

        // Top App Bar with Back Arrow
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                IconButton(
                    onClick = onBack,
                    modifier = Modifier
                        .size(38.dp)
                        .clip(RoundedCornerShape(10.dp))
                        .background(colors.surfaceVariant)
                ) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                        contentDescription = "Back",
                        tint = colors.textPrimary,
                        modifier = Modifier.size(20.dp)
                    )
                }

                Spacer(modifier = Modifier.width(12.dp))

                Text(
                    text = "Data & Storage",
                    fontSize = 20.sp,
                    fontWeight = FontWeight.Bold,
                    color = colors.textPrimary,
                    letterSpacing = (-0.3).sp
                )
            }
        }

        // Section: Synchronization & Storage
        item {
            Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                Text(
                    text = "SYNCHRONIZATION & STORAGE",
                    fontSize = 11.sp,
                    fontWeight = FontWeight.Bold,
                    color = colors.textMuted,
                    letterSpacing = 0.5.sp,
                    modifier = Modifier.padding(start = 4.dp)
                )

                SettingsSectionCard {
                    // Health Connect (Android)
                    SettingsItemRow(
                        icon = Icons.Default.SyncAlt,
                        iconBgColor = Color(0xFF06B6D4),
                        title = "Health Connect",
                        subtitle = "Active burn, cadence & dietary sync",
                        trailing = {
                            Switch(
                                checked = healthConnectSync,
                                onCheckedChange = onHealthConnectSyncChange,
                                colors = SwitchDefaults.colors(
                                    checkedThumbColor = Color.White,
                                    checkedTrackColor = colors.accentEmerald,
                                    uncheckedThumbColor = colors.textMuted,
                                    uncheckedTrackColor = colors.surfaceVariant
                                )
                            )
                        }
                    )
                }
            }
        }

        // Section: Storage Management
        item {
            Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                Text(
                    text = "STORAGE MANAGEMENT",
                    fontSize = 11.sp,
                    fontWeight = FontWeight.Bold,
                    color = colors.textMuted,
                    letterSpacing = 0.5.sp,
                    modifier = Modifier.padding(start = 4.dp)
                )

                SettingsSectionCard {
                    SettingsItemRow(
                        icon = Icons.Default.DeleteSweep,
                        iconBgColor = Color(0xFFEF4444),
                        title = "Purge Local Storage",
                        titleColor = colors.accentRed,
                        subtitle = "Clear offline scan cache & local logs",
                        subtitleColor = colors.accentRed.copy(alpha = 0.8f),
                        trailing = {
                            Icon(
                                imageVector = Icons.AutoMirrored.Filled.ArrowForwardIos,
                                contentDescription = null,
                                tint = colors.accentRed.copy(alpha = 0.7f),
                                modifier = Modifier.size(14.dp)
                            )
                        },
                        onClick = onResetVault
                    )
                }
            }
        }

        item { Spacer(modifier = Modifier.height(30.dp)) }
    }
}

// =========================================================================
// REUSABLE SETTINGS COMPONENTS
// =========================================================================
@Composable
private fun SettingsSectionCard(
    modifier: Modifier = Modifier,
    content: @Composable ColumnScope.() -> Unit
) {
    val colors = LocalNutriColors.current
    Card(
        modifier = modifier.fillMaxWidth(),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = colors.surface),
        border = androidx.compose.foundation.BorderStroke(1.dp, colors.cardBorder)
    ) {
        Column(modifier = Modifier.fillMaxWidth()) {
            content()
        }
    }
}

@Composable
private fun SettingsItemRow(
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    iconBgColor: Color,
    iconTint: Color = Color.White,
    title: String,
    titleColor: Color = LocalNutriColors.current.textPrimary,
    subtitle: String? = null,
    subtitleColor: Color = LocalNutriColors.current.textMuted,
    enabled: Boolean = true,
    trailing: @Composable (() -> Unit)? = null,
    onClick: (() -> Unit)? = null
) {
    val colors = LocalNutriColors.current
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .then(
                if (onClick != null && enabled) Modifier.clickable(onClick = onClick)
                else Modifier
            )
            .padding(horizontal = 16.dp, vertical = 12.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Box(
            modifier = Modifier
                .size(38.dp)
                .clip(CircleShape)
                .background(if (enabled) iconBgColor else colors.surfaceVariant),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = if (enabled) iconTint else colors.textMuted,
                modifier = Modifier.size(19.dp)
            )
        }

        Spacer(modifier = Modifier.width(14.dp))

        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = title,
                fontSize = 14.sp,
                fontWeight = FontWeight.SemiBold,
                color = if (enabled) titleColor else colors.textMuted
            )
            if (!subtitle.isNullOrBlank()) {
                Spacer(modifier = Modifier.height(2.dp))
                Text(
                    text = subtitle,
                    fontSize = 12.sp,
                    color = if (enabled) subtitleColor else colors.textMuted.copy(alpha = 0.7f),
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
        }

        if (trailing != null) {
            Spacer(modifier = Modifier.width(8.dp))
            trailing()
        }
    }
}

@Composable
private fun SettingsDivider() {
    HorizontalDivider(
        color = LocalNutriColors.current.cardBorder.copy(alpha = 0.5f),
        thickness = 0.5.dp,
        modifier = Modifier.padding(start = 68.dp, end = 16.dp)
    )
}

// =========================================================================
// 5. PRIVACY POLICY DEDICATED SUBPAGE
// =========================================================================
@Composable
private fun PrivacyPolicySubScreen(
    onBack: () -> Unit
) {
    val colors = LocalNutriColors.current

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .background(colors.background)
            .padding(horizontal = 16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        item {
            Spacer(modifier = Modifier.windowInsetsTopHeight(WindowInsets.statusBars))
            Spacer(modifier = Modifier.height(2.dp))
        }

        // Top App Bar with Back Arrow
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                IconButton(
                    onClick = onBack,
                    modifier = Modifier
                        .size(38.dp)
                        .clip(RoundedCornerShape(10.dp))
                        .background(colors.surfaceVariant)
                ) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                        contentDescription = "Back",
                        tint = colors.textPrimary,
                        modifier = Modifier.size(20.dp)
                    )
                }

                Spacer(modifier = Modifier.width(12.dp))

                Column {
                    Text(
                        text = "Privacy Policy",
                        fontSize = 20.sp,
                        fontWeight = FontWeight.Bold,
                        color = colors.textPrimary,
                        letterSpacing = (-0.3).sp
                    )
                    Text(
                        text = "Last updated: October 2026 • v5.0.1",
                        fontSize = 11.5.sp,
                        color = colors.textMuted
                    )
                }
            }
        }

        // Section 1: Overview
        item {
            PolicyDocumentCard(
                title = "1. Privacy Commitment",
                content = "NutriScan is engineered with a strict privacy-first architecture. We believe your dietary habits, health goals, and food records belong solely to you. This Privacy Policy outlines our transparent data handling principles, explaining precisely what data is collected, how it is secured, and your irrevocable rights to complete data erasure."
            )
        }

        // Section 2: Data Collection
        item {
            PolicyDocumentCard(
                title = "2. Information We Process",
                content = "• Scanned Barcodes & Nutrition Lookups: Barcode inputs (UPC/EAN) are matched against open nutritional datasets to evaluate macronutrients, NOVA processing tiers, and additives.\n\n• Allergen & Biometric Flags: Dietary constraints (e.g. Gluten, Tree Nuts, Dairy) configured in your profile are stored to provide automated warning badges.\n\n• Authentication & Identity: If you authenticate via Google Sign-In, we store your email address and display name strictly for session persistence across authorized devices."
            )
        }

        // Section 3: On-Device Processing
        item {
            PolicyDocumentCard(
                title = "3. On-Device Edge Computing",
                content = "Whenever enabled, camera frames, barcode recognition, and immediate safety evaluations occur locally on your smartphone processor. Live camera feeds are never streamed or uploaded to remote cloud servers."
            )
        }

        // Section 4: Cloud Sync & Cryptography
        item {
            PolicyDocumentCard(
                title = "4. Cryptographic Vault Storage",
                content = "Synchronized diagnostic preferences and logged food items are transmitted over TLS 1.3 encrypted tunnels. Stored records are safeguarded with modern AES-256 standard encryption at rest in our secure cloud vaults."
            )
        }

        // Section 5: Zero Monetization of Health Data
        item {
            PolicyDocumentCard(
                title = "5. Zero Third-Party Advertising or Sale",
                content = "NutriScan does not sell, rent, monetize, or broker personal health data, dietary records, or allergen flags to third-party advertisers, insurance agencies, or data brokers. Your nutritional profile is strictly confidential."
            )
        }

        // Section 6: User Rights & Complete Purge
        item {
            PolicyDocumentCard(
                title = "6. GDPR, CCPA & Complete Purge Rights",
                content = "You retain absolute ownership of your personal profile. You may permanently delete your user account and all associated cloud-synced records at any time using the 'Delete Account' control in the Account Hub. Deletion permanently erases your identity and records from all systems."
            )
        }

        item { Spacer(modifier = Modifier.height(26.dp)) }
    }
}

// =========================================================================
// 6. TERMS & CONDITIONS DEDICATED SUBPAGE
// =========================================================================
@Composable
private fun TermsConditionsSubScreen(
    onBack: () -> Unit
) {
    val colors = LocalNutriColors.current

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .background(colors.background)
            .padding(horizontal = 16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        item {
            Spacer(modifier = Modifier.windowInsetsTopHeight(WindowInsets.statusBars))
            Spacer(modifier = Modifier.height(2.dp))
        }

        // Top App Bar with Back Arrow
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                IconButton(
                    onClick = onBack,
                    modifier = Modifier
                        .size(38.dp)
                        .clip(RoundedCornerShape(10.dp))
                        .background(colors.surfaceVariant)
                ) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                        contentDescription = "Back",
                        tint = colors.textPrimary,
                        modifier = Modifier.size(20.dp)
                    )
                }

                Spacer(modifier = Modifier.width(12.dp))

                Column {
                    Text(
                        text = "Terms & Conditions",
                        fontSize = 20.sp,
                        fontWeight = FontWeight.Bold,
                        color = colors.textPrimary,
                        letterSpacing = (-0.3).sp
                    )
                    Text(
                        text = "Legally Binding Agreement • October 2026",
                        fontSize = 11.5.sp,
                        color = colors.textMuted
                    )
                }
            }
        }

        // Section 1: Agreement
        item {
            PolicyDocumentCard(
                title = "1. Acceptance of Terms",
                content = "By installing, accessing, or utilizing the NutriScan mobile application, you agree to be legally bound by these Terms and Conditions. If you disagree with any portion of these provisions, you must discontinue using the application immediately."
            )
        }

        // Section 2: Health & Nutritional Disclaimer (Important)
        item {
            PolicyDocumentCard(
                title = "2. Health & Nutritional Disclaimer (Important)",
                content = "NUTRISCAN IS AN INFORMATIONAL NUTRITIONAL COMPANION AND IS NOT A SUBSTITUTE FOR PROFESSIONAL MEDICAL ADVICE.\n\nThe allergen identification systems and nutritional classifications are assistive informational indicators. THEY DO NOT REPLACE PHYSICAL INSPECTION OF FOOD PACKAGING OR THE DIRECT ADVICE OF LICENSED HEALTHCARE PROVIDERS.\n\nFood producers frequently adjust ingredient formulations and manufacturing processes without notice. For individuals with severe allergies, always inspect physical product labels directly."
            )
        }

        // Section 3: Database & Scanner Accuracy
        item {
            PolicyDocumentCard(
                title = "3. Product Accuracy & Variance",
                content = "NutriScan aggregates ingredient data from official public databases and manufacturer disclosures. While we strive for rigorous precision, we do not warrant that all nutritional calculations, additive flags, or allergen screenings are entirely comprehensive or error-free."
            )
        }

        // Section 4: Permitted Use & User Obligations
        item {
            PolicyDocumentCard(
                title = "4. Permitted Use & Account Conduct",
                content = "You agree to utilize NutriScan strictly for personal, non-commercial nutritional analysis. You may not attempt to reverse engineer, decompile, scrape, or disrupt the scanning engines, application APIs, or cloud infrastructure."
            )
        }

        // Section 5: Intellectual Property
        item {
            PolicyDocumentCard(
                title = "5. Intellectual Property",
                content = "All proprietary algorithms, UI designs, scoring indexes, visual themes, logos, and software code within NutriScan are the exclusive intellectual property of NutriScan and its licensors. All rights not expressly granted are reserved."
            )
        }

        // Section 6: Limitation of Liability
        item {
            PolicyDocumentCard(
                title = "6. Limitation of Liability",
                content = "To the fullest extent permitted by law, NutriScan, its creators, and affiliates shall not be liable for any direct, indirect, incidental, or consequential damages resulting from dietary mistakes, unexpected allergic episodes, or reliance on nutritional data provided within the app."
            )
        }

        // Section 7: Termination
        item {
            PolicyDocumentCard(
                title = "7. Termination of Service",
                content = "We reserve the right to revoke or suspend account access at our discretion if these Terms are violated. You may terminate your relationship with NutriScan at any time by deleting your account."
            )
        }

        item { Spacer(modifier = Modifier.height(26.dp)) }
    }
}

@Composable
private fun PolicyDocumentCard(
    title: String,
    content: String
) {
    val colors = LocalNutriColors.current
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = colors.surface),
        border = androidx.compose.foundation.BorderStroke(1.dp, colors.cardBorder)
    ) {
        Column(modifier = Modifier.padding(18.dp)) {
            Text(
                text = title,
                fontSize = 14.5.sp,
                fontWeight = FontWeight.Bold,
                color = colors.textPrimary
            )
            Spacer(modifier = Modifier.height(8.dp))
            Text(
                text = content,
                fontSize = 12.5.sp,
                color = colors.textSecondary,
                lineHeight = 18.sp
            )
        }
    }
}

// =========================================================================
// 7. NOTIFICATIONS DEDICATED SUBPAGE
// =========================================================================
@Composable
private fun NotificationsSubScreen(
    notifications: List<AppNotification>,
    onMarkAllAsRead: () -> Unit,
    onClearAll: () -> Unit,
    onBack: () -> Unit
) {
    val colors = LocalNutriColors.current

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .background(colors.background)
            .padding(horizontal = 16.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        item {
            Spacer(modifier = Modifier.windowInsetsTopHeight(WindowInsets.statusBars))
            Spacer(modifier = Modifier.height(2.dp))
        }

        // Top App Bar
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                IconButton(
                    onClick = onBack,
                    modifier = Modifier
                        .size(38.dp)
                        .clip(RoundedCornerShape(10.dp))
                        .background(colors.surfaceVariant)
                ) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                        contentDescription = "Back",
                        tint = colors.textPrimary,
                        modifier = Modifier.size(20.dp)
                    )
                }

                Spacer(modifier = Modifier.width(12.dp))

                Text(
                    text = "Notifications",
                    fontSize = 20.sp,
                    fontWeight = FontWeight.Bold,
                    color = colors.textPrimary,
                    letterSpacing = (-0.3).sp,
                    modifier = Modifier.weight(1f)
                )

                if (notifications.isNotEmpty()) {
                    TextButton(onClick = onMarkAllAsRead) {
                        Text(
                            text = "Mark all read",
                            fontSize = 12.sp,
                            fontWeight = FontWeight.SemiBold,
                            color = colors.accentEmerald
                        )
                    }
                }
            }
        }

        if (notifications.isEmpty()) {
            item {
                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(top = 40.dp),
                    shape = RoundedCornerShape(18.dp),
                    colors = CardDefaults.cardColors(containerColor = colors.surface),
                    border = androidx.compose.foundation.BorderStroke(1.dp, colors.cardBorder)
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 48.dp, horizontal = 24.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.Center
                    ) {
                        Box(
                            modifier = Modifier
                                .size(56.dp)
                                .clip(CircleShape)
                                .background(colors.surfaceVariant),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = Icons.Default.NotificationsNone,
                                contentDescription = null,
                                tint = colors.textMuted,
                                modifier = Modifier.size(28.dp)
                            )
                        }
                        Spacer(modifier = Modifier.height(14.dp))
                        Text(
                            text = "No Notifications",
                            fontSize = 16.sp,
                            fontWeight = FontWeight.Bold,
                            color = colors.textPrimary
                        )
                        Spacer(modifier = Modifier.height(6.dp))
                        Text(
                            text = "You're all caught up! New feature updates, security alerts, and nutrition tips will appear here.",
                            fontSize = 12.5.sp,
                            color = colors.textSecondary,
                            textAlign = TextAlign.Center,
                            lineHeight = 18.sp
                        )
                    }
                }
            }
        } else {
            items(notifications.size) { index ->
                val item = notifications[index]
                NotificationCardItem(notification = item)
            }

            item {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(top = 8.dp),
                    horizontalArrangement = Arrangement.Center
                ) {
                    TextButton(onClick = onClearAll) {
                        Icon(
                            imageVector = Icons.Default.DeleteOutline,
                            contentDescription = null,
                            tint = colors.textMuted,
                            modifier = Modifier.size(16.dp)
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            text = "Clear All Notifications",
                            fontSize = 12.5.sp,
                            fontWeight = FontWeight.Medium,
                            color = colors.textMuted
                        )
                    }
                }
            }
        }

        item { Spacer(modifier = Modifier.height(30.dp)) }
    }
}

@Composable
private fun NotificationCardItem(notification: AppNotification) {
    val colors = LocalNutriColors.current

    val (iconBg, iconTint, iconVec) = when (notification.type) {
        NotificationType.UPDATE -> Triple(
            Color(0xFF10B981).copy(alpha = 0.15f),
            Color(0xFF059669),
            Icons.Default.NewReleases
        )
        NotificationType.ALERT -> Triple(
            Color(0xFFEF4444).copy(alpha = 0.15f),
            Color(0xFFDC2626),
            Icons.Default.Warning
        )
        NotificationType.SYSTEM -> Triple(
            Color(0xFF3B82F6).copy(alpha = 0.15f),
            Color(0xFF2563EB),
            Icons.Default.Notifications
        )
    }

    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(
            containerColor = if (!notification.isRead) colors.surfaceVariant.copy(alpha = 0.6f) else colors.surface
        ),
        border = androidx.compose.foundation.BorderStroke(
            1.dp,
            if (!notification.isRead) colors.accentEmerald.copy(alpha = 0.35f) else colors.cardBorder
        )
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(14.dp),
            verticalAlignment = Alignment.Top
        ) {
            Box(
                modifier = Modifier
                    .size(38.dp)
                    .clip(RoundedCornerShape(10.dp))
                    .background(iconBg),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = iconVec,
                    contentDescription = null,
                    tint = iconTint,
                    modifier = Modifier.size(20.dp)
                )
            }

            Spacer(modifier = Modifier.width(12.dp))

            Column(modifier = Modifier.weight(1f)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text(
                        text = notification.title,
                        fontSize = 14.sp,
                        fontWeight = if (!notification.isRead) FontWeight.Bold else FontWeight.SemiBold,
                        color = colors.textPrimary,
                        modifier = Modifier.weight(1f)
                    )

                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Text(
                            text = notification.timestamp,
                            fontSize = 11.sp,
                            color = colors.textMuted
                        )
                        if (!notification.isRead) {
                            Spacer(modifier = Modifier.width(6.dp))
                            Box(
                                modifier = Modifier
                                    .size(7.dp)
                                    .clip(CircleShape)
                                    .background(Color(0xFFEF4444))
                            )
                        }
                    }
                }

                Spacer(modifier = Modifier.height(4.dp))

                Text(
                    text = notification.message,
                    fontSize = 12.sp,
                    color = colors.textSecondary,
                    lineHeight = 17.sp
                )
            }
        }
    }
}


