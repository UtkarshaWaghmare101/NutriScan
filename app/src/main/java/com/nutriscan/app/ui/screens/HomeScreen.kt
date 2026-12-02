package com.nutriscan.app.ui.screens

import androidx.compose.animation.animateContentSize
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.TrendingUp
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material.icons.automirrored.filled.Send
import androidx.compose.material.icons.outlined.DateRange
import androidx.compose.material.icons.outlined.Warning
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import com.nutriscan.app.data.MealItem
import com.nutriscan.app.data.NutritionManager
import com.nutriscan.app.data.UserMedicalProfile
import com.nutriscan.app.network.CloudflareClient
import com.nutriscan.app.ui.components.FormattedMarkdownText
import com.nutriscan.app.ui.theme.LocalNutriColors
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Date
import java.util.Locale

import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.animateFloat
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.zIndex
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalHapticFeedback
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

data class CalendarDayItem(
    val dayName: String,
    val dayNumber: String,
    val isToday: Boolean,
    val dateKey: String,
    val displayFormatted: String,
    val daySingleLetter: String,
    val dayNumberPadded: String
)

@Composable
fun HomeScreen(
    nutritionManager: NutritionManager,
    onQuickScan: (String) -> Unit,
    onOpenScanner: (String) -> Unit,
    onAddWater: (Int) -> Unit = {},
    onScrollVisibilityChanged: (Boolean) -> Unit = {},
    onOpenInsights: () -> Unit = {},
    onOpenProfile: () -> Unit = {}
) {
    val colors = LocalNutriColors.current
    val context = LocalContext.current
    val homeHaptic = LocalHapticFeedback.current
    var showQuickAskSheet by remember { mutableStateOf(false) }
    var quickAskInitialQuery by remember { mutableStateOf("") }
    var showFullScreenChat by remember { mutableStateOf(false) }
    var showNotificationSheet by remember { mutableStateOf(false) }
    var hasPendingTasks by remember { mutableStateOf(TaskReminderStorage.hasPendingTasks(context)) }

    // =========================================================
    // SCROLL STATE & HIDE/SHOW BOTTOM NAV BAR
    // =========================================================
    val homeListState = rememberLazyListState()
    var previousFirstVisibleItemIndex by remember { mutableIntStateOf(0) }
    var previousScrollOffset by remember { mutableIntStateOf(0) }

    LaunchedEffect(homeListState) {
        snapshotFlow {
            homeListState.firstVisibleItemIndex to homeListState.firstVisibleItemScrollOffset
        }.collect { (index, offset) ->
            if (index == 0 && offset < 30) {
                onScrollVisibilityChanged(true)
            } else {
                val scrollingDown = if (index != previousFirstVisibleItemIndex) {
                    index > previousFirstVisibleItemIndex
                } else {
                    offset > previousScrollOffset + 6
                }
                val scrollingUp = if (index != previousFirstVisibleItemIndex) {
                    index < previousFirstVisibleItemIndex
                } else {
                    offset < previousScrollOffset - 6
                }
                // Nav bar stays permanently visible per user instruction
                onScrollVisibilityChanged(true)
            }
            previousFirstVisibleItemIndex = index
            previousScrollOffset = offset
        }
    }

    val coroutineScope = rememberCoroutineScope()
    var isRefreshing by remember { mutableStateOf(false) }

    // Left-to-Right laser progress animation
    val laserTransition = rememberInfiniteTransition(label = "Laser")
    val laserProgress by laserTransition.animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 750, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "LaserProgress"
    )

    // Generate dynamic 15-day calendar: exactly 7 days before today to 7 days after today (15 days total)
    val calendarDays = remember {
        val list = mutableListOf<CalendarDayItem>()
        val cal = Calendar.getInstance()
        cal.add(Calendar.DAY_OF_YEAR, -7)

        val dayFormat = SimpleDateFormat("EEE", Locale.getDefault())
        val numFormat = SimpleDateFormat("d", Locale.getDefault())
        val keyFormat = SimpleDateFormat("yyyy-MM-dd", Locale.getDefault())
        val displayFormat = SimpleDateFormat("EEEE, MMM d", Locale.getDefault())
        val singleLetterFormat = SimpleDateFormat("EEEEE", Locale.getDefault())
        val todayCal = Calendar.getInstance()

        for (i in 0 until 15) {
            val isToday = cal.get(Calendar.DAY_OF_YEAR) == todayCal.get(Calendar.DAY_OF_YEAR) &&
                    cal.get(Calendar.YEAR) == todayCal.get(Calendar.YEAR)
            val dayNumInt = cal.get(Calendar.DAY_OF_MONTH)
            val dayPadded = String.format("%02d", dayNumInt)
            val dayLetter = singleLetterFormat.format(cal.time)
            list.add(
                CalendarDayItem(
                    dayName = dayFormat.format(cal.time),
                    dayNumber = numFormat.format(cal.time),
                    isToday = isToday,
                    dateKey = keyFormat.format(cal.time),
                    displayFormatted = displayFormat.format(cal.time),
                    daySingleLetter = dayLetter,
                    dayNumberPadded = dayPadded
                )
            )
            cal.add(Calendar.DAY_OF_YEAR, 1)
        }
        list
    }

    val calendarListState = rememberLazyListState(initialFirstVisibleItemIndex = 4)

    val todayDateFormatted = remember {
        SimpleDateFormat("EEEE, MMM d", Locale.getDefault()).format(Date())
    }

    val currentMonthYearFormatted = remember {
        SimpleDateFormat("MMMM yyyy", Locale.getDefault()).format(Date())
    }

    val animatedProgress by animateFloatAsState(
        targetValue = nutritionManager.calorieProgress,
        animationSpec = tween(durationMillis = 800),
        label = "CalorieArc"
    )

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(colors.background)
    ) {
        // =========================================================
        // TOP SINGLE LASER REFRESH LINE (RUNS LEFT TO RIGHT)
        // =========================================================
        if (isRefreshing) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(3.dp)
                    .align(Alignment.TopCenter)
                    .zIndex(100f)
                    .background(colors.surfaceContainerLow)
            ) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth(laserProgress)
                        .fillMaxHeight()
                        .background(
                            Brush.horizontalGradient(
                                colors = listOf(
                                    Color.Transparent,
                                    colors.primary.copy(alpha = 0.5f),
                                    colors.primary,
                                    Color(0xFF00FFB2)
                                )
                            )
                        )
                )
            }
        }

        LazyColumn(
            state = homeListState,
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = 20.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            item {
                Spacer(modifier = Modifier.windowInsetsTopHeight(WindowInsets.statusBars))
                Spacer(modifier = Modifier.height(2.dp))
            }

        // =========================================================
        // 1. TOP SECTION (ALL ABOVE THE HORIZONTAL LINE)
        //    Row 1: Brand Logo + Notification Badge + Profile Avatar
        //    Row 2: "Good morning, Elena" + Synced Status + Sync Icon
        // =========================================================
        item {
            Column(
                modifier = Modifier.fillMaxWidth(),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                // ROW 1: Sleek Brand Identity & Quick Profile Actions
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    // Modern Medical-Grade Brand Mark
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Column {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Text(
                                    text = "NUTRI",
                                    fontSize = 19.sp,
                                    fontWeight = FontWeight.Black,
                                    letterSpacing = 0.5.sp,
                                    color = colors.primary
                                )
                                Text(
                                    text = "SCAN",
                                    fontSize = 19.sp,
                                    fontWeight = FontWeight.Bold,
                                    letterSpacing = 2.sp,
                                    color = colors.textPrimary
                                )
                            }
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Box(
                                    modifier = Modifier
                                        .size(6.dp)
                                        .clip(CircleShape)
                                        .background(colors.primary)
                                )
                                Spacer(modifier = Modifier.width(5.dp))
                                Text(
                                    text = "AI SMART NUTRI SCANNER",
                                    fontSize = 9.sp,
                                    fontWeight = FontWeight.ExtraBold,
                                    letterSpacing = 1.1.sp,
                                    color = colors.textSecondary
                                )
                            }
                        }
                    }

                    // Notification Bell + Profile Avatar
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Box {
                            IconButton(
                                onClick = { showNotificationSheet = true },
                                modifier = Modifier.size(36.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Default.Notifications,
                                    contentDescription = "Notifications",
                                    tint = colors.textPrimary,
                                    modifier = Modifier.size(24.dp)
                                )
                            }
                            // Orange dot indicator - only shown when uncompleted tasks exist
                            if (hasPendingTasks) {
                                Box(
                                    modifier = Modifier
                                        .size(9.dp)
                                        .align(Alignment.TopEnd)
                                        .offset(x = (-4).dp, y = (4).dp)
                                        .clip(CircleShape)
                                        .background(Color(0xFFF97316))
                                        .border(1.5.dp, colors.surface, CircleShape)
                                )
                            }
                        }

                        // Unified User Avatar across all sections
                        val homeUser = remember { com.nutriscan.app.auth.GoogleAuthManager.getSavedUser(context) }
                        Box(
                            modifier = Modifier
                                .size(38.dp)
                                .clip(CircleShape)
                                .background(colors.primaryContainer)
                                .border(1.5.dp, colors.primary, CircleShape)
                                .clickable { onOpenProfile() },
                            contentAlignment = Alignment.Center
                        ) {
                            if (!homeUser?.photoUrl.isNullOrBlank()) {
                                coil.compose.AsyncImage(
                                    model = homeUser?.photoUrl,
                                    contentDescription = "Profile Photo",
                                    modifier = Modifier
                                        .fillMaxSize()
                                        .clip(CircleShape),
                                    contentScale = androidx.compose.ui.layout.ContentScale.Crop
                                )
                            } else {
                                val initial = (homeUser?.displayName ?: nutritionManager.userProfile.userName).take(1).uppercase()
                                Text(
                                    text = initial,
                                    color = colors.primary,
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 15.sp
                                )
                            }
                        }
                    }
                }

                // ROW 2: Dynamic time-based greeting (Good morning, Good afternoon, Good evening, Good night)
                val savedGoogle = remember { com.nutriscan.app.auth.GoogleAuthManager.getSavedUser(context) }
                val greetingFirstName = remember(savedGoogle, nutritionManager.userProfile.userName) {
                    val candidate = savedGoogle?.displayName?.trim()?.split(" ")?.firstOrNull()
                        ?: nutritionManager.userProfile.userName.trim().split(" ").firstOrNull()
                    if (candidate.isNullOrBlank() || candidate.equals("Elena", true) || candidate.equals("User", true)) {
                        "Friend"
                    } else {
                        candidate
                    }
                }

                val hour = java.util.Calendar.getInstance().get(java.util.Calendar.HOUR_OF_DAY)
                val timeGreeting = when (hour) {
                    in 5..11 -> "Good morning"
                    in 12..16 -> "Good afternoon"
                    in 17..20 -> "Good evening"
                    else -> "Good night"
                }

                Text(
                    text = "$timeGreeting, $greetingFirstName",
                    fontSize = 21.sp,
                    fontWeight = FontWeight.ExtraBold,
                    color = colors.textPrimary
                )

                // =========================================================
                // THEMED HORIZONTAL DIVIDER LINE (ELEVATED DIRECTLY BELOW GREETING)
                // =========================================================
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(top = 1.dp, bottom = 1.dp)
                        .height(1.5.dp)
                        .background(
                            Brush.horizontalGradient(
                                colors = listOf(
                                    colors.primary.copy(alpha = 0.7f),
                                    colors.primaryContainer.copy(alpha = 0.35f),
                                    colors.primary.copy(alpha = 0.1f),
                                    Color.Transparent
                                )
                            )
                        )
                )

                // =========================================================
                // MORPHING SEARCH BAR / INLINE AI CHAT CARD (SMOOTH ANIMATED EXPANSION)
                // =========================================================
                MorphingSearchAiCard(
                    nutritionManager = nutritionManager,
                    onSearch = { query ->
                        // Expand inline handled inside component
                    },
                    onOpenCamera = {
                        onOpenScanner("Search")
                    },
                    onOpenFullScreenChat = {
                        showFullScreenChat = true
                    }
                )

                // =========================================================
                // HEALTH SCORE HERO CARD (RESTORED TO HOMESCREEN)
                // =========================================================
                val dynamicHealthScore = remember(nutritionManager.recentScans.toList()) {
                    if (nutritionManager.recentScans.isEmpty()) {
                        0
                    } else {
                        val safeItems = nutritionManager.recentScans.count {
                            it.verdict == "GOOD_FIT" || it.verdict == "SAFE_MATCH" || (it.score >= 70 && it.hazardAlert.isBlank())
                        }
                        ((safeItems.toFloat() / nutritionManager.recentScans.size.toFloat()) * 100).toInt().coerceIn(0, 100)
                    }
                }
                val avoidedCount = remember(nutritionManager.recentScans.toList()) {
                    nutritionManager.recentScans.count { item ->
                        item.verdict == "AVOID_ALLERGEN" ||
                        item.verdict == "WARNING_RESTRICTED" ||
                        item.hazardAlert.isNotBlank()
                    }
                }
                val healthBadgeText = if (nutritionManager.recentScans.isEmpty()) "✨ Ready to Scan" else "✨ Managing Health Profile"
                val healthSubtitleText = if (nutritionManager.recentScans.isEmpty()) {
                    "No scans logged yet today. Scan any food to calculate your score."
                } else if (avoidedCount == 0) {
                    "Zero allergen red-flags detected across all scans today."
                } else {
                    "$avoidedCount allergen conflict${if (avoidedCount > 1) "s" else ""} safely intercepted today."
                }

                Surface(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(20.dp),
                    color = Color.Transparent
                ) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .background(
                                brush = Brush.linearGradient(
                                    colors = listOf(Color(0xFF67B026), Color(0xFF498C15))
                                ),
                                shape = RoundedCornerShape(20.dp)
                            )
                            .padding(horizontal = 16.dp, vertical = 14.dp)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Surface(
                                    shape = CircleShape,
                                    color = Color.White.copy(alpha = 0.22f)
                                ) {
                                    Text(
                                        text = healthBadgeText,
                                        fontSize = 10.sp,
                                        fontWeight = FontWeight.SemiBold,
                                        color = Color.White,
                                        maxLines = 1,
                                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                                    )
                                }
                                Spacer(modifier = Modifier.height(6.dp))
                                Text(
                                    text = "Today's Health Score",
                                    fontSize = 17.sp,
                                    color = Color.White,
                                    fontWeight = FontWeight.Bold,
                                    letterSpacing = (-0.2).sp,
                                    maxLines = 1
                                )
                                Spacer(modifier = Modifier.height(2.dp))
                                Text(
                                    text = healthSubtitleText,
                                    fontSize = 10.5.sp,
                                    color = Color.White.copy(alpha = 0.9f),
                                    lineHeight = 14.sp,
                                    maxLines = 2
                                )
                                Spacer(modifier = Modifier.height(10.dp))
                                Surface(
                                    onClick = onOpenInsights,
                                    shape = RoundedCornerShape(10.dp),
                                    color = Color.White
                                ) {
                                    Row(
                                        modifier = Modifier.padding(horizontal = 11.dp, vertical = 6.dp),
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(4.dp)
                                    ) {
                                        Text(
                                            text = "View Insights",
                                            fontSize = 11.sp,
                                            fontWeight = FontWeight.Bold,
                                            color = Color(0xFF2E7D32)
                                        )
                                        Icon(
                                            imageVector = Icons.AutoMirrored.Filled.ArrowForward,
                                            contentDescription = null,
                                            tint = Color(0xFF2E7D32),
                                            modifier = Modifier.size(11.dp)
                                        )
                                    }
                                }
                            }

                            Spacer(modifier = Modifier.width(10.dp))

                            // Circular Progress Ring (Driven by dynamic score)
                            HealthScoreRing(
                                score = dynamicHealthScore,
                                maxScore = 100,
                                size = 80.dp,
                                strokeWidth = 7.dp,
                                fontSize = 23
                            )
                        }
                    }
                }

                // =========================================================
                // FITBITE CALENDAR CARD (AS IN USER REFERENCE PHOTO)
                // =========================================================
                Card(
                    shape = RoundedCornerShape(20.dp),
                    colors = CardDefaults.cardColors(containerColor = colors.surfaceContainerLowest),
                    elevation = CardDefaults.cardElevation(defaultElevation = 0.5.dp),
                    border = BorderStroke(1.dp, colors.cardBorder),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 14.dp, vertical = 13.dp)
                    ) {
                        // Header row: Month Year + Previous/Next circular arrow buttons
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = currentMonthYearFormatted,
                                fontSize = 15.sp,
                                fontWeight = FontWeight.Bold,
                                color = colors.textPrimary
                            )

                            Row(
                                horizontalArrangement = Arrangement.spacedBy(8.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                // Previous days circular arrow button
                                Box(
                                    modifier = Modifier
                                        .size(28.dp)
                                        .clip(CircleShape)
                                        .background(colors.surfaceContainerLow)
                                        .clickable {
                                            coroutineScope.launch {
                                                val prevTarget = (calendarListState.firstVisibleItemIndex - 3).coerceAtLeast(0)
                                                calendarListState.animateScrollToItem(prevTarget)
                                            }
                                        },
                                    contentAlignment = Alignment.Center
                                ) {
                                    Icon(
                                        Icons.Default.ArrowBack,
                                        contentDescription = "Previous Days",
                                        tint = colors.textSecondary,
                                        modifier = Modifier.size(13.dp)
                                    )
                                }

                                // Next days circular arrow button
                                Box(
                                    modifier = Modifier
                                        .size(28.dp)
                                        .clip(CircleShape)
                                        .background(colors.surfaceContainerLow)
                                        .clickable {
                                            coroutineScope.launch {
                                                val nextTarget = (calendarListState.firstVisibleItemIndex + 3).coerceAtMost(calendarDays.size - 1)
                                                calendarListState.animateScrollToItem(nextTarget)
                                            }
                                        },
                                    contentAlignment = Alignment.Center
                                ) {
                                    Icon(
                                        Icons.Default.ArrowForward,
                                        contentDescription = "Next Days",
                                        tint = colors.textSecondary,
                                        modifier = Modifier.size(13.dp)
                                    )
                                }
                            }
                        }

                        Spacer(modifier = Modifier.height(14.dp))

                        // Slidable Calendar Strip: S M T W T F S / 07 08 09 10 11 12 13
                        LazyRow(
                            state = calendarListState,
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            items(calendarDays) { item ->
                                val isSelected = item.dateKey == nutritionManager.selectedDateString
                                Column(
                                    horizontalAlignment = Alignment.CenterHorizontally,
                                    verticalArrangement = Arrangement.Center,
                                    modifier = Modifier
                                        .width(42.dp)
                                        .height(68.dp)
                                        .clip(RoundedCornerShape(16.dp))
                                        .background(
                                            if (isSelected) colors.primaryContainer
                                            else Color.Transparent
                                        )
                                        .clickable {
                                            nutritionManager.selectDate(item.dateKey, item.displayFormatted)
                                        }
                                        .padding(vertical = 4.dp)
                                ) {
                                    Text(
                                        text = item.daySingleLetter,
                                        fontSize = 12.sp,
                                        fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium,
                                        color = if (isSelected) colors.onPrimary else colors.textMuted
                                    )
                                    Spacer(modifier = Modifier.height(4.dp))
                                    Text(
                                        text = item.dayNumberPadded,
                                        fontSize = 14.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = if (isSelected) colors.onPrimary else colors.textPrimary
                                    )
                                    Spacer(modifier = Modifier.height(3.dp))
                                    // Current Today Date Dot Marker
                                    if (item.isToday) {
                                        Box(
                                            modifier = Modifier
                                                .size(5.dp)
                                                .clip(CircleShape)
                                                .background(if (isSelected) colors.onPrimary else colors.primary)
                                        )
                                    } else {
                                        Spacer(modifier = Modifier.size(5.dp))
                                    }
                                }
                            }
                        }
                    }
                }

                // Active date selection status feedback (if user taps another date)
                if (!nutritionManager.isSelectedDateToday) {
                    Surface(
                        color = colors.surfaceContainerHigh,
                        shape = RoundedCornerShape(10.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable {
                                val todayKey = SimpleDateFormat("yyyy-MM-dd", Locale.getDefault()).format(Date())
                                val todayDisplay = SimpleDateFormat("EEEE, MMM d", Locale.getDefault()).format(Date())
                                nutritionManager.selectDate(todayKey, todayDisplay)
                            }
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 7.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = "Viewing: ${nutritionManager.selectedDateDisplay}",
                                fontSize = 12.sp,
                                fontWeight = FontWeight.Medium,
                                color = colors.primary
                            )
                            Text(
                                text = "Return to Today ↺",
                                fontSize = 11.sp,
                                fontWeight = FontWeight.Bold,
                                color = colors.textSecondary
                            )
                        }
                    }
                }
            }
        }

        // =========================================================
        // 4. ACTION CARDS ROW: AI SCAN (LEFT) & ASK AI! (RIGHT)
        // =========================================================
        item {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(64.dp),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                // LEFT CARD: AI SCAN
                Card(
                    shape = RoundedCornerShape(18.dp),
                    colors = CardDefaults.cardColors(containerColor = colors.surfaceContainerLowest),
                    border = BorderStroke(1.dp, colors.cardBorder),
                    elevation = CardDefaults.cardElevation(defaultElevation = 1.dp),
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxHeight()
                        .clickable { onOpenScanner("camera") }
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxSize()
                            .background(
                                Brush.horizontalGradient(
                                    colors = listOf(
                                        colors.primary.copy(alpha = 0.08f),
                                        Color.Transparent
                                    )
                                )
                            )
                            .padding(horizontal = 12.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(9.dp)
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(36.dp)
                                    .clip(RoundedCornerShape(11.dp))
                                    .background(
                                        Brush.linearGradient(
                                            colors = listOf(
                                                colors.primary,
                                                Color(0xFF6EC615)
                                            )
                                        )
                                    ),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(
                                    Icons.Default.QrCodeScanner,
                                    contentDescription = "Ai Scan",
                                    tint = Color.White,
                                    modifier = Modifier.size(19.dp)
                                )
                            }
                            Text(
                                text = "Ai Scan",
                                fontSize = 14.sp,
                                fontWeight = FontWeight.Bold,
                                color = colors.textPrimary,
                                letterSpacing = 0.2.sp
                            )
                        }

                        Icon(
                            Icons.Default.ArrowOutward,
                            contentDescription = null,
                            tint = colors.primary,
                            modifier = Modifier.size(15.dp)
                        )
                    }
                }

                // RIGHT CARD: ASK AI! (OPENS FULL-SCREEN NUTRI AI CHAT)
                Card(
                    shape = RoundedCornerShape(18.dp),
                    colors = CardDefaults.cardColors(containerColor = colors.surfaceContainerLowest),
                    border = BorderStroke(1.dp, colors.cardBorder),
                    elevation = CardDefaults.cardElevation(defaultElevation = 1.dp),
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxHeight()
                        .clickable { showFullScreenChat = true }
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxSize()
                            .background(
                                Brush.horizontalGradient(
                                    colors = listOf(
                                        colors.secondary.copy(alpha = 0.08f),
                                        Color.Transparent
                                    )
                                )
                            )
                            .padding(horizontal = 12.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(9.dp)
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(36.dp)
                                    .clip(RoundedCornerShape(11.dp))
                                    .background(
                                        Brush.linearGradient(
                                            colors = listOf(
                                                colors.secondary,
                                                Color(0xFF2563EB)
                                            )
                                        )
                                    ),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(
                                    Icons.Default.AutoAwesome,
                                    contentDescription = "Ask AI!",
                                    tint = Color.White,
                                    modifier = Modifier.size(18.dp)
                                )
                            }
                            Text(
                                text = "Ask AI!",
                                fontSize = 14.sp,
                                fontWeight = FontWeight.Bold,
                                color = colors.textPrimary,
                                letterSpacing = 0.2.sp
                            )
                        }

                        Icon(
                            Icons.Default.ArrowOutward,
                            contentDescription = null,
                            tint = colors.secondary,
                            modifier = Modifier.size(15.dp)
                        )
                    }
                }
            }
        }



        // =========================================================
        // 6. MEALS SECTION (FAITHFULLY MATCHES USER DESIGN)
        // =========================================================
        item {
            Text(
                text = "Meals",
                fontSize = 20.sp,
                fontWeight = FontWeight.Bold,
                color = colors.textPrimary,
                modifier = Modifier.padding(start = 2.dp, top = 6.dp, bottom = 4.dp)
            )
        }

        // Dinner, Breakfast, Lunch, Snack Cards
        item {
            Column(
                modifier = Modifier.fillMaxWidth(),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                val mealsList = nutritionManager.loggedMeals

                // Dynamically fetch device local time to sort meals and attach 'Now' tag
                val currentHour = remember { java.util.Calendar.getInstance().get(java.util.Calendar.HOUR_OF_DAY) }
                val mealCategories = remember(currentHour) {
                    when (currentHour) {
                        in 5..11 -> listOf(
                            Triple("Breakfast", "Now", "🌅"),
                            Triple("Lunch", "", "☀️"),
                            Triple("Snack", "", "☕"),
                            Triple("Dinner", "", "🌙")
                        )
                        in 12..16 -> listOf(
                            Triple("Lunch", "Now", "☀️"),
                            Triple("Snack", "", "☕"),
                            Triple("Dinner", "", "🌙"),
                            Triple("Breakfast", "", "🌅")
                        )
                        in 17..20 -> listOf(
                            Triple("Snack", "Now", "☕"),
                            Triple("Dinner", "", "🌙"),
                            Triple("Breakfast", "", "🌅"),
                            Triple("Lunch", "", "☀️")
                        )
                        else -> listOf(
                            Triple("Dinner", "Now", "🌙"),
                            Triple("Breakfast", "", "🌅"),
                            Triple("Lunch", "", "☀️"),
                            Triple("Snack", "", "☕")
                        )
                    }
                }

                mealCategories.forEach { (catName, badge, emoji) ->
                    val loggedForCat = mealsList.filter { it.mealName.equals(catName, ignoreCase = true) }
                    val totalCatKcal = loggedForCat.sumOf { it.calories }

                    Surface(
                        shape = RoundedCornerShape(20.dp),
                        color = colors.surfaceContainerLowest,
                        border = BorderStroke(1.dp, colors.cardBorder),
                        shadowElevation = if (colors.isDark) 0.dp else 0.5.dp,
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable { onOpenScanner(catName) }
                    ) {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 16.dp, vertical = 10.dp)
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                                ) {
                                    // Soft theme-adaptive rounded icon container
                                    Box(
                                        contentAlignment = Alignment.Center,
                                        modifier = Modifier
                                            .size(46.dp)
                                            .clip(RoundedCornerShape(14.dp))
                                            .background(
                                                if (colors.isDark) {
                                                    when (catName) {
                                                        "Dinner" -> Brush.linearGradient(listOf(Color(0xFF132438), Color(0xFF0F2B20)))
                                                        "Breakfast" -> Brush.linearGradient(listOf(Color(0xFF332714), Color(0xFF1A2D3A)))
                                                        "Lunch" -> Brush.linearGradient(listOf(Color(0xFF382910), Color(0xFF2E220C)))
                                                        else -> Brush.linearGradient(listOf(Color(0xFF281E19), Color(0xFF1D2821)))
                                                    }
                                                } else {
                                                    when (catName) {
                                                        "Dinner" -> Brush.linearGradient(listOf(Color(0xFFE0F2FE), Color(0xFFD1FAE5)))
                                                        "Breakfast" -> Brush.linearGradient(listOf(Color(0xFFFEF3C7), Color(0xFFE0F2FE)))
                                                        "Lunch" -> Brush.linearGradient(listOf(Color(0xFFFFFBEB), Color(0xFFFEF3C7)))
                                                        else -> Brush.linearGradient(listOf(Color(0xFFE0F2FE), Color(0xFFD1FAE5)))
                                                    }
                                                }
                                            )
                                    ) {
                                        Text(text = emoji, fontSize = 23.sp)
                                    }

                                    Row(
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                                    ) {
                                        Text(
                                            text = catName,
                                            fontSize = 17.sp,
                                            fontWeight = FontWeight.Bold,
                                            color = colors.textPrimary
                                        )

                                        if (badge.isNotBlank()) {
                                            Surface(
                                                shape = RoundedCornerShape(10.dp),
                                                color = if (colors.isDark) Color(0xFF0F766E) else Color(0xFF0D9488)
                                            ) {
                                                Text(
                                                    text = badge,
                                                    fontSize = 10.sp,
                                                    fontWeight = FontWeight.Bold,
                                                    color = Color.White,
                                                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp)
                                                )
                                            }
                                        }
                                    }
                                }

                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                                ) {
                                    Text(
                                        text = "$totalCatKcal kcal",
                                        fontSize = 14.5.sp,
                                        fontWeight = FontWeight.Medium,
                                        color = colors.textPrimary
                                    )

                                    // Circular Plus Action
                                    Box(
                                        contentAlignment = Alignment.Center,
                                        modifier = Modifier
                                            .size(26.dp)
                                            .clip(CircleShape)
                                            .border(1.5.dp, if (colors.isDark) Color(0xFF2DD4BF) else Color(0xFF0D9488), CircleShape)
                                            .clickable { onOpenScanner(catName) }
                                    ) {
                                        Icon(
                                            imageVector = Icons.Default.Add,
                                            contentDescription = "Add $catName",
                                            tint = if (colors.isDark) Color(0xFF2DD4BF) else Color(0xFF0D9488),
                                            modifier = Modifier.size(17.dp)
                                        )
                                    }
                                }
                            }

                            Spacer(modifier = Modifier.height(2.dp))

                            // Subtitle: Items or "Nothing added yet"
                            if (loggedForCat.isEmpty()) {
                                Text(
                                    text = "Nothing added yet",
                                    fontSize = 12.5.sp,
                                    color = colors.textMuted,
                                    modifier = Modifier.padding(start = 58.dp)
                                )
                            } else {
                                Column(
                                    modifier = Modifier.padding(start = 58.dp),
                                    verticalArrangement = Arrangement.spacedBy(3.dp)
                                ) {
                                    loggedForCat.forEach { meal ->
                                        Row(
                                            modifier = Modifier.fillMaxWidth(),
                                            horizontalArrangement = Arrangement.SpaceBetween,
                                            verticalAlignment = Alignment.CenterVertically
                                        ) {
                                            Text(
                                                text = "• ${meal.foodName}",
                                                fontSize = 12.sp,
                                                fontWeight = FontWeight.Medium,
                                                color = colors.textSecondary,
                                                maxLines = 1,
                                                overflow = TextOverflow.Ellipsis,
                                                modifier = Modifier.weight(1f)
                                            )
                                            Text(
                                                text = "${meal.calories} kcal",
                                                fontSize = 11.5.sp,
                                                color = colors.textMuted
                                            )
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }

        // =========================================================
        // 7. HYDRATION CARD
        // =========================================================
        item {
            Card(
                shape = RoundedCornerShape(18.dp),
                colors = CardDefaults.cardColors(containerColor = colors.surfaceContainerLowest),
                elevation = CardDefaults.cardElevation(defaultElevation = 1.dp),
                border = BorderStroke(1.dp, colors.cardBorder)
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp, vertical = 12.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(
                                Icons.Default.WaterDrop,
                                contentDescription = null,
                                tint = colors.secondary,
                                modifier = Modifier.size(18.dp)
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(
                                text = "Hydration",
                                fontSize = 16.sp,
                                fontWeight = FontWeight.Bold,
                                color = colors.textPrimary
                            )
                        }
                        Row(verticalAlignment = Alignment.Bottom) {
                            Text(
                                text = String.format("%,d", nutritionManager.waterMl),
                                fontSize = 15.sp,
                                fontWeight = FontWeight.Bold,
                                color = colors.textPrimary
                            )
                            Text(
                                text = " / ${nutritionManager.waterGoalMl} ml",
                                fontSize = 12.sp,
                                color = colors.textMuted
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(8.dp))

                    // Progress Bar
                    LinearProgressIndicator(
                        progress = { nutritionManager.waterProgress },
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(7.dp)
                            .clip(RoundedCornerShape(4.dp)),
                        color = colors.secondary,
                        trackColor = colors.surfaceContainer
                    )

                    Spacer(modifier = Modifier.height(8.dp))

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Box(
                                modifier = Modifier
                                    .size(6.dp)
                                    .clip(CircleShape)
                                    .background(colors.secondary)
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            val pct = (nutritionManager.waterProgress * 100).toInt()
                            Text(
                                text = "$pct% of target reached",
                                fontSize = 11.sp,
                                color = colors.textSecondary
                            )
                        }

                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            Surface(
                                onClick = {
                                    homeHaptic.performHapticFeedback(HapticFeedbackType.LongPress)
                                    onAddWater(250)
                                },
                                color = colors.surfaceContainer,
                                shape = RoundedCornerShape(8.dp)
                            ) {
                                Row(
                                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Icon(
                                        Icons.Default.Add,
                                        contentDescription = null,
                                        tint = colors.textPrimary,
                                        modifier = Modifier.size(12.dp)
                                    )
                                    Spacer(modifier = Modifier.width(2.dp))
                                    Text(
                                        text = "250 ml",
                                        fontSize = 11.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = colors.textPrimary
                                    )
                                }
                            }

                            Surface(
                                onClick = {
                                    homeHaptic.performHapticFeedback(HapticFeedbackType.LongPress)
                                    onAddWater(500)
                                },
                                color = colors.surfaceContainer,
                                shape = RoundedCornerShape(8.dp)
                            ) {
                                Row(
                                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Icon(
                                        Icons.Default.Add,
                                        contentDescription = null,
                                        tint = colors.textPrimary,
                                        modifier = Modifier.size(12.dp)
                                    )
                                    Spacer(modifier = Modifier.width(2.dp))
                                    Text(
                                        text = "500 ml",
                                        fontSize = 11.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = colors.textPrimary
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }

        item { Spacer(modifier = Modifier.height(14.dp)) }
    }

    if (showFullScreenChat) {
        androidx.activity.compose.BackHandler {
            showFullScreenChat = false
        }
        NutriAiChatScreen(
            nutritionManager = nutritionManager,
            onBack = { showFullScreenChat = false }
        )
    }

    if (showQuickAskSheet) {
        QuickAskAiBottomSheet(
            initialQuery = quickAskInitialQuery,
            onDismiss = { showQuickAskSheet = false },
            onOpenFullScreenChat = {
                showQuickAskSheet = false
                showFullScreenChat = true
            },
            profile = nutritionManager.userProfile
        )
    }

    if (showNotificationSheet) {
        NotificationReminderSheet(
            onClose = {
                showNotificationSheet = false
                hasPendingTasks = TaskReminderStorage.hasPendingTasks(context)
            },
            onTasksUpdated = {
                hasPendingTasks = TaskReminderStorage.hasPendingTasks(context)
            }
        )
    }
}
}

// =========================================================
// NOTIFICATION BOTTOM SHEET (MATCHES USER IMAGE 2)
// =========================================================
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun NotificationBottomSheet(
    onDismiss: () -> Unit,
    onOpenDinnerScanner: () -> Unit
) {
    val colors = LocalNutriColors.current
    var remindersEnabled by remember { mutableStateOf(true) }

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        containerColor = Color.White,
        dragHandle = { BottomSheetDefaults.DragHandle() },
        shape = RoundedCornerShape(topStart = 28.dp, topEnd = 28.dp)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 22.dp)
                .padding(bottom = 32.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            // Header Row: Green Bell + Today
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Icon(
                    imageVector = Icons.Default.Notifications,
                    contentDescription = null,
                    tint = Color(0xFF0D9488),
                    modifier = Modifier.size(24.dp)
                )
                Text(
                    text = "Today",
                    fontSize = 20.sp,
                    fontWeight = FontWeight.Bold,
                    color = Color(0xFF1E293B)
                )
            }

            // Notification Card 1: Up next: Dinner
            Surface(
                shape = RoundedCornerShape(18.dp),
                color = Color(0xFFFAF9F6),
                border = BorderStroke(1.dp, Color(0xFFF1F5F9)),
                modifier = Modifier
                    .fillMaxWidth()
                    .clickable { onOpenDinnerScanner() }
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(16.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(14.dp)
                ) {
                    Box(
                        contentAlignment = Alignment.Center,
                        modifier = Modifier
                            .size(46.dp)
                            .clip(CircleShape)
                            .background(Color(0xFFFEF3C7))
                    ) {
                        Text(text = "🍽️", fontSize = 22.sp)
                    }

                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = "Up next: Dinner",
                            fontSize = 15.sp,
                            fontWeight = FontWeight.Bold,
                            color = Color(0xFF1E293B)
                        )
                        Spacer(modifier = Modifier.height(2.dp))
                        Text(
                            text = "Snap a photo and get the calories in seconds.",
                            fontSize = 12.5.sp,
                            color = Color(0xFF64748B),
                            lineHeight = 17.sp
                        )
                    }
                }
            }

            // Notification Card 2: 2500 ml of water to go
            Surface(
                shape = RoundedCornerShape(18.dp),
                color = Color(0xFFFAF9F6),
                border = BorderStroke(1.dp, Color(0xFFF1F5F9)),
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(16.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(14.dp)
                ) {
                    Box(
                        contentAlignment = Alignment.Center,
                        modifier = Modifier
                            .size(46.dp)
                            .clip(CircleShape)
                            .background(Color(0xFFE0F2FE))
                    ) {
                        Icon(
                            imageVector = Icons.Default.WaterDrop,
                            contentDescription = null,
                            tint = Color(0xFF0284C7),
                            modifier = Modifier.size(22.dp)
                        )
                    }

                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = "2500 ml of water to go",
                            fontSize = 15.sp,
                            fontWeight = FontWeight.Bold,
                            color = Color(0xFF1E293B)
                        )
                        Spacer(modifier = Modifier.height(2.dp))
                        Text(
                            text = "You've had 0 / 2500 ml today.",
                            fontSize = 12.5.sp,
                            color = Color(0xFF64748B),
                            lineHeight = 17.sp
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(4.dp))

            // Row 3: Scheduled reminders + Chevron
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 4.dp, vertical = 6.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Icon(
                        imageVector = Icons.Default.AccessTime,
                        contentDescription = null,
                        tint = Color(0xFF64748B),
                        modifier = Modifier.size(22.dp)
                    )
                    Column {
                        Text(
                            text = "Scheduled reminders",
                            fontSize = 14.5.sp,
                            fontWeight = FontWeight.Bold,
                            color = Color(0xFF1E293B)
                        )
                        Text(
                            text = "Manage times and on/off in Settings",
                            fontSize = 12.sp,
                            color = Color(0xFF64748B)
                        )
                    }
                }

                Icon(
                    imageVector = Icons.Default.ChevronRight,
                    contentDescription = null,
                    tint = Color(0xFF64748B),
                    modifier = Modifier.size(20.dp)
                )
            }
        }
    }
}

