package com.taskmaster.app.data.local

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import com.taskmaster.app.data.model.Task
import com.taskmaster.app.data.model.User

@Database(
    entities = [User::class, Task::class],
    version = 1,
    exportSchema = false
)
abstract class TaskMasterDatabase : RoomDatabase() {

    abstract fun userDao(): UserDao
    abstract fun taskDao(): TaskDao

    companion object {
        @Volatile
        private var INSTANCE: TaskMasterDatabase? = null

        fun getDatabase(context: Context): TaskMasterDatabase {
            return INSTANCE ?: synchronized(this) {
                val instance = Room.databaseBuilder(
                    context.applicationContext,
                    TaskMasterDatabase::class.java,
                    "taskmaster_database"
                ).build()
                INSTANCE = instance
                instance
            }
        }
    }
}