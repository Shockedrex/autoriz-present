package com.example.myapplication

import android.content.Context
import kotlinx.serialization.Serializable
import kotlinx.serialization.encodeToString
import kotlinx.serialization.json.Json
import java.io.File

@Serializable
data class User(
    val email: String,
    val name: String,
    val bio: String
)

@Serializable
data class UserData(
    val user: User,
    val password: String
)

@Serializable
data class AuthDatabase(
    val users: MutableMap<String, UserData> = mutableMapOf(),
    var currentUserId: String? = null
)

class AuthManager(context: Context) {
    private val file = File(context.filesDir, "auth_database.json")
    private val json = Json { 
        prettyPrint = true
        ignoreUnknownKeys = true
    }
    private var database: AuthDatabase = loadDatabase()

    private fun loadDatabase(): AuthDatabase {
        return try {
            if (file.exists()) {
                val content = file.readText()
                json.decodeFromString<AuthDatabase>(content)
            } else {
                AuthDatabase()
            }
        } catch (e: Exception) {
            AuthDatabase()
        }
    }

    private fun saveDatabase() {
        try {
            val content = json.encodeToString(database)
            file.writeText(content)
        } catch (e: Exception) {
            e.printStackTrace()
        }
    }

    fun register(email: String, password: String): Boolean {
        if (database.users.containsKey(email)) {
            return false
        }
        val newUser = User(email, "User", "")
        database.users[email] = UserData(newUser, password)
        saveDatabase()
        return true
    }

    fun login(email: String, password: String): Boolean {
        val userData = database.users[email]
        return userData != null && userData.password == password
    }

    fun saveCurrentUser(email: String) {
        database.currentUserId = email
        saveDatabase()
    }

    fun getCurrentUser(): User? {
        val email = database.currentUserId
        return database.users[email]?.user
    }

    fun logout() {
        database.currentUserId = null
        saveDatabase()
    }

    fun isUserLoggedIn(): Boolean {
        return database.currentUserId != null
    }

    fun updateUserProfile(email: String, name: String, bio: String) {
        val userData = database.users[email]
        if (userData != null) {
            val updatedUser = userData.user.copy(name = name, bio = bio)
            database.users[email] = userData.copy(user = updatedUser)
            saveDatabase()
        }
    }
}
