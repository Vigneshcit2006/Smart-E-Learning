package com.l2m.elearning.domain.repository

import com.l2m.elearning.data.model.Certificate
import com.l2m.elearning.utils.Resource

interface CertificateRepository {
    suspend fun getForUser(userId: String): Resource<List<Certificate>>
    suspend fun issueCertificate(
        userId: String,
        userName: String,
        courseId: String,
        courseTitle: String,
        instructorName: String
    ): Resource<Certificate>
}
