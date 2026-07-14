package com.taskmaster.app.ui.tasks

import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.background
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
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
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.taskmaster.app.data.local.TaskMasterApplication
import com.taskmaster.app.data.local.TaskRepository
import com.taskmaster.app.data.model.Task
import com.taskmaster.app.ui.TaskMasterBottomNav
import com.taskmaster.app.ui.getCategoryColor
import com.taskmaster.app.ui.theme.*
import java.util.*

@OptIn(ExperimentalMaterial3Api::class, ExperimentalFoundationApi::class)
@Composable
fun TaskScreen(
    userId: Int,
    username: String,
    onNavigateToCalendar: () -> Unit,
    onNavigateToAnalytics: () -> Unit,
    onNavigateToDashboard: () -> Unit,
    onLogout: () -> Unit
) {
    val context = LocalContext.current
    val app = context.applicationContext as TaskMasterApplication
    val viewModel = remember {
        TaskViewModel(TaskRepository(app.database.taskDao()), userId)
    }

    val uiState by viewModel.uiState.collectAsState()
    var showAddDialog by remember { mutableStateOf(false) }
    var selectedTask by remember { mutableStateOf<Task?>(null) }

    val startOfDay = Calendar.getInstance().apply {
        set(Calendar.HOUR_OF_DAY, 0); set(Calendar.MINUTE, 0)
        set(Calendar.SECOND, 0); set(Calendar.MILLISECOND, 0)
    }.timeInMillis
    val endOfDay = startOfDay + 86400000L
    val tomorrowEnd = endOfDay + 86400000L

    val filteredTasks = remember(uiState.tasks, uiState.filter) {
        when (uiState.filter) {
            TaskFilter.TODAY -> uiState.tasks.filter {
                it.dueDate != null && it.dueDate in startOfDay..endOfDay
            }
            TaskFilter.UPCOMING -> uiState.tasks.filter {
                it.dueDate != null && it.dueDate > endOfDay && !it.isCompleted
            }
            TaskFilter.COMPLETED -> uiState.tasks.filter { it.isCompleted }
            TaskFilter.ALL -> uiState.tasks
        }
    }

    val overdueTasks = filteredTasks.filter {
        it.dueDate != null && it.dueDate < startOfDay && !it.isCompleted
    }
    val todayTasks = filteredTasks.filter {
        it.dueDate != null && it.dueDate in startOfDay..endOfDay && !it.isCompleted
    }
    val tomorrowTasks = filteredTasks.filter {
        it.dueDate != null && it.dueDate in endOfDay..tomorrowEnd && !it.isCompleted
    }
    val otherTasks = filteredTasks.filter {
        (it.dueDate == null || it.dueDate > tomorrowEnd) && !it.isCompleted
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(DarkBg)
    ) {
        // Top Bar
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .statusBarsPadding()
                .padding(horizontal = 20.dp, vertical = 16.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text("All Task", fontSize = 22.sp, fontWeight = FontWeight.Bold, color = TextPrimary)
            Row {
                if (uiState.selectedTaskIds.isNotEmpty()) {
                    TextButton(onClick = { viewModel.completeSelectedTasks() }) {
                        Text("Complete", color = Purple)
                    }
                    TextButton(onClick = { viewModel.deleteSelectedTasks() }) {
                        Text("Delete", color = PriorityHigh)
                    }
                    TextButton(onClick = { viewModel.clearSelection() }) {
                        Text("Cancel", color = TextSecondary)
                    }
                } else {
                    TextButton(onClick = { }) {
                        Text("Edit", color = Purple, fontSize = 15.sp)
                    }
                }
            }
        }


        // Filter Tabs
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp),
            horizontalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            TaskFilter.entries.forEach { filter ->
                val isSelected = uiState.filter == filter
                Box(
                    modifier = Modifier
                        .clip(RoundedCornerShape(20.dp))
                        .background(if (isSelected) TextPrimary else DarkCard)
                        .combinedClickable(onClick = { viewModel.setFilter(filter) })
                        .padding(horizontal = 12.dp, vertical = 8.dp)
                ) {
                    Text(
                        text = when (filter) {
                            TaskFilter.ALL -> "All"
                            TaskFilter.TODAY -> "Today"
                            TaskFilter.UPCOMING -> "Upcoming"
                            TaskFilter.COMPLETED -> "Completed"
                        },
                        color = if (isSelected) DarkBg else TextSecondary,
                        fontSize = 12.sp,
                        maxLines = 1,
                        fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Normal
                    )
                }
            }
        }

        Spacer(modifier = Modifier.height(16.dp))

        // Task List
        LazyColumn(
            modifier = Modifier.weight(1f),
            contentPadding = PaddingValues(horizontal = 16.dp, vertical = 4.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            // Overdue section
            if (uiState.filter == TaskFilter.ALL && overdueTasks.isNotEmpty()) {
                item {
                    Text(
                        "Overdue",
                        color = PriorityHigh,
                        fontWeight = FontWeight.Bold,
                        fontSize = 15.sp,
                        modifier = Modifier.padding(vertical = 4.dp)
                    )
                }
                items(overdueTasks, key = { "overdue_${it.id}" }) { task ->
                    TaskListItem(
                        task = task,
                        isSelected = task.id in uiState.selectedTaskIds,
                        onToggleComplete = { viewModel.toggleTaskComplete(task) },
                        onLongClick = { viewModel.toggleTaskSelection(task.id) },
                        onClick = {
                            if (uiState.selectedTaskIds.isNotEmpty())
                                viewModel.toggleTaskSelection(task.id)
                            else selectedTask = task
                        }
                    )
                }
            }

            // Today section
            if ((uiState.filter == TaskFilter.ALL || uiState.filter == TaskFilter.TODAY) && todayTasks.isNotEmpty()) {
                item {
                    Text(
                        "Today's Task",
                        color = TextPrimary,
                        fontWeight = FontWeight.Bold,
                        fontSize = 15.sp,
                        modifier = Modifier.padding(vertical = 4.dp)
                    )
                }
                items(todayTasks, key = { "today_${it.id}" }) { task ->
                    TaskListItem(
                        task = task,
                        isSelected = task.id in uiState.selectedTaskIds,
                        onToggleComplete = { viewModel.toggleTaskComplete(task) },
                        onLongClick = { viewModel.toggleTaskSelection(task.id) },
                        onClick = {
                            if (uiState.selectedTaskIds.isNotEmpty())
                                viewModel.toggleTaskSelection(task.id)
                            else selectedTask = task
                        }
                    )
                }
            }

            // Tomorrow section
            if ((uiState.filter == TaskFilter.ALL || uiState.filter == TaskFilter.UPCOMING) && tomorrowTasks.isNotEmpty()) {
                item {
                    Text(
                        "Tomorrow",
                        color = TextPrimary,
                        fontWeight = FontWeight.Bold,
                        fontSize = 15.sp,
                        modifier = Modifier.padding(vertical = 4.dp)
                    )
                }
                items(tomorrowTasks, key = { "tomorrow_${it.id}" }) { task ->
                    TaskListItem(
                        task = task,
                        isSelected = task.id in uiState.selectedTaskIds,
                        onToggleComplete = { viewModel.toggleTaskComplete(task) },
                        onLongClick = { viewModel.toggleTaskSelection(task.id) },
                        onClick = {
                            if (uiState.selectedTaskIds.isNotEmpty())
                                viewModel.toggleTaskSelection(task.id)
                            else selectedTask = task
                        }
                    )
                }
            }

            // Upcoming (beyond tomorrow) section
            if ((uiState.filter == TaskFilter.ALL || uiState.filter == TaskFilter.UPCOMING) && otherTasks.isNotEmpty()) {
                item {
                    Text(
                        "Upcoming",
                        color = TextPrimary,
                        fontWeight = FontWeight.Bold,
                        fontSize = 15.sp,
                        modifier = Modifier.padding(vertical = 4.dp)
                    )
                }
                items(otherTasks, key = { "other_${it.id}" }) { task ->
                    TaskListItem(
                        task = task,
                        isSelected = task.id in uiState.selectedTaskIds,
                        onToggleComplete = { viewModel.toggleTaskComplete(task) },
                        onLongClick = { viewModel.toggleTaskSelection(task.id) },
                        onClick = {
                            if (uiState.selectedTaskIds.isNotEmpty())
                                viewModel.toggleTaskSelection(task.id)
                            else selectedTask = task
                        }
                    )
                }
            }

            // Completed section
            if (uiState.filter == TaskFilter.COMPLETED) {
                items(filteredTasks, key = { "completed_${it.id}" }) { task ->
                    TaskListItem(
                        task = task,
                        isSelected = task.id in uiState.selectedTaskIds,
                        onToggleComplete = { viewModel.toggleTaskComplete(task) },
                        onLongClick = { viewModel.toggleTaskSelection(task.id) },
                        onClick = { selectedTask = task }
                    )
                }
            }

            // Empty state
            if (filteredTasks.isEmpty()) {
                item {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(top = 60.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Text("No tasks here! 🎉", color = TextSecondary, fontSize = 16.sp)
                    }
                }
            }

            item { Spacer(modifier = Modifier.height(80.dp)) }
        }

        // Bottom Nav
        TaskMasterBottomNav(
            currentRoute = "tasks",
            onHome = onNavigateToDashboard,
            onTasks = {},
            onCalendar = onNavigateToCalendar,
            onAnalytics = onNavigateToAnalytics
        )
    }

    // FAB
    Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.BottomEnd) {
        FloatingActionButton(
            onClick = { showAddDialog = true },
            modifier = Modifier.padding(end = 20.dp, bottom = 130.dp),
            containerColor = Purple,
            shape = CircleShape
        ) {
            Icon(Icons.Default.Add, contentDescription = "Add", tint = TextPrimary)
        }
    }

    // Task Detail Bottom Sheet
    // Task Detail Bottom Sheet
    selectedTask?.let { task ->
        TaskDetailSheet(
            task = task,
            onDismiss = { selectedTask = null },
            onEdit = {
                showAddDialog = true
                // keep selectedTask so AddTaskScreen gets it
            },
            onDelete = {
                viewModel.deleteTask(task)
                selectedTask = null
            }
        )
    }

