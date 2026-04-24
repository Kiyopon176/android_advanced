package com.example.practice_3_1.data.repository

import com.example.practice_3_1.data.api.MockApiService
import com.example.practice_3_1.data.api.PostApiService
import com.example.practice_3_1.domain.entity.Post
import com.example.practice_3_1.domain.repository.PostRepository
import javax.inject.Inject

class PostRepositoryImpl @Inject constructor(
    private val apiService: PostApiService,
    private val mockApiService: MockApiService
) : PostRepository {
    /**
     * Tries the real API first; falls back to [MockApiService] data if the
     * network is unavailable (ensures tests and offline devices always have data).
     */
    override suspend fun getPosts(): List<Post> = try {
        apiService.fetchPosts().map { Post(it.id, it.title, it.body) }
    } catch (e: Exception) {
        mockApiService.fetchPosts()
    }
}
