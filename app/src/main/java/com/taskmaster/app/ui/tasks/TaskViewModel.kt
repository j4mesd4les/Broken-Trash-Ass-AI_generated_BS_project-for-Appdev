package com.taskmaster.app.ui.tasks

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.taskmaster.app.data.local.TaskRepository
import com.taskmaster.app.data.model.Task
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch
import java.time.Instant
import java.time.ZoneId

enum class TaskFilter { ALL, TODAY, UPCOMING, COMPLETED }

data class TaskUiState(
    val tasks: List<Task> = emptyList(),
    val filter: TaskFilter = TaskFilter.ALL,
    val searchQuery: String = "",
    val selectedTaskIds: Set<Int> = emptySet(),
    val isLoading: Boolean = false,
    val error: String? = null
)

class TaskViewModel(
    private val taskRepository: TaskRepository,
    private val userId: Int
) : ViewModel() {

    private val _uiState = MutableStateFlow(TaskUiState())
    val uiState: StateFlow<TaskUiState> = _uiState

    init {
        loadTasks()
    }

    fun loadTasks() {
        viewModelScope.launch {
            taskRepository.getTasksByUser(userId).collect { tasks ->
                _uiState.value = _uiState.value.copy(tasks = tasks)
            }
        }
    }

    fun setFilter(filter: TaskFilter) {
        _uiState.value = _uiState.value.copy(filter = filter)
    }

    fun setSearchQuery(query: String) {
        _uiState.value = _uiState.value.copy(searchQuery = query)
        if (query.isNotBlank()) {
            viewModelScope.launch {
                taskRepository.searchTasks(userId, query).collect { tasks ->
                    _uiState.value = _uiState.value.copy(tasks = tasks)
                }
            }
        } else {
            loadTasks()
        }
    }

    fun addTask(task: Task) {
        viewModelScope.launch {
            taskRepository.insertTask(task)
        }
    }

    fun updateTask(task: Task) {
        viewModelScope.launch {
            taskRepository.updateTask(task)
        }
    }

    fun deleteTask(task: Task) {
        viewModelScope.launch {
            taskRepository.deleteTask(task)
        }
    }

    fun toggleTaskComplete(task: Task) {
        viewModelScope.launch {
            val recurrenceStr = task.recurrence.trim()
            val isRecurring = recurrenceStr.isNotEmpty() &&
                    recurrenceStr.lowercase() != "none"

            if (!task.isCompleted && isRecurring) {
                // Step 1: Calculate accurate next due date using java.time
                val nextDueDate = getNextDueDate(task.dueDate, recurrenceStr)

                // Step 2: Mark current task as completed
                // (keep it so Analytics can count it!)
                taskRepository.updateTask(task.copy(isCompleted = true))

                // Step 3: Insert new recurring task with next due date
                taskRepository.insertTask(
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
                // Non-recurring — just toggle
                taskRepository.updateTask(task.copy(isCompleted = !task.isCompleted))
            }
        }
    }

    private fun getNextDueDate(currentDueDate: Long?, recurrence: String): Long? {
        if (currentDueDate == null) return null
        val zonedDateTime = Instant.ofEpochMilli(currentDueDate)
            .atZone(ZoneId.systemDefault())
        val nextDate = when (recurrence.trim()) {
            "Daily" -> zonedDateTime.plusDays(1)
            "Weekly" -> zonedDateTime.plusWeeks(1)
            "Monthly" -> zonedDateTime.plusMonths(1)
            else -> return null
        }
        return nextDate.toInstant().toEpochMilli()
    }

    fun toggleTaskSelection(taskId: Int) {
        val current = _uiState.value.selectedTaskIds.toMutableSet()
        if (current.contains(taskId)) current.remove(taskId) else current.add(taskId)
        _uiState.value = _uiState.value.copy(selectedTaskIds = current)
    }

    fun clearSelection() {
        _uiState.value = _uiState.value.copy(selectedTaskIds = emptySet())
    }

    fun deleteSelectedTasks() {
        viewModelScope.launch {
            taskRepository.deleteTasksByIds(_uiState.value.selectedTaskIds.toList())
            clearSelection()
        }
    }

    fun completeSelectedTasks() {
        viewModelScope.launch {
            taskRepository.updateCompletionByIds(
                _uiState.value.selectedTaskIds.toList(), true
            )
            clearSelection()
        }
    }
}