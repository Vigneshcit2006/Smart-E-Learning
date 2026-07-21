package com.l2m.elearning.data.model

data class Certificate(
    val id: String = "",
    val userId: String = "",
    val courseId: String = "",
    val courseTitle: String = "",
    val userName: String = "",
    val instructorName: String = "",
    val issuedAt: Long = 0L,
    val certificateUrl: String = ""
)
