package com.example.practice_3_1.ui

import androidx.arch.core.executor.testing.InstantTaskExecutorRule
import com.example.practice_3_1.domain.entity.Post
import com.example.practice_3_1.domain.usecase.GetPostsUseCase
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.test.StandardTestDispatcher
import kotlinx.coroutines.test.advanceUntilIdle
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.test.setMain
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Before
import org.junit.Rule
import org.junit.Test
import org.mockito.kotlin.mock
import org.mockito.kotlin.verify
import org.mockito.kotlin.whenever

@OptIn(ExperimentalCoroutinesApi::class)
class PostViewModelTest {

    @get:Rule
    val instantTaskExecutorRule = InstantTaskExecutorRule()

    private val testDispatcher = StandardTestDispatcher()
    private val useCase: GetPostsUseCase = mock()
    private lateinit var viewModel: PostViewModel

    @Before
    fun setUp() {
        Dispatchers.setMain(testDispatcher)
        viewModel = PostViewModel(useCase)
    }

    @After
    fun tearDown() {
        Dispatchers.resetMain()
    }

    @Test
    fun `loadPosts exposes posts through LiveData`() = runTest {
        val posts = listOf(
            Post(1, "Clean Architecture", "Separation of concerns."),
            Post(2, "Dagger 2", "Compile-time DI.")
        )
        whenever(useCase()).thenReturn(posts)

        viewModel.loadPosts()
        advanceUntilIdle()

        assertEquals(posts, viewModel.posts.value)
    }

    @Test
    fun `loadPosts with empty result exposes empty list`() = runTest {
        whenever(useCase()).thenReturn(emptyList())

        viewModel.loadPosts()
        advanceUntilIdle()

        assertEquals(emptyList<Post>(), viewModel.posts.value)
    }

    @Test
    fun `loadPosts invokes GetPostsUseCase`() = runTest {
        whenever(useCase()).thenReturn(emptyList())

        viewModel.loadPosts()
        advanceUntilIdle()

        verify(useCase).invoke()
    }
}
