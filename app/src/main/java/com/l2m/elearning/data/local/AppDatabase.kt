package com.l2m.elearning.data.local

import androidx.room.Database
import androidx.room.RoomDatabase
import com.l2m.elearning.data.local.dao.BookmarkDao
import com.l2m.elearning.data.local.dao.CourseDao
import com.l2m.elearning.data.local.dao.DownloadedLessonDao
import com.l2m.elearning.data.local.dao.OfflineProgressDao
import com.l2m.elearning.data.local.dao.RecentSearchDao
import com.l2m.elearning.data.local.entity.BookmarkEntity
import com.l2m.elearning.data.local.entity.CourseEntity
import com.l2m.elearning.data.local.entity.DownloadedLessonEntity
import com.l2m.elearning.data.local.entity.OfflineProgressEntity
import com.l2m.elearning.data.local.entity.RecentSearchEntity

@Database(
    entities = [
        CourseEntity::class,
        BookmarkEntity::class,
        RecentSearchEntity::class,
        DownloadedLessonEntity::class,
        OfflineProgressEntity::class
    ],
    version = 1,
    exportSchema = true
)
abstract class AppDatabase : RoomDatabase() {
    abstract fun courseDao(): CourseDao
    abstract fun bookmarkDao(): BookmarkDao
    abstract fun recentSearchDao(): RecentSearchDao
    abstract fun downloadedLessonDao(): DownloadedLessonDao
    abstract fun offlineProgressDao(): OfflineProgressDao

    companion object {
        const val DATABASE_NAME = "elearning.db"
    }
}