@Composable
fun AskNutritionistDialog(
    nutritionManager: NutritionManager,
    onDismiss: () -> Unit
) {
    val colors = LocalNutriColors.current
    var queryText by remember { mutableStateOf("") }
    var answerText by remember { mutableStateOf("") }
    var isLoading by remember { mutableStateOf(false) }
    val scope = rememberCoroutineScope()

    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = colors.surfaceContainer,
        shape = RoundedCornerShape(20.dp),
        title = {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Box(
                    modifier = Modifier
                        .size(34.dp)
                        .clip(CircleShape)
                        .background(colors.secondaryContainer),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        Icons.Default.AutoAwesome,
                        contentDescription = null,
                        tint = colors.secondary,
                        modifier = Modifier.size(18.dp)
                    )
                }
                Column {
                    Text(
                        text = "Nutri Ai!",
                        fontSize = 17.sp,
                        fontWeight = FontWeight.Bold,
                        color = colors.textPrimary
                    )
                    Text(
                        text = "Food safety & nutrition advisory",
                        fontSize = 11.sp,
                        color = colors.textMuted
                    )
                }
            }
        },
        text = {
            Column(
                modifier = Modifier.fillMaxWidth(),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                OutlinedTextField(
                    value = queryText,
                    onValueChange = { queryText = it },
                    placeholder = {
                        Text(
                            "Ask about allergens, foods, drugs...",
                            fontSize = 13.sp,
                            color = colors.textMuted
                        )
                    },
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(12.dp),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = colors.secondary,
                        unfocusedBorderColor = colors.cardBorder,
                        focusedTextColor = colors.textPrimary,
                        unfocusedTextColor = colors.textPrimary
                    ),
                    maxLines = 3
                )

                // Quick prompt chips
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    SuggestionChip(
                        onClick = {
                            queryText = "Low sugar healthy breakfast ideas"
                        },
                        label = {
                            Text(
                                "Low sugar breakfast",
                                fontSize = 10.5.sp,
                                color = colors.textSecondary
                            )
                        }
                    )
                    SuggestionChip(
                        onClick = {
                            queryText = "Suggest high-protein clean snack"
                        },
                        label = {
                            Text(
                                "High-protein snack",
                                fontSize = 10.5.sp,
                                color = colors.textSecondary
                            )
                        }
                    )
                }

                if (isLoading) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 12.dp),
                        horizontalArrangement = Arrangement.Center,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        CircularProgressIndicator(
                            color = colors.secondary,
                            modifier = Modifier.size(20.dp),
                            strokeWidth = 2.dp
                        )
                        Spacer(modifier = Modifier.width(10.dp))
                        Text(
                            text = "Checking against your health goals...",
                            fontSize = 12.sp,
                            color = colors.textMuted
                        )
                    }
                } else if (answerText.isNotBlank()) {
                    Surface(
                        color = colors.surfaceContainerLowest,
                        shape = RoundedCornerShape(12.dp),
                        border = BorderStroke(1.dp, colors.secondary.copy(alpha = 0.35f)),
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(top = 4.dp)
                    ) {
                        Text(
                            text = answerText,
                            fontSize = 12.5.sp,
                            color = colors.textPrimary,
                            lineHeight = 18.sp,
                            modifier = Modifier.padding(12.dp)
                        )
                    }
                }
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    if (queryText.isNotBlank()) {
                        isLoading = true
                        scope.launch {
                            try {
                                answerText = nutritionManager.askAiNutritionist(queryText)
                            } catch (e: Exception) {
                                answerText = "Strict L4 Protocol: Whole foods, clean electrolyte balance, and non-allergenic items compliant. Peanuts and Pink Grapefruit remain contraindicated."
                            } finally {
                                isLoading = false
                            }
                        }
                    }
                },
                colors = ButtonDefaults.buttonColors(containerColor = colors.secondary),
                shape = RoundedCornerShape(10.dp)
            ) {
                Text("Analyze Query", fontWeight = FontWeight.Bold, color = Color.White)
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("Close", color = colors.textMuted)
            }
        }
    )
}

