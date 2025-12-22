package org.example.project.data.repository

import org.example.project.data.remote.dto.ProfileDto
import java.util.UUID

/**
 * Local-only authentication for testing without Supabase
 */
class LocalAuthRepository private constructor() {

    private val users = mutableMapOf<String, Pair<String, ProfileDto>>() // email -> (password, profile)
    private var currentUserId: String? = null

    companion object {
        @Volatile
        private var instance: LocalAuthRepository? = null

        fun getInstance(): LocalAuthRepository =
            instance ?: synchronized(this) {
                instance ?: LocalAuthRepository().also { instance = it }
            }
    }

    suspend fun signUp(email: String, password: String, username: String): Result<String> {
        return try {
            if (users.containsKey(email)) {
                return Result.failure(Exception("User already exists"))
            }

            val userId = UUID.randomUUID().toString()
            val profile = ProfileDto(
                id = userId,
                username = username
            )

            users[email] = password to profile
            currentUserId = userId

            Result.success(userId)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    suspend fun signIn(email: String, password: String): Result<String> {
        return try {
            val userInfo = users[email]
                ?: return Result.failure(Exception("User not found"))

            if (userInfo.first != password) {
                return Result.failure(Exception("Invalid password"))
            }

            currentUserId = userInfo.second.id
            Result.success(userInfo.second.id)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    suspend fun signOut(): Result<Unit> {
        currentUserId = null
        return Result.success(Unit)
    }

    suspend fun getCurrentUserId(): String? {
        return currentUserId
    }

    suspend fun getProfile(userId: String): Result<ProfileDto> {
        return try {
            val profile = users.values.find { it.second.id == userId }?.second
                ?: return Result.failure(Exception("Profile not found"))

            Result.success(profile)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }
}
