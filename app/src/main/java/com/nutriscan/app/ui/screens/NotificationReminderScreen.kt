package com.nutriscan.app.ui.screens

import android.content.Context
import android.widget.Toast
import androidx.compose.animation.*
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.*
import androidx.compose.material.icons.outlined.CheckCircle
import androidx.compose.material.icons.outlined.NotificationsActive
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.nutriscan.app.ui.theme.LocalNutriColors
import org.json.JSONArray
import org.json.JSONObject
import java.text.SimpleDateFormat
import java.util.*

data class HealthTaskReminder(
    val id: String,
    val title: String,
    val timeLabel: String,
    val category: String, // "Meal", "Hydration", "Audit", "Custom"
    val iconEmoji: String,
    val isCompleted: Boolean = false,
    val priorityColor: Color = Color(0xFF10B981)
)

object TaskReminderStorage {
    private const val PREFS_NAME = "nutriscan_reminders"
    private const val KEY_TASKS = "stored_tasks"
    private const val KEY_COMPLETED_IDS = "completed_task_ids"

    fun getTasks(context: Context): List<HealthTaskReminder> {
        val prefs = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
        val jsonStr = prefs.getString(KEY_TASKS, null)
        val completedSet = prefs.getStringSet(KEY_COMPLETED_IDS, emptySet()) ?: emptySet()

        if (jsonStr.isNullOrBlank()) {
            // Seed initial dynamic upcoming tasks
            val defaults = listOf(
                HealthTaskReminder("task_1", "Log Today's Afternoon Meal", "01:15 PM", "Meal", "🥗", completedSet.contains("task_1")),
                HealthTaskReminder("task_2", "Drink 350ml Hydration Dose", "03:30 PM", "Hydration", "💧", completedSet.contains("task_2")),
                HealthTaskReminder("task_3", "Barcode Scan Afternoon Snack", "05:00 PM", "Audit", "🔍", completedSet.contains("task_3")),
                HealthTaskReminder("task_4", "Evening Dinner Protocol & Log", "08:30 PM", "Meal", "🌙", completedSet.contains("task_4")),
                HealthTaskReminder("task_5", "Metabolic Pace Day-End Check", "10:00 PM", "Audit", "📊", completedSet.contains("task_5"))
            )
            saveTasks(context, defaults)
            return defaults
        }

        return try {
            val array = JSONArray(jsonStr)
            val list = mutableListOf<HealthTaskReminder>()
            for (i in 0 until array.length()) {
                val obj = array.getJSONObject(i)
                val id = obj.getString("id")
                list.add(
                    HealthTaskReminder(
                        id = id,
                        title = obj.getString("title"),
                        timeLabel = obj.getString("timeLabel"),
                        category = obj.getString("category"),
                        iconEmoji = obj.getString("iconEmoji"),
                        isCompleted = completedSet.contains(id) || obj.optBoolean("isCompleted", false)
                    )
                )
            }
            list
        } catch (e: Exception) {
            emptyList()
        }
    }

    fun saveTasks(context: Context, tasks: List<HealthTaskReminder>) {
        val prefs = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
        val array = JSONArray()
        tasks.forEach { task ->
            val obj = JSONObject().apply {
                put("id", task.id)
                put("title", task.title)
                put("timeLabel", task.timeLabel)
                put("category", task.category)
                put("iconEmoji", task.iconEmoji)
                put("isCompleted", task.isCompleted)
            }
            array.put(obj)
        }
        prefs.edit().putString(KEY_TASKS, array.toString()).apply()
    }

    fun markTaskCompleted(context: Context, taskId: String, completed: Boolean) {
        val prefs = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
        val completedSet = (prefs.getStringSet(KEY_COMPLETED_IDS, emptySet()) ?: emptySet()).toMutableSet()
        if (completed) completedSet.add(taskId) else completedSet.remove(taskId)
        prefs.edit().putStringSet(KEY_COMPLETED_IDS, completedSet).apply()

        // Also update stored tasks list
        val currentTasks = getTasks(context).map {
            if (it.id == taskId) it.copy(isCompleted = completed) else it
        }
        saveTasks(context, currentTasks)

        // Increment total completed tasks and log into profile preferences
        val profilePrefs = context.getSharedPreferences("nutriscan_prefs", Context.MODE_PRIVATE)
        val count = profilePrefs.getInt("total_completed_tasks", 0)
        val newCount = if (completed) count + 1 else (count - 1).coerceAtLeast(0)
        val completedLog = (profilePrefs.getStringSet("completed_task_history", emptySet()) ?: emptySet()).toMutableSet()
        val taskObj = currentTasks.find { it.id == taskId }
        if (completed && taskObj != null) {
            completedLog.add("${taskObj.title} [${taskObj.timeLabel}]")
        }
        profilePrefs.edit()
            .putInt("total_completed_tasks", newCount)
            .putStringSet("completed_task_history", completedLog)
            .apply()
    }