// =========================================================
// HELPER COMPONENTS
// =========================================================

@Composable
fun MacroProgressBar(
    label: String,
    percentage: Int,
    currentG: Int,
    targetG: Int,
    color: Color,
    modifier: Modifier = Modifier
) {
    val colors = LocalNutriColors.current
    Column(modifier = modifier) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = label,
                fontSize = 11.sp,
                fontWeight = FontWeight.SemiBold,
                color = colors.textSecondary
            )
            Text(
                text = "$percentage%",
                fontSize = 11.sp,
                fontWeight = FontWeight.Bold,
                color = colors.textPrimary
            )
        }
        Spacer(modifier = Modifier.height(5.dp))
        LinearProgressIndicator(
            progress = { (percentage / 100f).coerceIn(0f, 1f) },
            modifier = Modifier
                .fillMaxWidth()
                .height(6.dp)
                .clip(RoundedCornerShape(3.dp)),
            color = color,
            trackColor = colors.surfaceContainerLowest
        )
        Spacer(modifier = Modifier.height(4.dp))
        Text(
            text = "$currentG / ${targetG}g",
            fontSize = 10.sp,
            fontWeight = FontWeight.Medium,
            color = colors.textSecondary
        )
    }
}

@Composable
fun MealJournalRow(
    meal: MealItem,
    onScan: () -> Unit,
    onDelete: () -> Unit
) {
    val colors = LocalNutriColors.current
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clickable { onScan() }
            .padding(14.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        if (meal.imageUrl.isNotBlank()) {
            AsyncImage(
                model = meal.imageUrl,
                contentDescription = meal.foodName,
                modifier = Modifier
                    .size(46.dp)
                    .clip(RoundedCornerShape(10.dp)),
                contentScale = ContentScale.Crop
            )
        } else {
            Box(
                modifier = Modifier
                    .size(46.dp)
                    .clip(RoundedCornerShape(10.dp))
                    .background(colors.surfaceContainer),
                contentAlignment = Alignment.Center
            ) {
                Text(meal.iconEmoji, fontSize = 22.sp)
            }
        }

        Spacer(modifier = Modifier.width(12.dp))

        Column(modifier = Modifier.weight(1f)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "${meal.mealName.uppercase()} · ${meal.time}",
                    fontSize = 10.sp,
                    fontWeight = FontWeight.Bold,
                    letterSpacing = 0.5.sp,
                    color = colors.textMuted
                )
                Text(
                    text = "${meal.calories} kcal",
                    fontSize = 13.sp,
                    fontWeight = FontWeight.Bold,
                    color = colors.textPrimary
                )
            }
            Spacer(modifier = Modifier.height(2.dp))
            Text(
                text = meal.foodName,
                fontSize = 13.sp,
                fontWeight = FontWeight.SemiBold,
                color = colors.textPrimary,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
            Spacer(modifier = Modifier.height(3.dp))
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text(
                    text = "${meal.protein}g P · ${meal.carbs}g C · ${meal.fat}g F",
                    fontSize = 11.sp,
                    color = colors.textMuted
                )
                if (meal.badgeTag.isNotBlank()) {
                    Spacer(modifier = Modifier.width(6.dp))
                    Surface(
                        color = colors.surfaceContainer,
                        shape = RoundedCornerShape(4.dp)
                    ) {
                        Text(
                            text = meal.badgeTag,
                            fontSize = 9.sp,
                            fontWeight = FontWeight.SemiBold,
                            color = colors.primary,
                            modifier = Modifier.padding(horizontal = 5.dp, vertical = 1.dp)
                        )
                    }
                }
            }
        }

        IconButton(
            onClick = onDelete,
            modifier = Modifier.size(24.dp).padding(start = 6.dp)
        ) {
            Icon(
                Icons.Default.Delete,
                contentDescription = "Delete",
                tint = colors.textMuted.copy(alpha = 0.5f),
                modifier = Modifier.size(15.dp)
            )
        }
    }
}

