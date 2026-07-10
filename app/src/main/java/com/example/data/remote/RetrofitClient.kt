package com.example.data.remote

import retrofit2.Retrofit
import retrofit2.converter.moshi.MoshiConverterFactory
import retrofit2.http.GET
import retrofit2.http.Query

/**
 * Modern Retrofit API Client interface to fetch external video streams.
 */
interface ShortPlayApiService {
    @GET("reels/discover")
    suspend fun getTrendingReels(
        @Query("limit") limit: Int,
        @Query("category") category: String? = null
    ): List<RemoteReelDto>
}

data class RemoteReelDto(
    val id: String,
    val title: String,
    val video_url: String,
    val likes: Int,
    val creator_username: String
)

object RetrofitClient {
    private const val BASE_URL = "https://api.shortplay.com/v1/"

    private val retrofit: Retrofit by lazy {
        Retrofit.Builder()
            .baseUrl(BASE_URL)
            .addConverterFactory(MoshiConverterFactory.create())
            .build()
    }

    val apiService: ShortPlayApiService by lazy {
        retrofit.create(ShortPlayApiService::class.java)
    }
}
