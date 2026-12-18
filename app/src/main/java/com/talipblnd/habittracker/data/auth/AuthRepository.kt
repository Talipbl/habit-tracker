package com.talipblnd.habittracker.data.auth

import android.app.Activity
import kotlinx.coroutines.flow.Flow

interface AuthRepository {
    fun observeUser(): Flow<AuthUser?>
    suspend fun currentUser(): AuthUser?
    suspend fun signInWithGoogle(activity: Activity): Result<AuthUser>
    suspend fun signOut()
}
