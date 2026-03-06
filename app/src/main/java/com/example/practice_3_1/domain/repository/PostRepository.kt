package com.example.practice_3_1.domain.repository

import com.example.practice_3_1.domain.entity.Post

interface PostRepository {
    fun getPosts(): List<Post>
}