    fun hasPendingTasks(context: Context): Boolean {
        val tasks = getTasks(context)
        return tasks.any { !it.isCompleted }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun NotificationReminderSheet(
    onClose: () -> Unit,
    onTasksUpdated: () -> Unit = {}
) {
    val context = LocalContext.current
    val colors = LocalNutriColors.current

    val tasksList = remember { mutableStateListOf<HealthTaskReminder>() }
    var showScheduleDialog by remember { mutableStateOf(false) }
    var activeFilter by remember { mutableStateOf("All") } // "All", "Pending", "Completed"

    fun reloadTasks() {
        tasksList.clear()
        tasksList.addAll(TaskReminderStorage.getTasks(context))
        onTasksUpdated()
    }

    LaunchedEffect(Unit) {
        reloadTasks()
    }

    val filteredTasks = remember(activeFilter, tasksList.toList()) {
        when (activeFilter) {
            "Pending" -> tasksList.filter { !it.isCompleted }
            "Completed" -> tasksList.filter { it.isCompleted }
            else -> tasksList
        }
    }

    androidx.compose.ui.window.Dialog(
        onDismissRequest = onClose,
        properties = androidx.compose.ui.window.DialogProperties(
            usePlatformDefaultWidth = false,
            decorFitsSystemWindows = false
        )
    ) {
        Surface(
            modifier = Modifier.fillMaxSize(),
            color = colors.background
        ) {
            Scaffold(
                topBar = {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .background(colors.surface)
                            .padding(horizontal = 16.dp, vertical = 8.dp)
                    ) {
                        Spacer(modifier = Modifier.windowInsetsTopHeight(WindowInsets.statusBars))

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                modifier = Modifier.weight(1f)
                            ) {
                                IconButton(
                                    onClick = onClose,
                                    modifier = Modifier
                                        .size(36.dp)
                                        .clip(RoundedCornerShape(10.dp))
                                        .background(colors.surfaceVariant)
                                ) {
                                    Icon(
                                        imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                                        contentDescription = "Back",
                                        tint = colors.textPrimary,
                                        modifier = Modifier.size(18.dp)
                                    )
                                }
                                Spacer(modifier = Modifier.width(10.dp))
                                Column {
                                    Text(
                                        text = "Notifications & Tasks",
                                        fontSize = 17.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = colors.textPrimary,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                    Text(
                                        text = "Upcoming scheduled reminders",
                                        fontSize = 11.sp,
                                        color = colors.textMuted,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                }
                            }

                            Spacer(modifier = Modifier.width(10.dp))

                            Surface(
                                shape = RoundedCornerShape(12.dp),
                                color = colors.accentEmerald,
                                shadowElevation = if (colors.isDark) 0.dp else 1.dp,
                                modifier = Modifier
                                    .wrapContentWidth()
                                    .clip(RoundedCornerShape(12.dp))
                                    .clickable { showScheduleDialog = true }
                            ) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    modifier = Modifier.padding(horizontal = 14.dp, vertical = 8.dp)
                                ) {
                                    Icon(
                                        imageVector = Icons.Default.AddAlarm,
                                        contentDescription = null,
                                        tint = Color.White,
                                        modifier = Modifier.size(16.dp)
                                    )
                                    Spacer(modifier = Modifier.width(6.dp))
                                    Text(
                                        text = "+ Reminder",
                                        fontSize = 13.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = Color.White,
                                        maxLines = 1,
                                        softWrap = false
                                    )
                                }
                            }
                        }

                        Spacer(modifier = Modifier.height(12.dp))

                        // Filter Tabs
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            listOf(
                                Triple("All", "All Tasks", tasksList.size),
                                Triple("Pending", "Pending", tasksList.count { !it.isCompleted }),
                                Triple("Completed", "Completed", tasksList.count { it.isCompleted })
                            ).forEach { (key, label, count) ->
                                val isSelected = activeFilter == key
                                Surface(
                                    shape = RoundedCornerShape(10.dp),
                                    color = if (isSelected) colors.primaryContainer else colors.surfaceContainerLowest,
                                    border = BorderStroke(0.8.dp, if (isSelected) colors.primary else colors.cardBorder),
                                    modifier = Modifier
                                        .weight(1f)
                                        .clickable { activeFilter = key }
                                ) {
                                    Row(
                                        modifier = Modifier.padding(vertical = 7.dp),
                                        horizontalArrangement = Arrangement.Center,
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Text(
                                            text = label,
                                            fontSize = 11.sp,
                                            fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium,
                                            color = if (isSelected) colors.onPrimary else colors.textSecondary
                                        )
                                        Spacer(modifier = Modifier.width(4.dp))
                                        Text(
                                            text = "($count)",
                                            fontSize = 9.5.sp,
                                            color = if (isSelected) colors.onPrimary else colors.textMuted
                                        )
                                    }
                                }
                            }
                        }
                    }
                },
                containerColor = colors.background
            ) { innerPadding ->
                LazyColumn(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(innerPadding)
                        .padding(horizontal = 16.dp, vertical = 10.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    item {
                        Surface(
                            shape = RoundedCornerShape(12.dp),
                            color = colors.surfaceContainerLow,
                            border = BorderStroke(0.6.dp, colors.cardBorder),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Row(
                                modifier = Modifier.padding(10.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Icon(
                                    Icons.Outlined.NotificationsActive,
                                    contentDescription = null,
                                    tint = colors.accentEmerald,
                                    modifier = Modifier.size(18.dp)
                                )
                                Spacer(modifier = Modifier.width(8.dp))
                                Text(
                                    text = "💡 Swipe right on any task or tap the checkmark to complete and log to your health profile.",
                                    fontSize = 11.sp,
                                    color = colors.textSecondary,
                                    lineHeight = 15.sp
                                )
                            }
                        }
                    }

                    if (filteredTasks.isEmpty()) {
                        item {
                            Box(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(vertical = 40.dp),
                                contentAlignment = Alignment.Center
                            ) {
                                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                    Text("🎉", fontSize = 32.sp)
                                    Spacer(modifier = Modifier.height(8.dp))
                                    Text(
                                        text = if (activeFilter == "Pending") "All tasks completed!" else "No reminders in this view",
                                        fontSize = 13.5.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = colors.textPrimary
                                    )
                                    Text(
                                        text = "Schedule a reminder above to stay on track.",
                                        fontSize = 11.sp,
                                        color = colors.textMuted
                                    )
                                }
                            }
                        }
                    } else {
                        items(filteredTasks, key = { it.id }) { task ->
                            val dismissState = rememberSwipeToDismissBoxState(
                                confirmValueChange = { dismissValue ->
                                    if (dismissValue == SwipeToDismissBoxValue.StartToEnd || dismissValue == SwipeToDismissBoxValue.EndToStart) {
                                        val newCompleted = !task.isCompleted
                                        TaskReminderStorage.markTaskCompleted(context, task.id, newCompleted)
                                        val idx = tasksList.indexOfFirst { it.id == task.id }
                                        if (idx != -1) {
                                            tasksList[idx] = task.copy(isCompleted = newCompleted)
                                        }
                                        onTasksUpdated()
                                        Toast.makeText(
                                            context,
                                            if (newCompleted) "Task completed & stored in profile!" else "Task marked pending",
                                            Toast.LENGTH_SHORT
                                        ).show()
                                        false // Return false so item snaps back with updated checkbox
                                    } else {
                                        false
                                    }
                                }
                            )

                            SwipeToDismissBox(
                                state = dismissState,
                                backgroundContent = {
                                    val bg = if (task.isCompleted) Color(0xFF64748B) else Color(0xFF10B981)
                                    Box(
                                        modifier = Modifier
                                            .fillMaxSize()
                                            .clip(RoundedCornerShape(14.dp))
                                            .background(bg)
                                            .padding(horizontal = 20.dp),
                                        contentAlignment = Alignment.CenterStart
                                    ) {
                                        Row(verticalAlignment = Alignment.CenterVertically) {
                                            Icon(Icons.Default.Check, contentDescription = null, tint = Color.White)
                                            Spacer(modifier = Modifier.width(8.dp))
                                            Text(
                                                text = if (task.isCompleted) "Mark Pending" else "Complete Task",
                                                fontWeight = FontWeight.Bold,
                                                color = Color.White,
                                                fontSize = 13.sp
                                            )
                                        }
                                    }
                                }
                            ) {
                                TaskCardRow(
                                    task = task,
                                    onToggle = {
                                        val newCompleted = !task.isCompleted
                                        TaskReminderStorage.markTaskCompleted(context, task.id, newCompleted)
                                        val idx = tasksList.indexOfFirst { it.id == task.id }
                                        if (idx != -1) {
                                            tasksList[idx] = task.copy(isCompleted = newCompleted)
                                        }
                                        onTasksUpdated()
                                    }
                                )
                            }
                        }
                    }
                }
            }
        }
    }

    // Schedule New Reminder Dialog
    if (showScheduleDialog) {
        ScheduleReminderDialog(
            onDismiss = { showScheduleDialog = false },
            onSave = { newReminder ->
                val updated = tasksList.toMutableList().apply { add(0, newReminder) }
                TaskReminderStorage.saveTasks(context, updated)
                reloadTasks()
                showScheduleDialog = false
                Toast.makeText(context, "Reminder scheduled successfully!", Toast.LENGTH_SHORT).show()
            }
        )
    }
}

