package com.l2m.elearning.data.local.dao

import androidx.room.*
import com.l2m.elearning.data.local.entity.CourseEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface CourseDao {
    @Query("SELECT * FROM cached_courses ORDER BY updatedAt DESC")
    fun observeAll(): Flow<List<CourseEntity>>

    @Query("SELECT * FROM cached_courses WHERE id = :courseId")
    suspend fun getById(courseId: String): CourseEntity?

    @Query("SELECT * FROM cached_courses WHERE categoryId = :categoryId")
    fun observeByCategory(categoryId: String): Flow<List<CourseEntity>>

    @Query("SELECT * FROM cached_courses WHERE title LIKE '%' || :query || '%' OR instructorName LIKE '%' || :query || '%'")
    suspend fun search(query: String): List<CourseEntity>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertAll(courses: List<CourseEntity>)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsert(course: CourseEntity)

    @Query("DELETE FROM cached_courses")
    suspend fun clearAll()
}
