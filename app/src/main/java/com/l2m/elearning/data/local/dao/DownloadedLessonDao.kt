package com.l2m.elearning.data.local.dao

import androidx.room.*
import com.l2m.elearning.data.local.entity.DownloadedLessonEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface DownloadedLessonDao {
    @Query("SELECT * FROM downloaded_lessons ORDER BY downloadedAt DESC")
    fun observeAll(): Flow<List<DownloadedLessonEntity>>

    @Query("SELECT * FROM downloaded_lessons WHERE lessonId = :lessonId LIMIT 1")
    suspend fun find(lessonId: String): DownloadedLessonEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(entity: DownloadedLessonEntity)

    @Query("DELETE FROM downloaded_lessons WHERE lessonId = :lessonId")
    suspend fun delete(lessonId: String)
}
