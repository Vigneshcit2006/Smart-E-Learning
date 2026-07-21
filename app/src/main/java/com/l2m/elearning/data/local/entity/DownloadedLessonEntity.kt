package com.l2m.elearning.data.local.entity

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "downloaded_lessons")
data class DownloadedLessonEntity(
    @PrimaryKey val lessonId: String,
    val courseId: String,
    val title: String,
    val localFilePath: String,
    val fileSizeBytes: Long,
    val downloadedAt: Long
)
