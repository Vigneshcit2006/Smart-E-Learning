package com.l2m.elearning.data.local.entity

import androidx.room.Entity
import androidx.room.PrimaryKey

/** Progress updates recorded while offline, queued for later sync to Firestore. */
@Entity(tableName = "offline_progress")
data class OfflineProgressEntity(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val userId: String,
    val courseId: String,
    val lessonId: String,
    val lastPositionMs: Long,
    val isCompleted: Boolean,
    val recordedAt: Long,
    val synced: Boolean = false
)
