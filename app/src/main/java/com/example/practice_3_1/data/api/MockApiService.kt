package com.example.practice_3_1.data.api

import com.example.practice_3_1.domain.entity.Post

/**
 * Simulates a remote API. Instantiated exclusively by Dagger via @Provides in NetworkModule.
 */
class MockApiService {
    fun fetchPosts(): List<Post> = listOf(
        Post(1, "Clean Architecture", "Separation of concerns across domain, data, and UI layers."),
        Post(2, "Dagger 2", "Compile-time dependency injection without reflection overhead."),
        Post(3, "SOLID Principles", "Five design principles for maintainable, scalable software.")
    )
}
