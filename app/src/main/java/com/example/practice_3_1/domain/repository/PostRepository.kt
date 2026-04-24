package com.example.practice_3_1.domain.repository

import com.example.practice_3_1.domain.entity.Post

interface PostRepository {
    suspend fun getPosts(): List<Post>
}