@Composable
fun DinnerLogPlaceholder(
    targetBudgetKcal: Int,
    onClick: () -> Unit
) {
    val colors = LocalNutriColors.current
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clickable { onClick() }
            .padding(14.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Box(
                modifier = Modifier
                    .size(46.dp)
                    .clip(RoundedCornerShape(10.dp))
                    .background(colors.surfaceContainer),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    Icons.Default.Add,
                    contentDescription = "Add Dinner",
                    tint = colors.primary,
                    modifier = Modifier.size(20.dp)
                )
            }
            Spacer(modifier = Modifier.width(12.dp))
            Column {
                Text(
                    text = "Log Dinner",
                    fontSize = 13.sp,
                    fontWeight = FontWeight.SemiBold,
                    color = colors.textPrimary
                )
                Text(
                    text = "Target budget: $targetBudgetKcal kcal",
                    fontSize = 11.sp,
                    color = colors.textMuted
                )
            }
        }

        Row(verticalAlignment = Alignment.CenterVertically) {
            Text(
                text = "Open Log",
                fontSize = 11.sp,
                fontWeight = FontWeight.SemiBold,
                color = colors.primary
            )
            Icon(
                Icons.Default.ChevronRight,
                contentDescription = null,
                tint = colors.primary,
                modifier = Modifier.size(16.dp)
            )
        }
    }
}

