package com.l2m.elearning.di

import com.l2m.elearning.data.repository.AuthRepositoryImpl
import com.l2m.elearning.data.repository.BookmarkRepositoryImpl
import com.l2m.elearning.data.repository.CertificateRepositoryImpl
import com.l2m.elearning.data.repository.CourseRepositoryImpl
import com.l2m.elearning.data.repository.LessonRepositoryImpl
import com.l2m.elearning.data.repository.NotificationRepositoryImpl
import com.l2m.elearning.data.repository.ProgressRepositoryImpl
import com.l2m.elearning.data.repository.SearchHistoryRepositoryImpl
import com.l2m.elearning.data.repository.UserRepositoryImpl
import com.l2m.elearning.domain.repository.AuthRepository
import com.l2m.elearning.domain.repository.BookmarkRepository
import com.l2m.elearning.domain.repository.CertificateRepository
import com.l2m.elearning.domain.repository.CourseRepository
import com.l2m.elearning.domain.repository.LessonRepository
import com.l2m.elearning.domain.repository.NotificationRepository
import com.l2m.elearning.domain.repository.ProgressRepository
import com.l2m.elearning.domain.repository.SearchHistoryRepository
import com.l2m.elearning.domain.repository.UserRepository
import dagger.Binds
import dagger.Module
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
abstract class RepositoryModule {

    @Binds
    @Singleton
    abstract fun bindAuthRepository(impl: AuthRepositoryImpl): AuthRepository

    @Binds
    @Singleton
    abstract fun bindUserRepository(impl: UserRepositoryImpl): UserRepository

    @Binds
    @Singleton
    abstract fun bindCourseRepository(impl: CourseRepositoryImpl): CourseRepository

    @Binds
    @Singleton
    abstract fun bindLessonRepository(impl: LessonRepositoryImpl): LessonRepository

    @Binds
    @Singleton
    abstract fun bindProgressRepository(impl: ProgressRepositoryImpl): ProgressRepository

    @Binds
    @Singleton
    abstract fun bindBookmarkRepository(impl: BookmarkRepositoryImpl): BookmarkRepository

    @Binds
    @Singleton
    abstract fun bindNotificationRepository(impl: NotificationRepositoryImpl): NotificationRepository

    @Binds
    @Singleton
    abstract fun bindCertificateRepository(impl: CertificateRepositoryImpl): CertificateRepository

    @Binds
    @Singleton
    abstract fun bindSearchHistoryRepository(impl: SearchHistoryRepositoryImpl): SearchHistoryRepository
}
