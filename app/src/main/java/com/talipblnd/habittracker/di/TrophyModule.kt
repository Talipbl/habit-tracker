package com.talipblnd.habittracker.di

import com.talipblnd.habittracker.data.preferences.TrophyRepository
import com.talipblnd.habittracker.domain.TrophyUnlockStore
import dagger.Binds
import dagger.Module
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
abstract class TrophyModule {
    @Binds
    @Singleton
    abstract fun bindTrophyUnlockStore(impl: TrophyRepository): TrophyUnlockStore
}