// =========================================================
// INLINE AI CHAT MESSAGE MODEL & INTELLIGENT ADVISOR
// =========================================================
data class InlineAiChatMessage(
    val id: String = java.util.UUID.randomUUID().toString(),
    val isUser: Boolean,
    val text: String,
    val timestamp: String = SimpleDateFormat("hh:mm a", Locale.getDefault()).format(Date())
)

fun generateAiNutritionAnswer(query: String, profile: UserMedicalProfile = UserMedicalProfile()): String {
    return CloudflareClient.fallbackLocalAdvice(query, profile)
}

// =========================================================
// MORPHING SEARCH BAR / INLINE AI CHAT CARD (SMOOTH SPRING EXPANSION)
// =========================================================
@Composable
fun MorphingSearchAiCard(
    nutritionManager: NutritionManager,
    onSearch: (String) -> Unit,
    onOpenCamera: () -> Unit,
    onOpenFullScreenChat: () -> Unit = {},
    modifier: Modifier = Modifier
) {
    val colors = LocalNutriColors.current
    var isExpanded by remember { mutableStateOf(false) }
    var searchQuery by remember { mutableStateOf("") }
    var chatInput by remember { mutableStateOf("") }
    var isThinking by remember { mutableStateOf(false) }
    val haptic = LocalHapticFeedback.current
    val chatMessages = nutritionManager.aiChatHistory
    val chatListState = rememberLazyListState()
    val coroutineScope = rememberCoroutineScope()

    val hints = remember {
        listOf(
            "Ask AI: Is avocado keto-friendly?",
            "Search 'Greek Yogurt & Berries'...",
            "Check daily protein & sodium balance...",
            "Scan grocery barcode or nutrition label...",
            "Ask AI: Quick low-carb breakfast ideas?",
            "Search 'Almond milk latte'...",
            "Ask AI: How to reach my fiber goal today?"
        )
    }
    var currentHintIndex by remember { mutableIntStateOf(0) }

    LaunchedEffect(Unit) {
        while (true) {
            delay(2800)
            currentHintIndex = (currentHintIndex + 1) % hints.size
        }
    }

    fun submitQuery(userText: String) {
        if (userText.isBlank()) return
        haptic.performHapticFeedback(HapticFeedbackType.LongPress)
        chatMessages.add(
            ChatMessage(
                sender = MessageSender.USER,
                text = userText
            )
        )
        isThinking = true

        coroutineScope.launch {
            // Scroll right away to show user message at bottom
            delay(50)
            if (chatMessages.isNotEmpty()) {
                chatListState.animateScrollToItem(chatMessages.size - 1)
            }

            val apiReply = try {
                val raw = nutritionManager.askAiNutritionist(userText)
                if (raw.isNotBlank()) raw.trim() else generateAiNutritionAnswer(userText, nutritionManager.userProfile)
            } catch (e: Exception) {
                generateAiNutritionAnswer(userText, nutritionManager.userProfile)
            }

            isThinking = false
            chatMessages.add(
                ChatMessage(
                    sender = MessageSender.AI,
                    text = apiReply
                )
            )
            haptic.performHapticFeedback(HapticFeedbackType.LongPress)
            delay(50)
            if (chatMessages.isNotEmpty()) {
                chatListState.animateScrollToItem(chatMessages.size - 1)
            }
        }
    }

    Card(
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(containerColor = colors.surfaceContainerLowest),
        elevation = CardDefaults.cardElevation(defaultElevation = if (isExpanded) 1.dp else 0.dp),
        border = BorderStroke(0.5.dp, colors.cardBorder.copy(alpha = 0.45f)),
        modifier = modifier
            .fillMaxWidth()
            .animateContentSize(
                animationSpec = spring(
                    dampingRatio = Spring.DampingRatioLowBouncy,
                    stiffness = Spring.StiffnessMediumLow
                )
            )
    ) {
        if (!isExpanded) {
            // COMPACT STATE: SEARCH BAR WITH HINT ROTATOR & CUTE MAGIC ASK BUTTON
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(50.dp)
                    .padding(horizontal = 14.dp, vertical = 6.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Row(
                    modifier = Modifier.weight(1f),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(
                        imageVector = Icons.Default.Search,
                        contentDescription = "Search",
                        tint = colors.primary,
                        modifier = Modifier.size(19.dp)
                    )
                    Spacer(modifier = Modifier.width(10.dp))

                    Box(
                        modifier = Modifier.weight(1f),
                        contentAlignment = Alignment.CenterStart
                    ) {
                        if (searchQuery.isEmpty()) {
                            AnimatedContent(
                                targetState = hints[currentHintIndex],
                                transitionSpec = {
                                    fadeIn(animationSpec = tween(400)).togetherWith(
                                        fadeOut(animationSpec = tween(400))
                                    )
                                },
                                label = "SearchHintAnimation"
                            ) { hint ->
                                Text(
                                    text = hint,
                                    fontSize = 12.5.sp,
                                    color = colors.textMuted,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }
                        }
                        BasicTextField(
                            value = searchQuery,
                            onValueChange = { searchQuery = it },
                            singleLine = true,
                            textStyle = TextStyle(
                                fontSize = 13.sp,
                                fontWeight = FontWeight.Medium,
                                color = colors.textPrimary
                            ),
                            modifier = Modifier.fillMaxWidth(),
                            keyboardOptions = KeyboardOptions(imeAction = ImeAction.Search),
                            keyboardActions = KeyboardActions(
                                onSearch = {
                                    val text = searchQuery.trim().ifBlank {
                                        hints[currentHintIndex].removePrefix("Ask AI: ").removePrefix("Search '").removeSuffix("'...").trim()
                                    }
                                    searchQuery = ""
                                    isExpanded = true
                                    submitQuery(text)
                                }
                            )
                        )
                    }
                }

                Spacer(modifier = Modifier.width(8.dp))

                // Sleek, cute & compact "Ask" Button
                Box(
                    modifier = Modifier
                        .clip(RoundedCornerShape(10.dp))
                        .background(
                            Brush.linearGradient(
                                colors = listOf(
                                    colors.primary,
                                    Color(0xFF2563EB)
                                )
                            )
                        )
                        .clickable {
                            val text = searchQuery.trim().ifBlank {
                                hints[currentHintIndex].removePrefix("Ask AI: ").removePrefix("Search '").removeSuffix("'...").trim()
                            }
                            searchQuery = ""
                            isExpanded = true
                            submitQuery(text)
                        }
                        .padding(horizontal = 9.dp, vertical = 5.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(3.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Default.AutoAwesome,
                            contentDescription = "Ask AI",
                            tint = Color.White,
                            modifier = Modifier.size(11.dp)
                        )
                        Text(
                            text = "Ask",
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Bold,
                            color = Color.White,
                            letterSpacing = 0.3.sp
                        )
                    }
                }
            }
        } else {
            // EXPANDED STATE: COMPACT INLINE AI CHAT CARD
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(start = 14.dp, end = 12.dp, top = 6.dp, bottom = 10.dp)
            ) {
                // Header: "Nutri Ai!" on top-left, Fullscreen Expand & Close on right
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 2.dp, vertical = 0.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "Nutri Ai!",
                        fontSize = 16.sp,
                        fontWeight = FontWeight.Bold,
                        color = colors.textPrimary,
                        letterSpacing = (-0.2.sp)
                    )

                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        // Mini Clear History Button
                        IconButton(
                            onClick = {
                                haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                                nutritionManager.clearAiChatHistory()
                            },
                            modifier = Modifier.size(24.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Default.Delete,
                                contentDescription = "Clear Chat History",
                                tint = colors.accentRed,
                                modifier = Modifier.size(15.dp)
                            )
                        }

                        // Open full screen chat button
                        IconButton(
                            onClick = {
                                haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                                onOpenFullScreenChat()
                            },
                            modifier = Modifier.size(24.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Default.OpenInFull,
                                contentDescription = "Expand Full Screen",
                                tint = colors.primary,
                                modifier = Modifier.size(14.dp)
                            )
                        }

                        // Collapse / Close button
                        IconButton(
                            onClick = {
                                haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                                isExpanded = false
                            },
                            modifier = Modifier.size(24.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Default.Close,
                                contentDescription = "Collapse",
                                tint = colors.textMuted,
                                modifier = Modifier.size(14.dp)
                            )
                        }
                    }
                }

                Spacer(modifier = Modifier.height(3.dp))

                // Chat Messages List: Newest messages naturally flow at the bottom
                LazyColumn(
                    state = chatListState,
                    modifier = Modifier
                        .fillMaxWidth()
                        .heightIn(min = 110.dp, max = 240.dp),
                    verticalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    items(chatMessages) { message ->
                        if (message.sender == MessageSender.USER) {
                            // RIGHT: User Message Bubble
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.End
                            ) {
                                Box(
                                    modifier = Modifier
                                        .fillMaxWidth(0.82f)
                                        .wrapContentWidth(Alignment.End)
                                        .background(
                                            brush = Brush.linearGradient(
                                                listOf(Color(0xFF67B026), Color(0xFF498C15))
                                            ),
                                            shape = RoundedCornerShape(
                                                topStart = 13.dp,
                                                topEnd = 13.dp,
                                                bottomStart = 13.dp,
                                                bottomEnd = 3.dp
                                            )
                                        )
                                        .padding(horizontal = 11.dp, vertical = 7.dp)
                                ) {
                                    Text(
                                        text = message.text,
                                        fontSize = 12.sp,
                                        color = Color.White,
                                        fontWeight = FontWeight.Medium,
                                        lineHeight = 16.sp
                                    )
                                }
                            }
                        } else {
                            // LEFT: AI Response Bubble
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.Start
                            ) {
                                Row(
                                    verticalAlignment = Alignment.Top,
                                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                                    modifier = Modifier.fillMaxWidth(0.92f)
                                ) {
                                    Box(
                                        contentAlignment = Alignment.Center,
                                        modifier = Modifier
                                            .size(20.dp)
                                            .background(colors.surfaceContainerHigh, CircleShape)
                                    ) {
                                        Text(text = "✨", fontSize = 10.sp)
                                    }

                                    Box(
                                        modifier = Modifier
                                            .background(
                                                color = colors.surfaceContainerLow,
                                                shape = RoundedCornerShape(
                                                    topStart = 13.dp,
                                                    topEnd = 13.dp,
                                                    bottomStart = 3.dp,
                                                    bottomEnd = 13.dp
                                                )
                                            )
                                            .border(
                                                0.6.dp, colors.cardBorder.copy(alpha = 0.55f), RoundedCornerShape(
                                                    topStart = 13.dp,
                                                    topEnd = 13.dp,
                                                    bottomStart = 3.dp,
                                                    bottomEnd = 13.dp
                                                )
                                            )
                                            .padding(horizontal = 11.dp, vertical = 7.dp)
                                    ) {
                                        FormattedMarkdownText(
                                            text = message.text,
                                            fontSize = 11.5.sp,
                                            color = colors.textPrimary,
                                            lineHeight = 16.sp,
                                            modifier = Modifier.fillMaxWidth()
                                        )
                                    }
                                }
                            }
                        }
                    }

                    if (isThinking) {
                        item {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.Start
                            ) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                                ) {
                                    CircularProgressIndicator(
                                        strokeWidth = 2.dp,
                                        color = colors.primary,
                                        modifier = Modifier.size(14.dp)
                                    )
                                    Text(
                                        text = "Nutri Ai is thinking...",
                                        fontSize = 11.sp,
                                        color = colors.textMuted
                                    )
                                }
                            }
                        }
                    }
                }

                Spacer(modifier = Modifier.height(8.dp))

                // Bottom Input Row: Input box (with Camera Icon inside) + Separate Send Button on right
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    // Typing Input Field with Camera Icon inside right
                    Surface(
                        shape = RoundedCornerShape(13.dp),
                        color = colors.surfaceContainerLow,
                        border = BorderStroke(0.6.dp, colors.cardBorder.copy(alpha = 0.55f)),
                        modifier = Modifier.weight(1f)
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 10.dp, vertical = 6.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Box(
                                modifier = Modifier.weight(1f),
                                contentAlignment = Alignment.CenterStart
                            ) {
                                if (chatInput.isEmpty()) {
                                    Text(
                                        text = "Ask AI ingredients, swaps, macros...",
                                        fontSize = 11.5.sp,
                                        color = colors.textMuted,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                }
                                BasicTextField(
                                    value = chatInput,
                                    onValueChange = { chatInput = it },
                                    singleLine = true,
                                    textStyle = TextStyle(
                                        fontSize = 12.sp,
                                        fontWeight = FontWeight.Medium,
                                        color = colors.textPrimary
                                    ),
                                    modifier = Modifier.fillMaxWidth(),
                                    keyboardOptions = KeyboardOptions(imeAction = ImeAction.Send),
                                    keyboardActions = KeyboardActions(
                                        onSend = {
                                            if (chatInput.isNotBlank()) {
                                                val text = chatInput.trim()
                                                chatInput = ""
                                                submitQuery(text)
                                            }
                                        }
                                    )
                                )
                            }

                            // Camera Icon inside typing input on the right
                            IconButton(
                                onClick = onOpenCamera,
                                modifier = Modifier.size(24.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Default.CameraAlt,
                                    contentDescription = "Scan with Camera",
                                    tint = colors.primary,
                                    modifier = Modifier.size(17.dp)
                                )
                            }
                        }
                    }

                    // Separate Send Button on right
                    Box(
                        contentAlignment = Alignment.Center,
                        modifier = Modifier
                            .size(36.dp)
                            .clip(CircleShape)
                            .background(
                                Brush.linearGradient(
                                    listOf(Color(0xFF67B026), Color(0xFF2563EB))
                                )
                            )
                            .clickable {
                                if (chatInput.isNotBlank()) {
                                    val text = chatInput.trim()
                                    chatInput = ""
                                    submitQuery(text)
                                }
                            }
                    ) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.Send,
                            contentDescription = "Send",
                            tint = Color.White,
                            modifier = Modifier.size(15.dp)
                        )
                    }
                }
            }
        }
    }
}

