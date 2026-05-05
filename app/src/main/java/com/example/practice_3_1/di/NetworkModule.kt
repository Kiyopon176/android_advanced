package com.example.practice_3_1.di

import android.app.Application
import com.chuckerteam.chucker.api.ChuckerInterceptor
import com.example.practice_3_1.BuildConfig
import com.example.practice_3_1.data.api.MockApiService
import com.example.practice_3_1.data.api.PostApiService
import dagger.Module
import dagger.Provides
import okhttp3.OkHttpClient
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory
import javax.inject.Singleton

@Module
class NetworkModule {

    @Provides
    @Singleton
    fun provideOkHttpClient(app: Application): OkHttpClient =
        OkHttpClient.Builder()
            // Chucker captures all HTTP traffic in debug builds; no-op in release
            .addInterceptor(ChuckerInterceptor.Builder(app).build())
            .build()

    @Provides
    @Singleton
    fun provideRetrofit(client: OkHttpClient): Retrofit =
        Retrofit.Builder()
            // BASE_URL comes from BuildConfig — different per build flavor:
            //   dev  → https://my-json-server.typicode.com/
            //   prod → https://jsonplaceholder.typicode.com/
            .baseUrl(BuildConfig.BASE_URL)
            .client(client)
            .addConverterFactory(GsonConverterFactory.create())
            .build()

    @Provides
    @Singleton
    fun providePostApiService(retrofit: Retrofit): PostApiService =
        retrofit.create(PostApiService::class.java)

    @Provides
    @Singleton
    fun provideMockApiService(): MockApiService = MockApiService()
}
