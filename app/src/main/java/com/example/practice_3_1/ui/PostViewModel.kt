package com.example.practice_3_1.ui

import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import com.example.practice_3_1.domain.entity.Post
import com.example.practice_3_1.domain.usecase.GetPostsUseCase
import javax.inject.Inject

/**
 * Receives [GetPostsUseCase] via constructor injection managed by Dagger 2.
 * No 'new' / direct instantiation inside this class.
 */
class PostViewModel @Inject constructor(
    private val getPostsUseCase: GetPostsUseCase
) : ViewModel() {

    private val _posts = MutableLiveData<List<Post>>()
    val posts: LiveData<List<Post>> = _posts

    fun loadPosts() {
        _posts.value = getPostsUseCase()
    }
}
