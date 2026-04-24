package com.example.practice_3_1.di

import android.app.Application
import com.example.practice_3_1.MainActivity
import dagger.BindsInstance
import dagger.Component
import javax.inject.Singleton

/**
 * Root Dagger component with Singleton scope.
 * Aggregates all modules and exposes an injection entry-point for [MainActivity].
 */
@Singleton
@Component(
    modules = [
        NetworkModule::class,
        RepositoryModule::class,
        ViewModelModule::class
    ]
)
interface AppComponent {
    fun inject(activity: MainActivity)

    @Component.Builder
    interface Builder {
        @BindsInstance
        fun application(app: Application): Builder
        fun build(): AppComponent
    }
}
