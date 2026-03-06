package com.example.practice_3_1.di

import com.example.practice_3_1.data.api.MockApiService
import dagger.Module
import dagger.Provides
import javax.inject.Singleton

@Module
class NetworkModule {

    @Provides
    @Singleton
    fun provideMockApiService(): MockApiService = MockApiService()
}
