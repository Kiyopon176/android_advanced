package com.example.practice_3_1.di

import com.example.practice_3_1.data.repository.PostRepositoryImpl
import com.example.practice_3_1.domain.repository.PostRepository
import dagger.Binds
import dagger.Module
import javax.inject.Singleton

@Module
abstract class RepositoryModule {

    @Binds
    @Singleton
    abstract fun bindPostRepository(impl: PostRepositoryImpl): PostRepository
}