// Add/Edit Task Dialog
    if (showAddDialog) {
        AddTaskScreen(
            userId = userId,
            task = if (selectedTask != null) selectedTask else null,
            onBack = {
                showAddDialog = false
                selectedTask = null
            },
            onSaved = {
                showAddDialog = false
                selectedTask = null
            }
        )
    }
}

@OptIn(ExperimentalFoundationApi::class)
@Composable

fun TaskListItem(
    task: Task,
    isSelected: Boolean,
    onToggleComplete: () -> Unit,
    onLongClick: () -> Unit,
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
            .background(if (isSelected) Purple.copy(alpha = 0.2f) else DarkCard)
            .combinedClickable(onLongClick = onLongClick, onClick = onClick)
            .padding(12.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Box(
            modifier = Modifier
                .size(28.dp)
                .clip(CircleShape)
                .background(Color.Transparent),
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
            } // closes else
        } // closes Box

        Spacer(modifier = Modifier.width(12.dp))

        Column(modifier = Modifier.weight(1f)) {
            Text(
                task.title,
                color = if (task.isCompleted) TextSecondary else TextPrimary,
                fontWeight = FontWeight.Medium,
                fontSize = 15.sp,
                maxLines = 1,
                overflow = androidx.compose.ui.text.style.TextOverflow.Ellipsis,
                textDecoration = if (task.isCompleted) TextDecoration.LineThrough else null
            )
            Text(
                buildString {
                    if (task.dueTime.isNotEmpty()) append("Due ${task.dueTime}")
                    if (task.dueTime.isNotEmpty() && task.category != "None") append(" • ")
                    if (task.category != "None") append(task.category)
                },
                color = TextSecondary,
                fontSize = 12.sp,
                maxLines = 1,
                overflow = androidx.compose.ui.text.style.TextOverflow.Ellipsis
            )
        }

        if (task.category != "None") {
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

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun TaskDetailSheet(
    task: Task,
    onDismiss: () -> Unit,
    onEdit: () -> Unit,
    onDelete: () -> Unit
) {
    val categoryColor = getCategoryColor(task.category)
    val priorityColor = when (task.priority) {
        "High" -> PriorityHigh
        "Medium" -> PriorityMed
        "Low" -> PriorityLow
        else -> TextSecondary
    }

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        containerColor = DarkSurface,
        dragHandle = {
            Box(
                modifier = Modifier
                    .padding(vertical = 12.dp)
                    .size(width = 40.dp, height = 4.dp)
                    .clip(RoundedCornerShape(2.dp))
                    .background(DarkBorder)
            )
        }
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 20.dp)
                .padding(bottom = 40.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(
                        Icons.Default.Schedule,
                        contentDescription = null,
                        tint = PriorityHigh,
                        modifier = Modifier.size(16.dp)
                    )
                    Spacer(modifier = Modifier.width(4.dp))
                    Text(
                        buildString {
                            if (task.dueDate != null) {
                                val dateFormat = java.text.SimpleDateFormat("MMM dd, yyyy", java.util.Locale.getDefault())
                                append(dateFormat.format(java.util.Date(task.dueDate)))
                                if (task.dueTime.isNotEmpty()) append(" • ${task.dueTime}")
                            } else if (task.dueTime.isNotEmpty()) {
                                append("Due ${task.dueTime}")
                            } else {
                                append("No due date")
                            }
                        },
                        color = PriorityHigh,
                        fontSize = 13.sp
                    )
                }
                Row {
                    IconButton(onClick = onEdit) {
                        Icon(Icons.Default.Edit, contentDescription = "Edit", tint = TextSecondary)
                    }
                    IconButton(onClick = onDelete) {
                        Icon(Icons.Default.Delete, contentDescription = "Delete", tint = PriorityHigh)
                    }
                }
            }

            Spacer(modifier = Modifier.height(8.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    task.title,
                    fontSize = 20.sp,
                    fontWeight = FontWeight.Bold,
                    color = TextPrimary,
                    modifier = Modifier.weight(1f)
                )
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    if (task.category != "None") {
                        Box(
                            modifier = Modifier
                                .clip(RoundedCornerShape(20.dp))
                                .background(categoryColor.copy(alpha = 0.2f))
                                .padding(horizontal = 10.dp, vertical = 4.dp)
                        ) {
                            Text(
                                "#${task.category.lowercase()}",
                                color = categoryColor,
                                fontSize = 12.sp
                            )
                        }
                    }
                    if (task.priority != "None") {
                        Icon(
                            Icons.Default.Flag,
                            contentDescription = null,
                            tint = priorityColor,
                            modifier = Modifier.size(20.dp)
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(16.dp))

            if (task.notes.isNotEmpty()) {
                Text(task.notes, color = TextSecondary, fontSize = 14.sp, lineHeight = 20.sp)
            } else {
                Text("No description", color = TextHint, fontSize = 14.sp)
            }
        }
    }
}