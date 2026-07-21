package com.l2m.elearning.data.model

import com.google.firebase.firestore.PropertyName

data class User(
    val uid: String = "",
    val name: String = "",
    val email: String = "",
    val phone: String = "",
    val institution: String = "",
    val profileImageUrl: String = "",
    // @get:/@set:PropertyName keeps Firestore reading/writing the literal "isEmailVerified" field
    // name; without it, Firestore derives "emailVerified" from the compiled isEmailVerified()
    // getter (stripping the leading "is"), and the two names never match.
    @get:PropertyName("isEmailVerified") @set:PropertyName("isEmailVerified")
    var isEmailVerified: Boolean = false,
    val enrolledCourseIds: List<String> = emptyList(),
    val certificateIds: List<String> = emptyList(),
    val fcmToken: String = "",
    val createdAt: Long = 0L
) {
    fun toMap(): Map<String, Any?> = mapOf(
        "uid" to uid,
        "name" to name,
        "email" to email,
        "phone" to phone,
        "institution" to institution,
        "profileImageUrl" to profileImageUrl,
        "isEmailVerified" to isEmailVerified,
        "enrolledCourseIds" to enrolledCourseIds,
        "certificateIds" to certificateIds,
        "fcmToken" to fcmToken,
        "createdAt" to createdAt
    )
}
