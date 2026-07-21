package com.l2m.elearning.data.firebase

import com.google.firebase.firestore.FirebaseFirestore
import com.l2m.elearning.data.model.Certificate
import kotlinx.coroutines.tasks.await
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class CertificateFirestoreSource @Inject constructor(
    private val firestore: FirebaseFirestore
) {
    private val certificatesRef get() = firestore.collection(FirestoreCollections.CERTIFICATES)

    suspend fun getForUser(userId: String): List<Certificate> =
        certificatesRef.whereEqualTo("userId", userId).get().await().toObjects(Certificate::class.java)

    suspend fun issueCertificate(certificate: Certificate): Certificate {
        val ref = certificatesRef.document()
        val saved = certificate.copy(id = ref.id)
        ref.set(saved).await()
        return saved
    }
}