// =========================================================
// CIRCULAR HEALTH SCORE RING (ADAPTED FROM NUTRISCAN SUITE)
// =========================================================
@Composable
fun HealthScoreRing(
    score: Int,
    maxScore: Int = 100,
    modifier: Modifier = Modifier,
    size: androidx.compose.ui.unit.Dp = 96.dp,
    strokeWidth: androidx.compose.ui.unit.Dp = 9.dp,
    trackColor: Color = Color.White.copy(alpha = 0.28f),
    progressColor: Color = Color.White,
    textColor: Color = Color.White,
    subtitleColor: Color = Color.White.copy(alpha = 0.85f),
    fontSize: Int = 28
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
            Text(
                text = "$score",
                fontSize = fontSize.sp,
                fontWeight = FontWeight.ExtraBold,
                color = textColor,
                lineHeight = (fontSize + 2).sp
            )
            Text(
                text = "$score / $maxScore",
                fontSize = 10.sp,
                fontWeight = FontWeight.Bold,
                color = subtitleColor
            )
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun QuickAskAiBottomSheet(
    initialQuery: String = "",
    onDismiss: () -> Unit,
    onOpenFullScreenChat: () -> Unit,
    profile: com.nutriscan.app.data.UserMedicalProfile
) {
    val colors = LocalNutriColors.current
    var query by remember { mutableStateOf(initialQuery) }
    var isThinking by remember { mutableStateOf(initialQuery.isNotBlank()) }
    var currentAnswer by remember { mutableStateOf<String?>(null) }
    val coroutineScope = rememberCoroutineScope()

    LaunchedEffect(initialQuery) {
        if (initialQuery.isNotBlank()) {
            query = initialQuery
            isThinking = true
            currentAnswer = null
            val reply = com.nutriscan.app.network.CloudflareClient.askAiAdvisor(initialQuery, profile)
            currentAnswer = reply
            isThinking = false
        }
    }

    val quickHints = listOf(
        "Is avocado keto?",
        "High protein snack?",
        "Diabetic safe dessert?",
        "How much water today?"
    )

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        containerColor = colors.surface,
        sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = false),
        dragHandle = {
            BottomSheetDefaults.DragHandle(color = colors.textMuted.copy(alpha = 0.4f))
        }
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 18.dp)
                .padding(bottom = 28.dp)
        ) {
            // Header Row: Title + "Open Full Chat ↗"
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Box(
                        modifier = Modifier
                            .size(34.dp)
                            .clip(RoundedCornerShape(9.dp))
                            .background(
                                Brush.linearGradient(
                                    listOf(colors.primary, Color(0xFF2563EB))
                                )
                            ),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Default.AutoAwesome,
                            contentDescription = null,
                            tint = Color.White,
                            modifier = Modifier.size(17.dp)
                        )
                    }
                    Spacer(modifier = Modifier.width(10.dp))
                    Column {
                        Text(
                            text = "Quick Nutri AI",
                            fontSize = 16.sp,
                            fontWeight = FontWeight.Bold,
                            color = colors.textPrimary
                        )
                        Text(
                            text = "Instant food insights & macro advice",
                            fontSize = 11.sp,
                            color = colors.textMuted
                        )
                    }
                }

                Surface(
                    onClick = onOpenFullScreenChat,
                    shape = RoundedCornerShape(10.dp),
                    color = colors.surfaceContainerLow,
                    border = BorderStroke(1.dp, colors.cardBorder)
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 9.dp, vertical = 5.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        Text(
                            text = "Full Chat",
                            fontSize = 11.5.sp,
                            fontWeight = FontWeight.Bold,
                            color = colors.primary
                        )
                        Icon(
                            imageVector = Icons.Default.ArrowOutward,
                            contentDescription = null,
                            tint = colors.primary,
                            modifier = Modifier.size(13.dp)
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(14.dp))

            // Quick suggestion chips
            LazyRow(
                horizontalArrangement = Arrangement.spacedBy(7.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                items(quickHints) { hint ->
                    Surface(
                        onClick = {
                            query = hint
                            isThinking = true
                            coroutineScope.launch {
                                val reply = com.nutriscan.app.network.CloudflareClient.askAiAdvisor(hint, profile)
                                currentAnswer = reply
                                isThinking = false
                            }
                        },
                        shape = RoundedCornerShape(12.dp),
                        color = colors.surfaceContainerLow,
                        border = BorderStroke(0.8.dp, colors.cardBorder)
                    ) {
                        Text(
                            text = hint,
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Medium,
                            color = colors.textSecondary,
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp)
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(12.dp))

            // Answer Box (if answered or thinking)
            if (isThinking || currentAnswer != null) {
                Surface(
                    shape = RoundedCornerShape(14.dp),
                    color = colors.surfaceContainerLowest,
                    border = BorderStroke(1.dp, colors.cardBorder),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(modifier = Modifier.padding(14.dp)) {
                        if (isThinking) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                CircularProgressIndicator(
                                    modifier = Modifier.size(16.dp),
                                    strokeWidth = 2.dp,
                                    color = colors.primary
                                )
                                Text(
                                    text = "Analyzing nutrition protocol...",
                                    fontSize = 12.sp,
                                    color = colors.textMuted
                                )
                            }
                        } else if (currentAnswer != null) {
                            Text(
                                text = currentAnswer ?: "",
                                fontSize = 12.5.sp,
                                color = colors.textPrimary,
                                lineHeight = 18.sp
                            )
                        }
                    }
                }
                Spacer(modifier = Modifier.height(12.dp))
            }

            // Input Row: TextField + Send Button
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                OutlinedTextField(
                    value = query,
                    onValueChange = { query = it },
                    placeholder = { Text("Ask anything about food...", fontSize = 12.sp) },
                    singleLine = true,
                    modifier = Modifier.weight(1f),
                    shape = RoundedCornerShape(14.dp),
                    textStyle = LocalTextStyle.current.copy(
                        color = colors.textPrimary,
                        fontSize = 13.5.sp
                    ),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedTextColor = colors.textPrimary,
                        unfocusedTextColor = colors.textPrimary,
                        cursorColor = colors.primary,
                        focusedContainerColor = colors.surfaceContainerLow,
                        unfocusedContainerColor = colors.surfaceContainerLow,
                        focusedBorderColor = colors.primary,
                        unfocusedBorderColor = colors.cardBorder
                    )
                )

                IconButton(
                    onClick = {
                        if (query.isNotBlank()) {
                            val q = query.trim()
                            query = ""
                            isThinking = true
                            coroutineScope.launch {
                                val reply = com.nutriscan.app.network.CloudflareClient.askAiAdvisor(q, profile)
                                currentAnswer = reply
                                isThinking = false
                            }
                        }
                    },
                    modifier = Modifier
                        .size(46.dp)
                        .clip(RoundedCornerShape(12.dp))
                        .background(colors.primary)
                ) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Filled.Send,
                        contentDescription = "Send",
                        tint = Color.White,
                        modifier = Modifier.size(18.dp)
                    )
                }
            }
        }
    }
}



