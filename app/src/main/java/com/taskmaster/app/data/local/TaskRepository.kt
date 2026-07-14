package com.taskmaster.app.data.local

import com.taskmaster.app.data.model.Task
import kotlinx.coroutines.flow.Flow

class TaskRepository(private val taskDao: TaskDao) {

    fun getTasksByUser(userId: Int): Flow<List<Task>> =
        taskDao.getTasksByUser(userId)

    fun getPendingTasks(userId: Int): Flow<List<Task>> =
        taskDao.getPendingTasks(userId)

    fun getCompletedTasks(userId: Int): Flow<List<Task>> =
        taskDao.getCompletedTasks(userId)

    fun getTasksByDateRange(userId: Int, start: Long, end: Long): Flow<List<Task>> =
        taskDao.getTasksByDateRange(userId, start, end)

    fun searchTasks(userId: Int, query: String): Flow<List<Task>> =
        taskDao.searchTasks(userId, query)

    suspend fun insertTask(task: Task) = taskDao.insertTask(task)

    suspend fun updateTask(task: Task) = taskDao.updateTask(task)

    suspend fun deleteTask(task: Task) = taskDao.deleteTask(task)

    suspend fun deleteTasksByIds(taskIds: List<Int>) =
        taskDao.deleteTasksByIds(taskIds)

    suspend fun updateCompletionByIds(taskIds: List<Int>, completed: Boolean) =
        taskDao.updateCompletionByIds(taskIds, completed)

    suspend fun getTaskById(userId: Int, taskId: Int): Task? =
        taskDao.getTaskById(userId, taskId)
}