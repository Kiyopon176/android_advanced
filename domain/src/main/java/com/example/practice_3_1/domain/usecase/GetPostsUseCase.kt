package com.example.practice_3_1.domain.usecase

import com.example.practice_3_1.domain.entity.Post
import com.example.practice_3_1.domain.repository.PostRepository
import javax.inject.Inject

/**
 * Single-responsibility use-case: fetch the list of posts.
 *
 * Operator `invoke` lets callers write `useCase()` instead of `useCase.execute()`.
 */
class GetPostsUseCase @Inject constructor(
    private val repository: PostRepository
) {
    suspend operator fun invoke(): List<Post> = repository.getPosts()
}
