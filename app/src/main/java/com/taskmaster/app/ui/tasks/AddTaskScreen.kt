package com.taskmaster.app.ui.tasks

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.taskmaster.app.data.local.TaskMasterApplication
import com.taskmaster.app.data.local.TaskRepository
import com.taskmaster.app.data.model.Task
import com.taskmaster.app.ui.theme.*
import java.text.SimpleDateFormat
import kotlinx.coroutines.launch
import java.util.*

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AddTaskScreen(
    userId: Int,
    task: Task? = null,
    onBack: () -> Unit,
    onSaved: () -> Unit
) {
    val context = LocalContext.current
    val app = context.applicationContext as TaskMasterApplication
    val repository = remember { TaskRepository(app.database.taskDao()) }
    val scope = rememberCoroutineScope()

    var title by remember { mutableStateOf(task?.title ?: "") }
    var titleError by remember { mutableStateOf(false) }
    var selectedDate by remember { mutableStateOf(task?.dueDate) }
    var dueTime by remember { mutableStateOf(task?.dueTime ?: "") }
    var priority by remember { mutableStateOf(task?.priority ?: "None") }
    var recurrence by remember { mutableStateOf(task?.recurrence ?: "None") }
    var category by remember { mutableStateOf(task?.category ?: "None") }
    var notes by remember { mutableStateOf(task?.notes ?: "") }

    var showDatePicker by remember { mutableStateOf(false) }
    var showTimePicker by remember { mutableStateOf(false) }
    var showPriorityDropdown by remember { mutableStateOf(false) }
    var showRecurrenceDropdown by remember { mutableStateOf(false) }
    var showCategoryDropdown by remember { mutableStateOf(false) }

    val datePickerState = rememberDatePickerState(
        initialSelectedDateMillis = selectedDate ?: System.currentTimeMillis()
    )
    val timePickerState = rememberTimePickerState(
        initialHour = 8, initialMinute = 0, is24Hour = false
    )

    if (showDatePicker) {
        DatePickerDialog(
            onDismissRequest = { showDatePicker = false },
            confirmButton = {
                TextButton(onClick = {
                    selectedDate = datePickerState.selectedDateMillis
                    showDatePicker = false
                }) { Text("OK", color = Purple) }
            },
            dismissButton = {
                TextButton(onClick = { showDatePicker = false }) {
                    Text("Cancel", color = TextSecondary)
                }
            },
            colors = DatePickerDefaults.colors(
                containerColor = DarkSurface
            )
        ) {
            DatePicker(
                state = datePickerState,
                colors = DatePickerDefaults.colors(
                    containerColor = DarkSurface,
                    titleContentColor = TextPrimary,
                    headlineContentColor = TextPrimary,
                    weekdayContentColor = TextSecondary,
                    subheadContentColor = TextSecondary,
                    dayContentColor = TextPrimary,
                    selectedDayContainerColor = Purple,
                    todayDateBorderColor = Purple
                )
            )
        }
    }

    if (showTimePicker) {
        Dialog(onDismissRequest = { showTimePicker = false }) {
            Column(
                modifier = Modifier
                    .clip(RoundedCornerShape(16.dp))
                    .background(DarkSurface)
                    .padding(24.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Text("Select Time", color = TextPrimary, fontWeight = FontWeight.Bold, fontSize = 16.sp)
                Spacer(modifier = Modifier.height(16.dp))
                TimePicker(
                    state = timePickerState,
                    colors = TimePickerDefaults.colors(
                        containerColor = DarkCard,
                        clockDialColor = DarkCard,
                        selectorColor = Purple,
                        timeSelectorSelectedContainerColor = Purple,
                        timeSelectorUnselectedContainerColor = DarkCard,
                        timeSelectorSelectedContentColor = TextPrimary,
                        timeSelectorUnselectedContentColor = TextSecondary
                    )
                )
                Spacer(modifier = Modifier.height(16.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.End
                ) {
                    TextButton(onClick = { showTimePicker = false }) {
                        Text("Cancel", color = TextSecondary)
                    }
                    TextButton(onClick = {
                        val hour = timePickerState.hour
                        val minute = timePickerState.minute
                        val amPm = if (hour < 12) "AM" else "PM"
                        val displayHour = if (hour == 0) 12 else if (hour > 12) hour - 12 else hour
                        dueTime = "${displayHour}:${minute.toString().padStart(2, '0')} $amPm"
                        showTimePicker = false
                    }) {
                        Text("OK", color = Purple)
                    }
                }
            }
        }
    }

    Dialog(
        onDismissRequest = onBack,
        properties = DialogProperties(usePlatformDefaultWidth = false)
    ) {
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
                    .padding(horizontal = 16.dp, vertical = 12.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                IconButton(onClick = onBack) {
                    Icon(Icons.Default.ArrowBack, contentDescription = "Back", tint = TextPrimary)
                }
                Text(
                    if (task == null) "New Task" else "Edit Task",
                    fontSize = 18.sp,
                    fontWeight = FontWeight.Bold,
                    color = TextPrimary
                )
                TextButton(onClick = {
                    if (title.isBlank()) {
                        titleError = true
                        return@TextButton
                    }
                    val newTask = Task(
                        id = task?.id ?: 0,
                        userId = userId,
                        title = title.trim(),
                        dueDate = selectedDate,
                        dueTime = dueTime,
                        priority = priority,
                        recurrence = recurrence,
                        category = category,
                        notes = notes,
                        isCompleted = task?.isCompleted ?: false
                    )
                    scope.launch {
                        if (task == null) repository.insertTask(newTask)
                        else repository.updateTask(newTask)
                        onSaved()
                    }
                }) {
                    Text("Save", color = Purple, fontSize = 16.sp, fontWeight = FontWeight.Bold)
                }
            }

            HorizontalDivider(color = DarkBorder)

            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .verticalScroll(rememberScrollState())
                    .padding(horizontal = 20.dp, vertical = 16.dp),
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                // Task Title
                Column {
                    Text("Task title *", color = TextSecondary, fontSize = 13.sp)
                    Spacer(modifier = Modifier.height(6.dp))
                    OutlinedTextField(
                        value = title,
                        onValueChange = { title = it; titleError = false },
                        placeholder = { Text("e.g. Kotlin figma", color = TextHint) },
                        modifier = Modifier.fillMaxWidth(),
                        singleLine = true,
                        isError = titleError,
                        shape = RoundedCornerShape(10.dp),
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedBorderColor = Purple,
                            unfocusedBorderColor = DarkBorder,
                            focusedTextColor = TextPrimary,
                            unfocusedTextColor = TextPrimary,
                            cursorColor = Purple,
                            focusedContainerColor = DarkCard,
                            unfocusedContainerColor = DarkCard,
                            errorBorderColor = PriorityHigh
                        )
                    )
                    if (titleError) {
                        Text("Title cannot be empty", color = PriorityHigh, fontSize = 12.sp)
                    }
                }

                // Due Date
                Column {
                    Text("Due date", color = TextSecondary, fontSize = 13.sp)
                    Spacer(modifier = Modifier.height(6.dp))
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(10.dp))
                            .background(DarkCard)
                            .border(1.dp, DarkBorder, RoundedCornerShape(10.dp))
                            .clickable { showDatePicker = true }
                            .padding(16.dp)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                if (selectedDate != null)
                                    SimpleDateFormat("MM/dd/yyyy", Locale.getDefault())
                                        .format(Date(selectedDate!!))
                                else "mm/dd/yyyy",
                                color = if (selectedDate != null) TextPrimary else TextHint
                            )
                            Icon(
                                Icons.Default.CalendarMonth,
                                contentDescription = null,
                                tint = TextSecondary,
                                modifier = Modifier.size(20.dp)
                            )
                        }
                    }
                }

                // Due Time
                Column {
                    Text("Due time", color = TextSecondary, fontSize = 13.sp)
                    Spacer(modifier = Modifier.height(6.dp))
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(10.dp))
                            .background(DarkCard)
                            .border(1.dp, DarkBorder, RoundedCornerShape(10.dp))
                            .clickable { showTimePicker = true }
                            .padding(16.dp)
                    ) {
                        Text(
                            if (dueTime.isNotEmpty()) dueTime else "Select time",
                            color = if (dueTime.isNotEmpty()) TextPrimary else TextHint
                        )
                    }
                }

                // Priority Dropdown
                Column {
                    Text("Priority", color = TextSecondary, fontSize = 13.sp)
                    Spacer(modifier = Modifier.height(6.dp))
                    Box {
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(10.dp))
                                .background(DarkCard)
                                .border(1.dp, DarkBorder, RoundedCornerShape(10.dp))
                                .clickable { showPriorityDropdown = true }
                                .padding(16.dp)
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Text(priority, color = TextPrimary)
                                Icon(
                                    Icons.Default.ArrowDropDown,
                                    contentDescription = null,
                                    tint = TextSecondary
                                )
                            }
                        }
                        DropdownMenu(
                            expanded = showPriorityDropdown,
                            onDismissRequest = { showPriorityDropdown = false },
                            modifier = Modifier.background(DarkCard)
                        ) {
                            listOf("None", "Low", "Medium", "High").forEach { option ->
                                DropdownMenuItem(
                                    text = { Text(option, color = TextPrimary) },
                                    onClick = { priority = option; showPriorityDropdown = false }
                                )
                            }
                        }
                    }
                }

                // Recurrence Dropdown
                Column {
                    Text("Recurrence", color = TextSecondary, fontSize = 13.sp)
                    Spacer(modifier = Modifier.height(6.dp))
                    Box {
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(10.dp))
                                .background(DarkCard)
                                .border(1.dp, DarkBorder, RoundedCornerShape(10.dp))
                                .clickable { showRecurrenceDropdown = true }
                                .padding(16.dp)
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Text(recurrence, color = TextPrimary)
                                Icon(
                                    Icons.Default.ArrowDropDown,
                                    contentDescription = null,
                                    tint = TextSecondary
                                )
                            }
                        }
                        DropdownMenu(
                            expanded = showRecurrenceDropdown,
                            onDismissRequest = { showRecurrenceDropdown = false },
                            modifier = Modifier.background(DarkCard)
                        ) {
                            listOf("None", "Daily", "Weekly", "Monthly").forEach { option ->
                                DropdownMenuItem(
                                    text = { Text(option, color = TextPrimary) },
                                    onClick = { recurrence = option; showRecurrenceDropdown = false }
                                )
                            }
                        }
                    }
                }

                // Category Dropdown
                Column {
                    Text("List / Category", color = TextSecondary, fontSize = 13.sp)
                    Spacer(modifier = Modifier.height(6.dp))
                    Box {
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(10.dp))
                                .background(DarkCard)
                                .border(1.dp, DarkBorder, RoundedCornerShape(10.dp))
                                .clickable { showCategoryDropdown = true }
                                .padding(16.dp)
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Text(category, color = TextPrimary)
                                Icon(
                                    Icons.Default.ArrowDropDown,
                                    contentDescription = null,
                                    tint = TextSecondary
                                )
                            }
                        }
                        DropdownMenu(
                            expanded = showCategoryDropdown,
                            onDismissRequest = { showCategoryDropdown = false },
                            modifier = Modifier.background(DarkCard)
                        ) {
                            listOf("None", "School", "Health", "Work", "Personal", "Habit", "Exam").forEach { option ->
                                DropdownMenuItem(
                                    text = { Text(option, color = TextPrimary) },
                                    onClick = { category = option; showCategoryDropdown = false }
                                )
                            }
                        }
                    }
                }

                // Notes
                Column {
                    Text("Notes (optional)", color = TextSecondary, fontSize = 13.sp)
                    Spacer(modifier = Modifier.height(6.dp))
                    OutlinedTextField(
                        value = notes,
                        onValueChange = { notes = it },
                        placeholder = { Text("None", color = TextHint) },
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(120.dp),
                        shape = RoundedCornerShape(10.dp),
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedBorderColor = Purple,
                            unfocusedBorderColor = DarkBorder,
                            focusedTextColor = TextPrimary,
                            unfocusedTextColor = TextPrimary,
                            cursorColor = Purple,
                            focusedContainerColor = DarkCard,
                            unfocusedContainerColor = DarkCard
                        )
                    )
                }

                Spacer(modifier = Modifier.height(40.dp))
            }
        }
    }
}