package com.taskmaster.app.ui

import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.background
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.taskmaster.app.data.local.TaskMasterApplication
import com.taskmaster.app.data.local.TaskRepository
import com.taskmaster.app.data.model.Task
import com.taskmaster.app.ui.tasks.TaskDetailSheet
import com.taskmaster.app.ui.theme.*
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import java.text.SimpleDateFormat
import java.util.*

@OptIn(ExperimentalMaterial3Api::class, ExperimentalFoundationApi::class)
@Composable
fun DashboardScreen(
    userId: Int,
    username: String,
    onNavigateToTasks: () -> Unit,
    onNavigateToCalendar: () -> Unit,
    onNavigateToAnalytics: () -> Unit,
    onAddTask: () -> Unit,
    onLogout: () -> Unit = {}
) {
    val context = LocalContext.current
    val app = context.applicationContext as TaskMasterApplication
    val repository = remember(userId) { TaskRepository(app.database.taskDao()) }
    val allTasks by repository.getTasksByUser(userId).collectAsState(initial = emptyList())
    var selectedTask by remember { mutableStateOf<Task?>(null) }
    var showEditDialog by remember { mutableStateOf(false) }
    var showLogoutDialog by remember { mutableStateOf(false) }

    val startOfDay = Calendar.getInstance().apply {
        set(Calendar.HOUR_OF_DAY, 0)
        set(Calendar.MINUTE, 0)
        set(Calendar.SECOND, 0)
        set(Calendar.MILLISECOND, 0)
    }.timeInMillis
    val endOfDay = startOfDay + 86400000L

    val dueToday = allTasks.count {
        it.dueDate != null && it.dueDate in startOfDay..endOfDay && !it.isCompleted
    }
    val completed = allTasks.count { it.isCompleted }
    val overdue = allTasks.count {
        it.dueDate != null && it.dueDate < startOfDay && !it.isCompleted
    }
    val highPriority = allTasks.count { it.priority == "High" && !it.isCompleted }

    // ✅ Fixed: only show non-completed tasks for today
    val todayTasks = allTasks.filter {
        it.dueDate != null && it.dueDate in startOfDay..endOfDay && !it.isCompleted
    }

    val greeting = when (Calendar.getInstance().get(Calendar.HOUR_OF_DAY)) {
        in 0..11 -> "Good morning"
        in 12..17 -> "Good afternoon"
        else -> "Good evening"
    }

    val dateFormat = SimpleDateFormat("EEEE, MMMM d", Locale.getDefault())
    val today = dateFormat.format(Date())
    val initials = username.take(2).uppercase()

    // Logout Dialog
    if (showLogoutDialog) {
        AlertDialog(
            onDismissRequest = { showLogoutDialog = false },
            containerColor = DarkSurface,
            title = { Text("Logout", color = TextPrimary, fontWeight = FontWeight.Bold) },
            text = { Text("Are you sure you want to logout?", color = TextSecondary) },
            confirmButton = {
                TextButton(onClick = {
                    showLogoutDialog = false
                    onLogout()
                }) {
                    Text("Logout", color = PriorityHigh, fontWeight = FontWeight.Bold)
                }
            },
            dismissButton = {
                TextButton(onClick = { showLogoutDialog = false }) {
                    Text("Cancel", color = TextSecondary)
                }
            }
        )
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(DarkBg)
    ) {
        // Header
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 20.dp, vertical = 16.dp)
                .statusBarsPadding(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column {
                Text(
                    "$greeting, $username!",
                    fontSize = 22.sp,
                    fontWeight = FontWeight.Bold,
                    color = TextPrimary
                )
                Text(
                    "$today • $dueToday tasks today",
                    fontSize = 13.sp,
                    color = TextSecondary
                )
            }
            Box(
                modifier = Modifier
                    .size(42.dp)
                    .clip(CircleShape)
                    .background(Purple)
                    .combinedClickable(onClick = { showLogoutDialog = true }),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    initials,
                    color = TextPrimary,
                    fontWeight = FontWeight.Bold,
                    fontSize = 16.sp
                )
            }
        }

        HorizontalDivider(color = DarkBorder, thickness = 0.5.dp)

        LazyColumn(
            modifier = Modifier.weight(1f),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            // Stats Grid
            item {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    StatBox(modifier = Modifier.weight(1f), value = dueToday.toString(), label = "Due today", valueColor = StatPurple)
                    StatBox(modifier = Modifier.weight(1f), value = completed.toString(), label = "Completed", valueColor = StatGreen)
                }
            }
            item {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    StatBox(modifier = Modifier.weight(1f), value = overdue.toString(), label = "Overdue", valueColor = StatOrange)
                    StatBox(modifier = Modifier.weight(1f), value = highPriority.toString(), label = "High Priority", valueColor = StatRed)
                }
            }

            // Today's Tasks
            item {
                Text(
                    "Today's Task",
                    fontSize = 17.sp,
                    fontWeight = FontWeight.Bold,
                    color = TextPrimary,
                    modifier = Modifier.padding(top = 8.dp)
                )
            }

            if (todayTasks.isEmpty()) {
                item {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(12.dp))
                            .background(DarkCard)
                            .padding(24.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Text("No tasks for today! 🎉", color = TextSecondary)
                    }
                }
            } else {
                items(todayTasks, key = { "dashboard_${it.id}" }) { task ->
                    DashboardTaskItem(
                        task = task,
                        onToggleComplete = {
                            CoroutineScope(Dispatchers.Main).launch {
                                val recurrenceStr = task.recurrence.trim()
                                val isRecurring = recurrenceStr.isNotEmpty() &&
                                        recurrenceStr.lowercase() != "none"

                                if (!task.isCompleted && isRecurring) {
                                    // Calculate next due date using java.time
                                    val nextDueDate: Long? = try {
                                        val zonedDateTime = java.time.Instant
                                            .ofEpochMilli(task.dueDate ?: System.currentTimeMillis())
                                            .atZone(java.time.ZoneId.systemDefault())
                                        val nextDate = when (recurrenceStr) {
                                            "Daily" -> zonedDateTime.plusDays(1)
                                            "Weekly" -> zonedDateTime.plusWeeks(1)
                                            "Monthly" -> zonedDateTime.plusMonths(1)
                                            else -> null
                                        }
                                        nextDate?.toInstant()?.toEpochMilli()
                                    } catch (e: Exception) {
                                        System.currentTimeMillis() + 86400000L
                                    }

                                    // Mark current as completed (Analytics counts it)
                                    repository.updateTask(task.copy(isCompleted = true))

                                    // Insert new recurring task
                                    repository.insertTask(
                                        Task(
                                            id = 0,
                                            userId = task.userId,
                                            title = task.title,
                                            dueDate = nextDueDate,
                                            dueTime = task.dueTime,
                                            priority = task.priority,
                                            isCompleted = false,
                                            recurrence = task.recurrence,
                                            category = task.category,
                                            notes = task.notes,
                                            createdAt = System.currentTimeMillis()
                                        )
                                    )
                                } else {
                                    repository.updateTask(task.copy(isCompleted = !task.isCompleted))
                                }
                            }
                        },
                        onClick = { selectedTask = task }
                    )
                }
            }

            // Add Task Button
            item {
                OutlinedButton(
                    onClick = onAddTask,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(52.dp),
                    shape = RoundedCornerShape(12.dp),
                    border = androidx.compose.foundation.BorderStroke(1.dp, DarkBorder)
                ) {
                    Text("+ Add Task", color = TextPrimary, fontSize = 15.sp)
                }
            }

            item { Spacer(modifier = Modifier.height(80.dp)) }
        }

        TaskMasterBottomNav(
            currentRoute = "dashboard",
            onHome = {},
            onTasks = onNavigateToTasks,
            onCalendar = onNavigateToCalendar,
            onAnalytics = onNavigateToAnalytics
        )
    }

    // Task Detail Sheet
    if (selectedTask != null) {
        TaskDetailSheet(
            task = selectedTask!!,
            onDismiss = { selectedTask = null },
            onEdit = { showEditDialog = true },
            onDelete = {
                val taskToDelete = selectedTask!!
                CoroutineScope(Dispatchers.IO).launch {
                    repository.deleteTask(taskToDelete)
                }
                selectedTask = null
            }
        )
    }

    // Edit Task Dialog
    if (showEditDialog && selectedTask != null) {
        com.taskmaster.app.ui.tasks.AddTaskScreen(
            userId = userId,
            task = selectedTask,
            onBack = {
                showEditDialog = false
                selectedTask = null
            },
            onSaved = {
                showEditDialog = false
                selectedTask = null
            }
        )
    }
}

