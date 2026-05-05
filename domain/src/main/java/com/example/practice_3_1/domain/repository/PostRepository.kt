package com.example.practice_3_1.domain.repository

import com.example.practice_3_1.domain.entity.Post

/**
 * Repository contract defined in the domain layer.
 * The data layer (:app) provides the implementation — the domain layer
 * never depends on data-layer details (Retrofit, Room, etc.).
 */
interface PostRepository {
    suspend fun getPosts(): List<Post>
}
