package com.talipblnd.habittracker.di

import android.content.Context
import androidx.credentials.CredentialManager
import com.talipblnd.habittracker.R
import com.talipblnd.habittracker.data.auth.AuthRepository
import com.talipblnd.habittracker.data.auth.FirebaseAuthRepository
import com.talipblnd.habittracker.data.sync.CloudSyncCoordinator
import com.talipblnd.habittracker.data.sync.CloudSyncGateway
import com.talipblnd.habittracker.data.sync.FirestoreRemoteDataStore
import com.talipblnd.habittracker.data.sync.PrefsSyncBridge
import com.talipblnd.habittracker.data.sync.PrefsSyncPort
import com.talipblnd.habittracker.data.sync.RemoteDataStore
import com.talipblnd.habittracker.data.sync.SyncRequester
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore
import dagger.Binds
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.android.qualifiers.ApplicationContext
import dagger.hilt.components.SingletonComponent
import javax.inject.Named
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
abstract class AuthBindModule {
    @Binds
    @Singleton
    abstract fun bindAuthRepository(impl: FirebaseAuthRepository): AuthRepository

    @Binds
    @Singleton
    abstract fun bindRemoteDataStore(impl: FirestoreRemoteDataStore): RemoteDataStore

    @Binds
    @Singleton
    abstract fun bindCloudSyncGateway(impl: CloudSyncCoordinator): CloudSyncGateway

    @Binds
    @Singleton
    abstract fun bindSyncRequester(impl: CloudSyncCoordinator): SyncRequester

    @Binds
    @Singleton
    abstract fun bindPrefsSyncPort(impl: PrefsSyncBridge): PrefsSyncPort
}

@Module
@InstallIn(SingletonComponent::class)
object FirebaseProvideModule {
    @Provides
    @Singleton
    fun provideFirebaseAuth(): FirebaseAuth = FirebaseAuth.getInstance()

    @Provides
    @Singleton
    fun provideFirestore(): FirebaseFirestore = FirebaseFirestore.getInstance()

    @Provides
    @Singleton
    fun provideCredentialManager(
        @ApplicationContext context: Context
    ): CredentialManager = CredentialManager.create(context)

    @Provides
    @Singleton
    @Named("webClientId")
    fun provideWebClientId(@ApplicationContext context: Context): String =
        context.getString(R.string.default_web_client_id)
}
