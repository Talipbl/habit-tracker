package com.talipblnd.habittracker.di

import com.talipblnd.habittracker.data.preferences.RewardRepository
import com.talipblnd.habittracker.domain.GameDifficultyStore
import com.talipblnd.habittracker.domain.TokenWallet
import dagger.Binds
import dagger.Module
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
abstract class RewardModule {
    @Binds
    @Singleton
    abstract fun bindTokenWallet(impl: RewardRepository): TokenWallet

    @Binds
    @Singleton
    abstract fun bindGameDifficultyStore(impl: RewardRepository): GameDifficultyStore
}
