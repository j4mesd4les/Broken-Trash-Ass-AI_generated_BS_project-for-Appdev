package com.taskmaster.app.data.local

import com.taskmaster.app.data.model.User

class UserRepository(private val userDao: UserDao) {

    suspend fun register(username: String, password: String, fullName: String): Boolean {
        val existing = userDao.getUserByUsername(username)
        if (existing != null) return false
        userDao.insertUser(User(username = username, password = password, fullName = fullName))
        return true
    }

    suspend fun login(username: String, password: String): User? {
        return userDao.login(username, password)
    }
}