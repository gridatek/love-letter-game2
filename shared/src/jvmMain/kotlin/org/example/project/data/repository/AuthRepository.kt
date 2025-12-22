package org.example.project.data.repository

import io.github.jan.supabase.auth.auth
import io.github.jan.supabase.auth.providers.builtin.Email
import io.github.jan.supabase.postgrest.from
import org.example.project.data.remote.SupabaseClientProvider
import org.example.project.data.remote.dto.ProfileDto

class AuthRepository {

    private val client = SupabaseClientProvider.client

    suspend fun signUp(email: String, password: String, username: String): Result<String> {
        return try {
            client.auth.signUpWith(Email) {
                this.email = email
                this.password = password
            }

            val session = client.auth.currentSessionOrNull()
            val userId = session?.user?.id
                ?: return Result.failure(Exception("User ID not found"))

            val profile = ProfileDto(
                id = userId,
                username = username
            )

            client.from("profiles").insert(profile)

            Result.success(userId)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    suspend fun signIn(email: String, password: String): Result<String> {
        return try {
            client.auth.signInWith(Email) {
                this.email = email
                this.password = password
            }

            val session = client.auth.currentSessionOrNull()
            val userId = session?.user?.id
                ?: return Result.failure(Exception("User ID not found"))

            Result.success(userId)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    suspend fun signOut(): Result<Unit> {
        return try {
            client.auth.signOut()
            Result.success(Unit)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    suspend fun getCurrentUserId(): String? {
        return try {
            client.auth.currentUserOrNull()?.id
        } catch (e: Exception) {
            null
        }
    }

    suspend fun getProfile(userId: String): Result<ProfileDto> {
        return try {
            val profile = client.from("profiles")
                .select {
                    filter {
                        eq("id", userId)
                    }
                }
                .decodeSingle<ProfileDto>()

            Result.success(profile)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }
}
