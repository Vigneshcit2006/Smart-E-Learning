package com.l2m.elearning.data.remote

import com.l2m.elearning.data.remote.dto.RecommendationResponse
import retrofit2.http.GET
import retrofit2.http.Query

/**
 * Lightweight REST layer for content that isn't backed by Firestore, e.g. home-screen banner
 * campaigns and a server-driven recommendation feed. Firestore remains the source of truth for
 * courses, lessons, and user data.
 */
interface ApiService {
    @GET("v1/home/recommendations")
    suspend fun getRecommendations(@Query("userId") userId: String): RecommendationResponse
}
