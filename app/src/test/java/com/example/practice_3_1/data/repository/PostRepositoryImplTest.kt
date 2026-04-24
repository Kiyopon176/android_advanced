package com.example.practice_3_1.data.repository

import com.example.practice_3_1.data.api.MockApiService
import com.example.practice_3_1.data.api.PostApiService
import com.example.practice_3_1.data.api.PostDto
import com.example.practice_3_1.domain.entity.Post
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Test
import org.mockito.kotlin.mock
import org.mockito.kotlin.whenever

class PostRepositoryImplTest {

    private val apiService: PostApiService = mock()
    private val mockApiService = MockApiService()
    private val repository = PostRepositoryImpl(apiService, mockApiService)

    @Test
    fun `getPosts maps DTOs to domain Posts correctly`() = runTest {
        val dtos = listOf(
            PostDto(1, "Clean Architecture", "Separation of concerns."),
            PostDto(2, "SOLID", "Five design principles.")
        )
        whenever(apiService.fetchPosts()).thenReturn(dtos)

        val result = repository.getPosts()

        assertEquals(
            listOf(
                Post(1, "Clean Architecture", "Separation of concerns."),
                Post(2, "SOLID", "Five design principles.")
            ),
            result
        )
    }

    @Test
    fun `getPosts returns empty list when API returns empty`() = runTest {
        whenever(apiService.fetchPosts()).thenReturn(emptyList())

        val result = repository.getPosts()

        assertEquals(emptyList<Post>(), result)
    }

    @Test
    fun `getPosts falls back to MockApiService when real API throws`() = runTest {
        whenever(apiService.fetchPosts()).thenThrow(RuntimeException("Network error"))

        val result = repository.getPosts()

        assertEquals(mockApiService.fetchPosts(), result)
    }
}