@Composable
fun StatBox(
    modifier: Modifier = Modifier,
    value: String,
    label: String,
    valueColor: androidx.compose.ui.graphics.Color
) {
    Box(
        modifier = modifier
            .clip(RoundedCornerShape(12.dp))
            .background(DarkCard)
            .padding(16.dp)
    ) {
        Column {
            Text(value, fontSize = 28.sp, fontWeight = FontWeight.Bold, color = valueColor)
            Text(label, fontSize = 13.sp, color = TextSecondary)
        }
    }
}

@OptIn(ExperimentalFoundationApi::class)
@Composable
fun DashboardTaskItem(
    task: Task,
    onToggleComplete: () -> Unit,
    onClick: () -> Unit
) {
    val categoryColor = getCategoryColor(task.category)
    val circleColor = when (task.priority) {
        "High" -> PriorityHigh
        "Medium" -> PriorityMed
        "Low" -> PriorityLow
        else -> DarkBorder
    }

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(12.dp))
            .background(DarkCard)
            .combinedClickable(onClick = onClick)
            .padding(12.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Box(
            modifier = Modifier.size(28.dp),
            contentAlignment = Alignment.Center
        ) {
            if (task.isCompleted) {
                Box(
                    modifier = Modifier
                        .size(28.dp)
                        .clip(CircleShape)
                        .background(circleColor)
                        .combinedClickable(onClick = onToggleComplete),
                    contentAlignment = Alignment.Center
                ) {
                    Text("✓", color = TextPrimary, fontSize = 14.sp, fontWeight = FontWeight.Bold)
                }
            } else {
                androidx.compose.foundation.Canvas(
                    modifier = Modifier
                        .size(28.dp)
                        .combinedClickable(onClick = onToggleComplete)
                ) {
                    drawCircle(
                        color = circleColor,
                        style = androidx.compose.ui.graphics.drawscope.Stroke(width = 2.dp.toPx())
                    )
                }
            }
        }

        Spacer(modifier = Modifier.width(10.dp))

        Column(modifier = Modifier.weight(1f)) {
            Text(
                task.title,
                color = if (task.isCompleted) TextSecondary else TextPrimary,
                fontWeight = FontWeight.Medium,
                fontSize = 15.sp,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
                textDecoration = if (task.isCompleted)
                    androidx.compose.ui.text.style.TextDecoration.LineThrough
                else null
            )
            Text(
                buildString {
                    if (task.dueTime.isNotEmpty()) append("Due ${task.dueTime}")
                    if (task.dueTime.isNotEmpty() && task.category != "None") append(" • ")
                    if (task.category != "None") append(task.category)
                },
                color = TextSecondary,
                fontSize = 12.sp,
                maxLines = 1
            )
        }

        if (task.category != "None") {
            Spacer(modifier = Modifier.width(8.dp))
            Box(
                modifier = Modifier
                    .clip(RoundedCornerShape(20.dp))
                    .background(categoryColor.copy(alpha = 0.2f))
                    .padding(horizontal = 10.dp, vertical = 4.dp)
            ) {
                Text(
                    task.category.lowercase(),
                    color = categoryColor,
                    fontSize = 11.sp,
                    fontWeight = FontWeight.Medium
                )
            }
        }
    }
}

fun getCategoryColor(category: String): androidx.compose.ui.graphics.Color {
    return when (category.lowercase()) {
        "school" -> ColorSchool
        "health" -> ColorHealth
        "work" -> ColorWork
        "personal" -> ColorPersonal
        "habit" -> ColorHabit
        "exam" -> ColorExam
        else -> Purple
    }
}