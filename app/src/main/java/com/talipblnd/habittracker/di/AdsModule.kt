package com.talipblnd.habittracker.di

import com.talipblnd.habittracker.BuildConfig
import com.talipblnd.habittracker.ads.AdMobAdPresenter
import com.talipblnd.habittracker.ads.AdPresenter
import dagger.Binds
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import javax.inject.Named
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
abstract class AdsBindModule {

    @Binds
    @Singleton
    abstract fun bindAdPresenter(impl: AdMobAdPresenter): AdPresenter
}

@Module
@InstallIn(SingletonComponent::class)
object AdsProvideModule {

    @Provides
    @Singleton
    @Named("appOpenAdUnitId")
    fun provideAppOpenAdUnitId(): String = BuildConfig.ADMOB_APP_OPEN_UNIT_ID

    @Provides
    @Singleton
    @Named("interstitialAdUnitId")
    fun provideInterstitialAdUnitId(): String = BuildConfig.ADMOB_INTERSTITIAL_UNIT_ID
}
