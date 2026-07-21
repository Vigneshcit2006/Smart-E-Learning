package com.l2m.elearning.domain.repository

import com.l2m.elearning.data.model.User
import com.l2m.elearning.utils.Resource

interface AuthRepository {
    val isLoggedIn: Boolean
    val currentUserId: String?

    suspend fun register(name: String, email: String, password: String): Resource<User>
    suspend fun login(email: String, password: String): Resource<User>
    suspend fun sendPasswordReset(email: String): Resource<Unit>
    suspend fun resendVerificationEmail(): Resource<Unit>
    suspend fun isEmailVerified(): Boolean
    fun logout()
}
