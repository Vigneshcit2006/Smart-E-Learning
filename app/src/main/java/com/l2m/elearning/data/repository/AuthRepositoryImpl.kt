package com.l2m.elearning.data.repository

import com.l2m.elearning.data.firebase.FirebaseAuthSource
import com.l2m.elearning.data.firebase.UserFirestoreSource
import com.l2m.elearning.data.model.User
import com.l2m.elearning.domain.repository.AuthRepository
import com.l2m.elearning.utils.Resource
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class AuthRepositoryImpl @Inject constructor(
    private val authSource: FirebaseAuthSource,
    private val userFirestoreSource: UserFirestoreSource
) : AuthRepository {

    override val isLoggedIn: Boolean get() = authSource.isLoggedIn
    override val currentUserId: String? get() = authSource.currentUserId

    override suspend fun register(name: String, email: String, password: String): Resource<User> = try {
        val firebaseUser = authSource.register(email, password)
        authSource.sendEmailVerification()
        val user = User(
            uid = firebaseUser.uid,
            name = name,
            email = email,
            createdAt = System.currentTimeMillis()
        )
        userFirestoreSource.createUser(user)
        Resource.Success(user)
    } catch (e: Exception) {
        Resource.Error(e.message ?: "Registration failed", e)
    }

    override suspend fun login(email: String, password: String): Resource<User> = try {
        val firebaseUser = authSource.login(email, password)
        val user = userFirestoreSource.getUser(firebaseUser.uid)
            ?: User(uid = firebaseUser.uid, name = firebaseUser.displayName ?: "", email = email)
        Resource.Success(user.copy(isEmailVerified = firebaseUser.isEmailVerified))
    } catch (e: Exception) {
        Resource.Error(e.message ?: "Login failed", e)
    }

    override suspend fun sendPasswordReset(email: String): Resource<Unit> = try {
        authSource.sendPasswordResetEmail(email)
        Resource.Success(Unit)
    } catch (e: Exception) {
        Resource.Error(e.message ?: "Could not send reset email", e)
    }

    override suspend fun resendVerificationEmail(): Resource<Unit> = try {
        authSource.sendEmailVerification()
        Resource.Success(Unit)
    } catch (e: Exception) {
        Resource.Error(e.message ?: "Could not resend verification email", e)
    }

    override suspend fun isEmailVerified(): Boolean {
        authSource.reloadUser()
        return authSource.currentUser?.isEmailVerified ?: false
    }

    override fun logout() = authSource.logout()
}
