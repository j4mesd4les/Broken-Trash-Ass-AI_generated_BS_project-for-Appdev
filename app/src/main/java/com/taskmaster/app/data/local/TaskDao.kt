package com.taskmaster.app.data.local

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.Query
import androidx.room.Update
import com.taskmaster.app.data.model.Task
import kotlinx.coroutines.flow.Flow

@Dao
interface TaskDao {

    @Insert
    suspend fun insertTask(task: Task)

    @Update
    suspend fun updateTask(task: Task)

    @Delete
    suspend fun deleteTask(task: Task)

    @Query("SELECT * FROM tasks WHERE userId = :userId ORDER BY dueDate ASC")
    fun getTasksByUser(userId: Int): Flow<List<Task>>

    @Query("SELECT * FROM tasks WHERE userId = :userId AND isCompleted = 0 ORDER BY dueDate ASC")
    fun getPendingTasks(userId: Int): Flow<List<Task>>

    @Query("SELECT * FROM tasks WHERE userId = :userId AND isCompleted = 1 ORDER BY dueDate ASC")
    fun getCompletedTasks(userId: Int): Flow<List<Task>>

    @Query("SELECT * FROM tasks WHERE userId = :userId AND dueDate BETWEEN :start AND :end")
    fun getTasksByDateRange(userId: Int, start: Long, end: Long): Flow<List<Task>>

    @Query("SELECT * FROM tasks WHERE userId = :userId AND title LIKE '%' || :query || '%'")
    fun searchTasks(userId: Int, query: String): Flow<List<Task>>

    @Query("DELETE FROM tasks WHERE id IN (:taskIds)")
    suspend fun deleteTasksByIds(taskIds: List<Int>)

    @Query("UPDATE tasks SET isCompleted = :completed WHERE id IN (:taskIds)")
    suspend fun updateCompletionByIds(taskIds: List<Int>, completed: Boolean)

    @Query("SELECT * FROM tasks WHERE userId = :userId AND id = :taskId LIMIT 1")
    suspend fun getTaskById(userId: Int, taskId: Int): Task?
}