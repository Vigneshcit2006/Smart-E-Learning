package com.l2m.elearning.data.local

import android.content.Context
import android.net.Uri
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.io.File
import javax.inject.Inject
import javax.inject.Singleton

/**
 * Saves picked profile images into the app's private internal storage instead of a cloud bucket.
 * Firebase Storage requires the Blaze billing plan, so this keeps profile photo uploads free and
 * fully functional (device-local only — it won't be visible to other users, e.g. in review avatars).
 */
@Singleton
class LocalImageStore @Inject constructor(
    @ApplicationContext private val context: Context
) {
    suspend fun saveProfileImage(uid: String, sourceUri: Uri): String = withContext(Dispatchers.IO) {
        val dir = File(context.filesDir, "profile_images").apply { mkdirs() }
        val destFile = File(dir, "$uid.jpg")

        context.contentResolver.openInputStream(sourceUri)?.use { input ->
            destFile.outputStream().use { output -> input.copyTo(output) }
        } ?: throw IllegalStateException("Could not read the selected image")

        Uri.fromFile(destFile).toString()
    }
}
