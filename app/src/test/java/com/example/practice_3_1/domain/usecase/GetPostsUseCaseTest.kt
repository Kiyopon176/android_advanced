package com.example.practice_3_1.domain.usecase

import com.example.practice_3_1.domain.entity.Post
import com.example.practice_3_1.domain.repository.PostRepository
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Test
import org.mockito.kotlin.mock
import org.mockito.kotlin.whenever

class GetPostsUseCaseTest {

    private val repository: PostRepository = mock()
    private val useCase = GetPostsUseCase(repository)

    @Test
    fun `invoke returns posts from repository`() = runTest {
        val expected = listOf(
            Post(1, "Clean Architecture", "Separation of concerns."),
            Post(2, "Dagger 2", "Compile-time DI.")
        )
        whenever(repository.getPosts()).thenReturn(expected)

        val result = useCase()

        assertEquals(expected, result)
    }

    @Test
    fun `invoke returns empty list when repository has no posts`() = runTest {
        whenever(repository.getPosts()).thenReturn(emptyList())

        val result = useCase()

        assertEquals(emptyList<Post>(), result)
    }

    @Test
    fun `invoke delegates to repository exactly once`() = runTest {
        whenever(repository.getPosts()).thenReturn(emptyList())

        useCase()

        org.mockito.kotlin.verify(repository).getPosts()
    }
}
