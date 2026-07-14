package com.taskmaster.app.ui.analytics

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.taskmaster.app.data.local.TaskMasterApplication
import com.taskmaster.app.data.local.TaskRepository
import com.taskmaster.app.data.model.Task
import com.taskmaster.app.ui.TaskMasterBottomNav
import com.taskmaster.app.ui.theme.*
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.KeyboardArrowDown
import java.util.*

@Composable
fun AnalyticsScreen(
    userId: Int,
    onNavigateToDashboard: () -> Unit,
    onNavigateToTasks: () -> Unit,
    onNavigateToCalendar: () -> Unit
) {
    val context = LocalContext.current
    val app = context.applicationContext as TaskMasterApplication
    val repository = remember { TaskRepository(app.database.taskDao()) }
    val allTasks by repository.getTasksByUser(userId).collectAsState(initial = emptyList())

    val totalTasks = allTasks.size
    val completedTasks = allTasks.count { it.isCompleted }
    val completionRate = if (totalTasks > 0) (completedTasks * 100f / totalTasks) else 0f
    val streak = remember(allTasks) { calculateStreak(allTasks) }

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

    // Last 7 days data
    val last7Days = remember(allTasks) {
        val days = mutableListOf<Pair<String, Int>>()
        val dayNames = listOf("MON", "TUE", "WED", "THU", "FRI", "SAT", "SUN")
        val cal = Calendar.getInstance()
        // Go back 6 days
        cal.add(Calendar.DAY_OF_MONTH, -6)
        for (i in 0..6) {
            val start = cal.apply {
                set(Calendar.HOUR_OF_DAY, 0)
                set(Calendar.MINUTE, 0)
                set(Calendar.SECOND, 0)
                set(Calendar.MILLISECOND, 0)
            }.timeInMillis
            val end = start + 86400000L
            val count = allTasks.count {
                it.isCompleted && it.dueDate != null && it.dueDate in start..end
            }
            val dayOfWeek = cal.get(Calendar.DAY_OF_WEEK)
            val dayName = when (dayOfWeek) {
                Calendar.MONDAY -> "MON"
                Calendar.TUESDAY -> "TUE"
                Calendar.WEDNESDAY -> "WED"
                Calendar.THURSDAY -> "THU"
                Calendar.FRIDAY -> "FRI"
                Calendar.SATURDAY -> "SAT"
                else -> "SUN"
            }
            days.add(dayName to count)
            cal.add(Calendar.DAY_OF_MONTH, 1)
        }
        days
    }

    val maxBarValue = last7Days.maxOfOrNull { it.second } ?: 1

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(DarkBg)
    ) {
        // Header
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .statusBarsPadding()
                .padding(horizontal = 20.dp, vertical = 16.dp)
        ) {
            Text(
                "Analytics",
                fontSize = 22.sp,
                fontWeight = FontWeight.Bold,
                color = TextPrimary
            )
            Text(
                "Your Productivity Overview",
                fontSize = 13.sp,
                color = TextSecondary
            )
        }

        HorizontalDivider(color = DarkBorder, thickness = 0.5.dp)

        Column(
            modifier = Modifier
                .weight(1f)
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 16.dp, vertical = 12.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            // Streak Banner
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(12.dp))
                    .background(DarkCard)
                    .padding(16.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Box(
                    modifier = Modifier
                        .size(42.dp)
                        .clip(CircleShape)
                        .background(Purple.copy(alpha = 0.2f)),
                    contentAlignment = Alignment.Center
                ) {
                    Text("🔥", fontSize = 20.sp)
                }
                Spacer(modifier = Modifier.width(12.dp))
                Column {
                    Text(
                        "$streak-day streak!",
                        color = TextPrimary,
                        fontWeight = FontWeight.Bold,
                        fontSize = 16.sp
                    )
                    Text(
                        "Keep it up, ${if (userId > 0) "champ" else "James"}",
                        color = TextSecondary,
                        fontSize = 13.sp
                    )
                }
            }

            // Stats Row
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                // Due Today %
                Box(
                    modifier = Modifier
                        .weight(1f)
                        .clip(RoundedCornerShape(12.dp))
                        .background(DarkCard)
                        .padding(16.dp)
                ) {
                    Column {
                        Text(
                            "${completionRate.toInt()}%",
                            fontSize = 28.sp,
                            fontWeight = FontWeight.Bold,
                            color = Purple
                        )
                        Text("Due today", color = TextSecondary, fontSize = 13.sp)
                    }
                }
                // Completed
                Box(
                    modifier = Modifier
                        .weight(1f)
                        .clip(RoundedCornerShape(12.dp))
                        .background(DarkCard)
                        .padding(16.dp)
                ) {
                    Column {
                        Text(
                            completedTasks.toString(),
                            fontSize = 28.sp,
                            fontWeight = FontWeight.Bold,
                            color = StatGreen
                        )
                        Text("Completed", color = TextSecondary, fontSize = 13.sp)
                    }
                }
            }

            // Bar Chart - Last 7 Days
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(12.dp))
                    .background(DarkCard)
                    .padding(16.dp)
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(
                        Icons.Default.KeyboardArrowDown,
                        contentDescription = null,
                        tint = TextSecondary,
                        modifier = Modifier.size(16.dp)
                    )
                    Text(
                        " TASKS COMPLETED - LAST 7 DAYS",
                        color = TextSecondary,
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Bold
                    )
                }

                Spacer(modifier = Modifier.height(16.dp))

                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(120.dp),
                    horizontalArrangement = Arrangement.SpaceEvenly,
                    verticalAlignment = Alignment.Bottom
                ) {
                    val todayDayName = when (Calendar.getInstance().get(Calendar.DAY_OF_WEEK)) {
                        Calendar.MONDAY -> "MON"
                        Calendar.TUESDAY -> "TUE"
                        Calendar.WEDNESDAY -> "WED"
                        Calendar.THURSDAY -> "THU"
                        Calendar.FRIDAY -> "FRI"
                        Calendar.SATURDAY -> "SAT"
                        else -> "SUN"
                    }

                    last7Days.forEach { (day, count) ->
                        val barHeight = if (maxBarValue > 0)
                            ((count.toFloat() / maxBarValue) * 100).dp
                        else 8.dp
                        val isToday = day == todayDayName
                        Column(
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.Bottom,
                            modifier = Modifier.weight(1f)
                        ) {
                            Box(
                                modifier = Modifier
                                    .width(24.dp)
                                    .height(barHeight.coerceAtLeast(8.dp))
                                    .clip(RoundedCornerShape(topStart = 4.dp, topEnd = 4.dp))
                                    .background(
                                        if (isToday) Purple
                                        else PurpleLight.copy(alpha = 0.5f)
                                    )
                            )
                            Spacer(modifier = Modifier.height(4.dp))
                            Text(
                                day,
                                fontSize = 10.sp,
                                color = if (isToday) Purple else TextSecondary,
                                fontWeight = if (isToday) FontWeight.Bold else FontWeight.Normal
                            )
                        }
                    }
                }
            }

            // Priority Breakdown
            // Category Breakdown — only completed tasks
            val completedByCategory = allTasks
                .filter { it.isCompleted && it.category != "None" }
                .groupBy { it.category }
                .map { (category, tasks) -> category to tasks.size }
                .sortedByDescending { it.second }

            val totalCompleted = completedByCategory.sumOf { it.second }.coerceAtLeast(1)

            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(12.dp))
                    .background(DarkCard)
                    .padding(16.dp)
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(
                        Icons.Default.KeyboardArrowDown,
                        contentDescription = null,
                        tint = TextSecondary,
                        modifier = Modifier.size(16.dp)
                    )
                    Text(
                        " COMPLETED BY CATEGORY",
                        color = TextSecondary,
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Bold
                    )
                }

                Spacer(modifier = Modifier.height(16.dp))

                if (completedByCategory.isEmpty()) {
                    Text(
                        "No completed tasks with categories yet",
                        color = TextHint,
                        fontSize = 13.sp
                    )
                } else {
                    completedByCategory.forEach { (category, count) ->
                        val color = com.taskmaster.app.ui.getCategoryColor(category)
                        val ratio = count.toFloat() / totalCompleted

                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(vertical = 6.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            // Category color dot
                            Box(
                                modifier = Modifier
                                    .size(12.dp)
                                    .clip(RoundedCornerShape(3.dp))
                                    .background(color)
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            // Progress bar
                            Box(
                                modifier = Modifier
                                    .weight(1f)
                                    .height(10.dp)
                                    .clip(RoundedCornerShape(5.dp))
                                    .background(DarkBg)
                            ) {
                                Box(
                                    modifier = Modifier
                                        .fillMaxHeight()
                                        .fillMaxWidth(ratio)
                                        .clip(RoundedCornerShape(5.dp))
                                        .background(color)
                                )
                            }
                            Spacer(modifier = Modifier.width(8.dp))
                            // Label + count
                            Text(
                                "$category ($count)",
                                color = TextSecondary,
                                fontSize = 12.sp,
                                modifier = Modifier.width(90.dp),
                                maxLines = 1,
                                overflow = androidx.compose.ui.text.style.TextOverflow.Ellipsis
                            )
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(80.dp))
        }

        TaskMasterBottomNav(
            currentRoute = "analytics",
            onHome = onNavigateToDashboard,
            onTasks = onNavigateToTasks,
            onCalendar = onNavigateToCalendar,
            onAnalytics = {}
        )
    }
}

fun calculateStreak(tasks: List<Task>): Int {
    val completedDates = tasks
        .filter { it.isCompleted && it.dueDate != null }
        .map {
            Calendar.getInstance().apply { timeInMillis = it.dueDate!! }.let { cal ->
                "${cal.get(Calendar.YEAR)}-${cal.get(Calendar.MONTH)}-${cal.get(Calendar.DAY_OF_MONTH)}"
            }
        }.toSet()

    var streak = 0
    val cal = Calendar.getInstance()
    while (true) {
        val key = "${cal.get(Calendar.YEAR)}-${cal.get(Calendar.MONTH)}-${cal.get(Calendar.DAY_OF_MONTH)}"
        if (completedDates.contains(key)) {
            streak++
            cal.add(Calendar.DAY_OF_MONTH, -1)
        } else break
    }
    return streak
}