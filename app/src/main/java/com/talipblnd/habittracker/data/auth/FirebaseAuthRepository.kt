package com.talipblnd.habittracker.data.auth

import android.app.Activity
import android.content.Intent
import android.provider.Settings
import androidx.credentials.CredentialManager
import androidx.credentials.CustomCredential
import androidx.credentials.GetCredentialRequest
import androidx.credentials.exceptions.GetCredentialException
import androidx.credentials.exceptions.NoCredentialException
import com.google.android.libraries.identity.googleid.GetGoogleIdOption
import com.google.android.libraries.identity.googleid.GetSignInWithGoogleOption
import com.google.android.libraries.identity.googleid.GoogleIdTokenCredential
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.FirebaseUser
import com.google.firebase.auth.GoogleAuthProvider
import com.talipblnd.habittracker.R
import com.talipblnd.habittracker.ui.locale.AppLocale
import kotlinx.coroutines.channels.awaitClose
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.callbackFlow
import kotlinx.coroutines.tasks.await
import javax.inject.Inject
import javax.inject.Named
import javax.inject.Singleton

@Singleton
class FirebaseAuthRepository @Inject constructor(
    private val firebaseAuth: FirebaseAuth,
    private val credentialManager: CredentialManager,
    @Named("webClientId") private val webClientId: String
) : AuthRepository {

    override fun observeUser(): Flow<AuthUser?> = callbackFlow {
        val listener = FirebaseAuth.AuthStateListener { auth ->
            trySend(auth.currentUser?.toAuthUser())
        }
        firebaseAuth.addAuthStateListener(listener)
        trySend(firebaseAuth.currentUser?.toAuthUser())
        awaitClose { firebaseAuth.removeAuthStateListener(listener) }
    }

    override suspend fun currentUser(): AuthUser? =
        firebaseAuth.currentUser?.toAuthUser()

    override suspend fun signInWithGoogle(activity: Activity): Result<AuthUser> = runCatching {
        val credential = try {
            requestGoogleIdCredential(activity)
        } catch (_: NoCredentialException) {
            try {
                requestSignInWithGoogleCredential(activity)
            } catch (_: NoCredentialException) {
                openAddGoogleAccountSettings(activity)
                error(AppLocale.wrap(activity).getString(R.string.settings_add_google_account))
            }
        } catch (e: GetCredentialException) {
            throw IllegalStateException(e.message ?: "Google sign-in cancelled", e)
        }

        if (credential !is CustomCredential ||
            credential.type != GoogleIdTokenCredential.TYPE_GOOGLE_ID_TOKEN_CREDENTIAL
        ) {
            error("Unexpected credential type")
        }
        val googleIdToken = GoogleIdTokenCredential.createFrom(credential.data).idToken
        val firebaseCredential = GoogleAuthProvider.getCredential(googleIdToken, null)
        val user = firebaseAuth.signInWithCredential(firebaseCredential).await().user
            ?: error("Firebase user missing after sign-in")
        user.toAuthUser()
    }

    override suspend fun signOut() {
        firebaseAuth.signOut()
    }

    private suspend fun requestGoogleIdCredential(activity: Activity) =
        credentialManager.getCredential(
            activity,
            GetCredentialRequest.Builder()
                .addCredentialOption(
                    GetGoogleIdOption.Builder()
                        .setFilterByAuthorizedAccounts(false)
                        .setServerClientId(webClientId)
                        .build()
                )
                .build()
        ).credential

    private suspend fun requestSignInWithGoogleCredential(activity: Activity) =
        credentialManager.getCredential(
            activity,
            GetCredentialRequest.Builder()
                .addCredentialOption(
                    GetSignInWithGoogleOption.Builder(webClientId).build()
                )
                .build()
        ).credential

    private fun openAddGoogleAccountSettings(activity: Activity) {
        val addAccount = Intent(Settings.ACTION_ADD_ACCOUNT).apply {
            putExtra(Settings.EXTRA_ACCOUNT_TYPES, arrayOf("com.google"))
        }
        if (addAccount.resolveActivity(activity.packageManager) != null) {
            activity.startActivity(addAccount)
            return
        }
        activity.startActivity(Intent(Settings.ACTION_SYNC_SETTINGS))
    }

    private fun FirebaseUser.toAuthUser(): AuthUser = AuthUser(
        uid = uid,
        email = email,
        displayName = displayName,
        photoUrl = photoUrl?.toString()
    )
}
