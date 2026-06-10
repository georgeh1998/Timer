package com.github.georgeh1998.timer.di

import com.github.georgeh1998.timer.core.SystemTimeSource
import com.github.georgeh1998.timer.core.TimeSource
import dagger.Binds
import dagger.Module
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent

@Module
@InstallIn(SingletonComponent::class)
abstract class TimeModule {

    @Binds
    abstract fun bindTimeSource(impl: SystemTimeSource): TimeSource
}
