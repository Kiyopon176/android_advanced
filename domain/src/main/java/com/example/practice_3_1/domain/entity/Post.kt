package com.example.practice_3_1.domain.entity

/**
 * Core domain model for a post.
 * Lives in the :domain module — no Android or framework dependencies.
 */
data class Post(
    val id: Int,
    val title: String,
    val body: String
)
