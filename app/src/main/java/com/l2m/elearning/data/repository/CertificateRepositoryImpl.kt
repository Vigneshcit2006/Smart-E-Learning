package com.l2m.elearning.data.repository

import com.l2m.elearning.data.firebase.CertificateFirestoreSource
import com.l2m.elearning.data.model.Certificate
import com.l2m.elearning.domain.repository.CertificateRepository
import com.l2m.elearning.utils.Resource
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class CertificateRepositoryImpl @Inject constructor(
    private val certificateFirestoreSource: CertificateFirestoreSource
) : CertificateRepository {

    override suspend fun getForUser(userId: String): Resource<List<Certificate>> = try {
        Resource.Success(certificateFirestoreSource.getForUser(userId))
    } catch (e: Exception) {
        Resource.Error(e.message ?: "Failed to load certificates", e)
    }

    override suspend fun issueCertificate(
        userId: String,
        userName: String,
        courseId: String,
        courseTitle: String,
        instructorName: String
    ): Resource<Certificate> = try {
        val certificate = Certificate(
            userId = userId,
            userName = userName,
            courseId = courseId,
            courseTitle = courseTitle,
            instructorName = instructorName,
            issuedAt = System.currentTimeMillis()
        )
        Resource.Success(certificateFirestoreSource.issueCertificate(certificate))
    } catch (e: Exception) {
        Resource.Error(e.message ?: "Failed to issue certificate", e)
    }
}