@Composable
private fun TaskCardRow(
    task: HealthTaskReminder,
    onToggle: () -> Unit
) {
    val colors = LocalNutriColors.current
    Surface(
        shape = RoundedCornerShape(14.dp),
        color = colors.surfaceContainerLowest,
        border = BorderStroke(0.8.dp, if (task.isCompleted) colors.cardBorder.copy(alpha = 0.5f) else colors.cardBorder),
        modifier = Modifier
            .fillMaxWidth()
            .clickable { onToggle() }
    ) {
        Row(
            modifier = Modifier.padding(13.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier
                    .size(40.dp)
                    .clip(RoundedCornerShape(10.dp))
                    .background(if (task.isCompleted) colors.surfaceVariant else colors.surfaceContainerLow),
                contentAlignment = Alignment.Center
            ) {
                Text(task.iconEmoji, fontSize = 20.sp)
            }

            Spacer(modifier = Modifier.width(12.dp))

            Column(modifier = Modifier.weight(1f)) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Surface(
                        shape = RoundedCornerShape(5.dp),
                        color = colors.surfaceContainerLow
                    ) {
                        Text(
                            text = task.category,
                            fontSize = 8.5.sp,
                            fontWeight = FontWeight.Bold,
                            color = colors.textMuted,
                            modifier = Modifier.padding(horizontal = 5.dp, vertical = 1.5.dp)
                        )
                    }
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        text = task.timeLabel,
                        fontSize = 10.sp,
                        fontWeight = FontWeight.Medium,
                        color = colors.textMuted
                    )
                }

                Spacer(modifier = Modifier.height(2.dp))

                Text(
                    text = task.title,
                    fontSize = 13.sp,
                    fontWeight = FontWeight.SemiBold,
                    color = if (task.isCompleted) colors.textMuted else colors.textPrimary,
                    textDecoration = if (task.isCompleted) TextDecoration.LineThrough else TextDecoration.None,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }

            Spacer(modifier = Modifier.width(10.dp))

            IconButton(
                onClick = onToggle,
                modifier = Modifier.size(32.dp)
            ) {
                if (task.isCompleted) {
                    Icon(
                        imageVector = Icons.Default.CheckCircle,
                        contentDescription = "Completed",
                        tint = Color(0xFF10B981),
                        modifier = Modifier.size(24.dp)
                    )
                } else {
                    Box(
                        modifier = Modifier
                            .size(22.dp)
                            .clip(CircleShape)
                            .border(1.5.dp, colors.textMuted, CircleShape)
                    )
                }
            }
        }
    }
}

