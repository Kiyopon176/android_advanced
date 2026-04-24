package com.example.practice_3_1.data.api

import retrofit2.http.GET

/**
 * Retrofit interface targeting JSONPlaceholder.
 * Chucker intercepts every call made through the underlying OkHttpClient.
 */
interface PostApiService {
    @GET("posts")
    suspend fun fetchPosts(): List<PostDto>
}
