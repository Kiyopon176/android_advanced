package com.example.practice_3_1.di

import androidx.lifecycle.ViewModel
import dagger.MapKey
import kotlin.reflect.KClass

/**
 * Custom map key used with Dagger multibindings to map ViewModel classes
 * to their Dagger-provided instances inside [ViewModelFactory].
 */
@MapKey
@Target(AnnotationTarget.FUNCTION)
@Retention(AnnotationRetention.RUNTIME)
annotation class ViewModelKey(val value: KClass<out ViewModel>)
