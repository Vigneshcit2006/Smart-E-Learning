package com.l2m.elearning.data.remote.dto

import com.google.gson.annotations.SerializedName

data class BannerDto(
    @SerializedName("id") val id: String,
    @SerializedName("image_url") val imageUrl: String,
    @SerializedName("title") val title: String,
    @SerializedName("action_course_id") val actionCourseId: String?
)

data class RecommendationResponse(
    @SerializedName("banners") val banners: List<BannerDto> = emptyList(),
    @SerializedName("recommended_course_ids") val recommendedCourseIds: List<String> = emptyList()
)
