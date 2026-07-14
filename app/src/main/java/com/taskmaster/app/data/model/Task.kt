package com.taskmaster.app.data.model

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "tasks")
data class Task(
    @PrimaryKey(autoGenerate = true)
    val id: Int = 0,
    val userId: Int,
    val title: String,
    val dueDate: Long? = null,
    val dueTime: String = "",
    val priority: String = "None",
    val isCompleted: Boolean = false,
    val recurrence: String = "None",
    val category: String = "None",
    val notes: String = "",
    val createdAt: Long = System.currentTimeMillis()
)