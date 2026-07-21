package com.l2m.elearning.domain.repository

import android.net.Uri
import com.l2m.elearning.data.model.User
import com.l2m.elearning.utils.Resource

interface UserRepository {
    suspend fun getUser(uid: String): Resource<User>
    suspend fun updateProfile(uid: String, name: String, phone: String, institution: String): Resource<Unit>
    suspend fun updateProfileImage(uid: String, imageUri: Uri): Resource<String>
    suspend fun updateFcmToken(uid: String, token: String)
}
