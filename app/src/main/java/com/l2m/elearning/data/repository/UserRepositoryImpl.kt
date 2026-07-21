package com.l2m.elearning.data.repository

import android.net.Uri
import com.l2m.elearning.data.local.LocalImageStore
import com.l2m.elearning.data.firebase.UserFirestoreSource
import com.l2m.elearning.data.model.User
import com.l2m.elearning.domain.repository.UserRepository
import com.l2m.elearning.utils.Resource
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class UserRepositoryImpl @Inject constructor(
    private val userFirestoreSource: UserFirestoreSource,
    private val localImageStore: LocalImageStore
) : UserRepository {

    override suspend fun getUser(uid: String): Resource<User> = try {
        val user = userFirestoreSource.getUser(uid)
        if (user != null) Resource.Success(user) else Resource.Error("User not found")
    } catch (e: Exception) {
        Resource.Error(e.message ?: "Failed to load profile", e)
    }

    override suspend fun updateProfile(uid: String, name: String, phone: String, institution: String): Resource<Unit> = try {
        userFirestoreSource.updateUser(uid, mapOf("name" to name, "phone" to phone, "institution" to institution))
        Resource.Success(Unit)
    } catch (e: Exception) {
        Resource.Error(e.message ?: "Failed to update profile", e)
    }

    override suspend fun updateProfileImage(uid: String, imageUri: Uri): Resource<String> = try {
        val localPath = localImageStore.saveProfileImage(uid, imageUri)
        userFirestoreSource.updateUser(uid, mapOf("profileImageUrl" to localPath))
        Resource.Success(localPath)
    } catch (e: Exception) {
        Resource.Error(e.message ?: "Failed to save image", e)
    }

    override suspend fun updateFcmToken(uid: String, token: String) {
        runCatching { userFirestoreSource.updateFcmToken(uid, token) }
    }
}