@Composable
fun ScheduleReminderDialog(
    onDismiss: () -> Unit,
    onSave: (HealthTaskReminder) -> Unit
) {
    val colors = LocalNutriColors.current
    var title by remember { mutableStateOf("") }
    var category by remember { mutableStateOf("Meal") }
    var selectedHour by remember { mutableStateOf("01") }
    var selectedMinute by remember { mutableStateOf("30") }
    var selectedAmPm by remember { mutableStateOf("PM") }

    val categories = listOf(
        Pair("Meal", "🥗"),
        Pair("Hydration", "💧"),
        Pair("Audit", "🔍"),
        Pair("Vitamins", "💊"),
        Pair("Custom", "⏰")
    )

    AlertDialog(
        onDismissRequest = onDismiss,
        title = {
            Text("Schedule Health Reminder", fontSize = 16.sp, fontWeight = FontWeight.Bold, color = colors.textPrimary)
        },
        text = {
            Column(
                modifier = Modifier.fillMaxWidth(),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                OutlinedTextField(
                    value = title,
                    onValueChange = { title = it },
                    label = { Text("Reminder Note") },
                    placeholder = { Text("e.g. Afternoon High-Protein Snack") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(10.dp)
                )

                Text("Category", fontSize = 11.5.sp, fontWeight = FontWeight.Bold, color = colors.textMuted)

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    categories.forEach { (cat, emoji) ->
                        val isSelected = category == cat
                        Surface(
                            shape = RoundedCornerShape(8.dp),
                            color = if (isSelected) colors.primaryContainer else colors.surfaceContainerLow,
                            border = BorderStroke(0.8.dp, if (isSelected) colors.primary else colors.cardBorder),
                            modifier = Modifier
                                .weight(1f)
                                .clickable { category = cat }
                        ) {
                            Column(
                                modifier = Modifier.padding(vertical = 6.dp),
                                horizontalAlignment = Alignment.CenterHorizontally
                            ) {
                                Text(emoji, fontSize = 14.sp)
                                Text(cat, fontSize = 8.5.sp, fontWeight = FontWeight.Bold, color = if (isSelected) colors.onPrimary else colors.textSecondary)
                            }
                        }
                    }
                }

                Text("Time", fontSize = 11.5.sp, fontWeight = FontWeight.Bold, color = colors.textMuted)

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    OutlinedTextField(
                        value = selectedHour,
                        onValueChange = { if (it.length <= 2) selectedHour = it },
                        modifier = Modifier.weight(1f),
                        singleLine = true,
                        label = { Text("HH") },
                        shape = RoundedCornerShape(8.dp)
                    )
                    Text(":", fontSize = 18.sp, fontWeight = FontWeight.Bold, color = colors.textPrimary)
                    OutlinedTextField(
                        value = selectedMinute,
                        onValueChange = { if (it.length <= 2) selectedMinute = it },
                        modifier = Modifier.weight(1f),
                        singleLine = true,
                        label = { Text("MM") },
                        shape = RoundedCornerShape(8.dp)
                    )
                    Row(
                        modifier = Modifier.weight(1.2f),
                        horizontalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        listOf("AM", "PM").forEach { ampm ->
                            val isSel = selectedAmPm == ampm
                            Surface(
                                shape = RoundedCornerShape(8.dp),
                                color = if (isSel) colors.accentEmerald else colors.surfaceContainerLow,
                                modifier = Modifier
                                    .weight(1f)
                                    .clickable { selectedAmPm = ampm }
                            ) {
                                Text(
                                    text = ampm,
                                    fontSize = 11.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = if (isSel) Color.White else colors.textPrimary,
                                    textAlign = androidx.compose.ui.text.style.TextAlign.Center,
                                    modifier = Modifier.padding(vertical = 12.dp)
                                )
                            }
                        }
                    }
                }
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    val finalTitle = title.trim().ifEmpty { "$category Reminder" }
                    val emoji = categories.firstOrNull { it.first == category }?.second ?: "⏰"
                    val timeStr = "$selectedHour:$selectedMinute $selectedAmPm"
                    val reminder = HealthTaskReminder(
                        id = "rem_${System.currentTimeMillis()}",
                        title = finalTitle,
                        timeLabel = timeStr,
                        category = category,
                        iconEmoji = emoji
                    )
                    onSave(reminder)
                },
                colors = ButtonDefaults.buttonColors(containerColor = colors.accentEmerald)
            ) {
                Text("Schedule Alert", color = Color.White, fontWeight = FontWeight.Bold)
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("Cancel", color = colors.textMuted)
            }
        }
    )
}
