package com.talipblnd.habittracker.data

import android.app.Activity
import com.talipblnd.habittracker.data.auth.AuthRepository
import com.talipblnd.habittracker.data.auth.AuthUser
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow

class FakeAuthRepository : AuthRepository {
    private val user = MutableStateFlow<AuthUser?>(null)

    var signInError: String? = null

    fun setUser(value: AuthUser?) {
        user.value = value
    }

    override fun observeUser(): Flow<AuthUser?> = user.asStateFlow()

    override suspend fun currentUser(): AuthUser? = user.value

    override suspend fun signInWithGoogle(activity: Activity): Result<AuthUser> {
        signInError?.let { return Result.failure(IllegalStateException(it)) }
        val signedIn = AuthUser(
            uid = "uid-1",
            email = "user@example.com",
            displayName = "User",
            photoUrl = null
        )
        user.value = signedIn
        return Result.success(signedIn)
    }

    override suspend fun signOut() {
        user.value = null
    }
}
