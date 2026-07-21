package com.l2m.elearning.di

import android.content.Context
import androidx.room.Room
import com.l2m.elearning.data.local.AppDatabase
import com.l2m.elearning.data.local.dao.BookmarkDao
import com.l2m.elearning.data.local.dao.CourseDao
import com.l2m.elearning.data.local.dao.DownloadedLessonDao
import com.l2m.elearning.data.local.dao.OfflineProgressDao
import com.l2m.elearning.data.local.dao.RecentSearchDao
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.android.qualifiers.ApplicationContext
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
object DatabaseModule {

    @Provides
    @Singleton
    fun provideAppDatabase(@ApplicationContext context: Context): AppDatabase =
        Room.databaseBuilder(context, AppDatabase::class.java, AppDatabase.DATABASE_NAME)
            .fallbackToDestructiveMigration()
            .build()

    @Provides
    fun provideCourseDao(db: AppDatabase): CourseDao = db.courseDao()

    @Provides
    fun provideBookmarkDao(db: AppDatabase): BookmarkDao = db.bookmarkDao()

    @Provides
    fun provideRecentSearchDao(db: AppDatabase): RecentSearchDao = db.recentSearchDao()

    @Provides
    fun provideDownloadedLessonDao(db: AppDatabase): DownloadedLessonDao = db.downloadedLessonDao()

    @Provides
    fun provideOfflineProgressDao(db: AppDatabase): OfflineProgressDao = db.offlineProgressDao()
}
