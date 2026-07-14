package com.taskmaster.app.data.local

import android.app.Application

class TaskMasterApplication : Application() {
    val database: TaskMasterDatabase by lazy {
        TaskMasterDatabase.getDatabase(this)
    }
}