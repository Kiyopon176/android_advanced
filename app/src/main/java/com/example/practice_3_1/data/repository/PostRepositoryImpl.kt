package com.example.practice_3_1.data.repository

import com.example.practice_3_1.data.api.MockApiService
import com.example.practice_3_1.domain.entity.Post
import com.example.practice_3_1.domain.repository.PostRepository
import javax.inject.Inject

class PostRepositoryImpl @Inject constructor(
    private val mockApiService: MockApiService
) : PostRepository {
    override fun getPosts(): List<Post> = mockApiService.fetchPosts()
}
