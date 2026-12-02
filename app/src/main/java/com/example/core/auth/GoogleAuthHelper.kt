package com.example.core.auth

import android.content.Context
import androidx.credentials.ClearCredentialStateRequest
import androidx.credentials.CredentialManager
import androidx.credentials.GetCredentialRequest
import androidx.credentials.exceptions.GetCredentialCancellationException
import androidx.credentials.exceptions.GetCredentialException
import androidx.credentials.exceptions.NoCredentialException
import com.example.R
import com.google.android.libraries.identity.googleid.GetGoogleIdOption
import com.google.android.libraries.identity.googleid.GetSignInWithGoogleOption
import com.google.android.libraries.identity.googleid.GoogleIdTokenCredential
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.FirebaseUser
import com.google.firebase.auth.GoogleAuthProvider
import kotlinx.coroutines.NonCancellable
import kotlinx.coroutines.channels.awaitClose
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.callbackFlow
import kotlinx.coroutines.tasks.await
import kotlinx.coroutines.withContext

class SignInCancelledException : Exception("Sign-in cancelled by user")

sealed interface AuthSessionEvent {
    data object Loading : AuthSessionEvent
    data class Authenticated(val user: FirebaseUser) : AuthSessionEvent
    data object Unauthenticated : AuthSessionEvent
}

class GoogleAuthHelper(
    private val firebaseAuth: FirebaseAuth = FirebaseAuth.getInstance()
) {

    fun authStateFlow(): Flow<AuthSessionEvent> = callbackFlow {
        trySend(
            firebaseAuth.currentUser?.let { AuthSessionEvent.Authenticated(it) }
                ?: AuthSessionEvent.Unauthenticated
        )
        val listener = FirebaseAuth.AuthStateListener { auth ->
            val current = auth.currentUser
            if (current != null) {
                trySend(AuthSessionEvent.Authenticated(current))
            } else {
                trySend(AuthSessionEvent.Unauthenticated)
            }
        }
        firebaseAuth.addAuthStateListener(listener)
        awaitClose { firebaseAuth.removeAuthStateListener(listener) }
    }

    suspend fun attemptAutoSignIn(context: Context): Result<FirebaseUser?> {
        if (firebaseAuth.currentUser != null) {
            return Result.success(firebaseAuth.currentUser)
        }
        return try {
            val webClientId = context.getString(R.string.default_web_client_id)
            if (webClientId.isBlank()) {
                return Result.success(null)
            }
            val credentialManager = CredentialManager.create(context)
            val googleIdOption = GetGoogleIdOption.Builder()
                .setFilterByAuthorizedAccounts(true)
                .setAutoSelectEnabled(true)
                .setServerClientId(webClientId)
                .build()
            val request = GetCredentialRequest.Builder()
                .addCredentialOption(googleIdOption)
                .build()

            val response = credentialManager.getCredential(context, request)
            val googleTokenCredential = GoogleIdTokenCredential.createFrom(response.credential.data)
            val authCredential = GoogleAuthProvider.getCredential(googleTokenCredential.idToken, null)
            val authResult = firebaseAuth.signInWithCredential(authCredential).await()
            Result.success(authResult.user)
        } catch (_: GetCredentialCancellationException) {
            Result.success(null)
        } catch (_: NoCredentialException) {
            Result.success(null)
        } catch (_: GetCredentialException) {
            Result.success(null)
        } catch (t: Throwable) {
            Result.failure(t)
        }
    }

    suspend fun onGoogleSignInClicked(context: Context): Result<FirebaseUser> {
        return try {
            val webClientId = context.getString(R.string.default_web_client_id)
            require(webClientId.isNotBlank()) {
                "Google Sign-In configuration missing default_web_client_id in google-services.json."
            }
            val credentialManager = CredentialManager.create(context)
            val signInWithGoogleOption = GetSignInWithGoogleOption.Builder(webClientId).build()
            val request = GetCredentialRequest.Builder()
                .addCredentialOption(signInWithGoogleOption)
                .build()

            val response = credentialManager.getCredential(context, request)
            val googleTokenCredential = GoogleIdTokenCredential.createFrom(response.credential.data)
            val authCredential = GoogleAuthProvider.getCredential(googleTokenCredential.idToken, null)
            val authResult = firebaseAuth.signInWithCredential(authCredential).await()
            val user = authResult.user
                ?: return Result.failure(IllegalStateException("Google authentication succeeded without Firebase user."))
            Result.success(user)
        } catch (_: GetCredentialCancellationException) {
            Result.failure(SignInCancelledException())
        } catch (t: Throwable) {
            Result.failure(t)
        }
    }

    suspend fun signOut(context: Context): Result<Unit> = withContext(NonCancellable) {
        runCatching {
            firebaseAuth.signOut()
            val credentialManager = CredentialManager.create(context)
            runCatching {
                credentialManager.clearCredentialState(ClearCredentialStateRequest())
            }
            Unit
        }
    }
}
