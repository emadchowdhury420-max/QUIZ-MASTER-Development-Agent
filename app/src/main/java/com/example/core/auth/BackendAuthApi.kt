package com.example.core.auth

import androidx.annotation.Keep
import com.example.BuildConfig
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.FirebaseUser
import com.squareup.moshi.Moshi
import com.squareup.moshi.kotlin.reflect.KotlinJsonAdapterFactory
import kotlinx.coroutines.tasks.await
import okhttp3.OkHttpClient
import okhttp3.logging.HttpLoggingInterceptor
import retrofit2.Retrofit
import retrofit2.converter.moshi.MoshiConverterFactory
import retrofit2.http.Body
import retrofit2.http.POST
import java.util.concurrent.TimeUnit

@Keep
data class BackendRegisterRequest(
    val fullName: String,
    val mobileE164: String,
    val password: String,
    val referralCode: String?,
    val age18PlusConfirmed: Boolean,
    val termsAccepted: Boolean,
    val termsVersion: String
)

@Keep
data class BackendLoginRequest(
    val mobileE164: String,
    val password: String
)

@Keep
data class BackendOtpSendRequest(
    val mobileE164: String,
    val purpose: String // "registration" | "password_reset" | "mobile_verify"
)

@Keep
data class BackendPasswordResetRequest(
    val mobileE164: String,
    val otpCode: String,
    val newPassword: String
)

@Keep
data class BackendAuthResponse(
    val customToken: String,
    val userId: String,
    val message: String? = null
)

@Keep
data class BackendOtpSendResponse(
    val challengeId: String,
    val expiresInSeconds: Int,
    val cooldownSeconds: Int,
    val message: String? = null
)

@Keep
data class BackendScoreAttemptRequest(
    val attemptId: String,
    val idToken: String
)

@Keep
data class BackendScoreAttemptResponse(
    val resultId: String,
    val verifiedByServer: Boolean,
    val xpAwarded: Int,
    val message: String? = null
)

interface QuizMasterBackendApi {
    @POST("auth/register")
    suspend fun registerMobilePassword(@Body body: BackendRegisterRequest): BackendAuthResponse

    @POST("auth/login")
    suspend fun loginMobilePassword(@Body body: BackendLoginRequest): BackendAuthResponse

    @POST("auth/otp/send")
    suspend fun sendServerOtp(@Body body: BackendOtpSendRequest): BackendOtpSendResponse

    @POST("auth/password/reset")
    suspend fun resetPasswordWithOtp(@Body body: BackendPasswordResetRequest): BackendAuthResponse

    @POST("quiz/score")
    suspend fun verifyAndScoreQuizAttempt(@Body body: BackendScoreAttemptRequest): BackendScoreAttemptResponse
}

/**
 * Connects cleanly to the HTTPS backend configured via Secrets (`AUTH_API_BASE_URL`).
 * Never stores plaintext passwords or accepts client-side verification shortcuts.
 */
class BackendAuthClient(
    private val firebaseAuth: FirebaseAuth = FirebaseAuth.getInstance()
) {
    private val configuredBaseUrl: String
        get() = BuildConfig.AUTH_API_BASE_URL.trim()

    fun isConfigured(): Boolean {
        val url = configuredBaseUrl
        return url.startsWith("https://", ignoreCase = true) ||
            url.startsWith("http://10.0.2.2", ignoreCase = true)
    }

    private fun buildApi(): QuizMasterBackendApi {
        check(isConfigured()) {
            "Backend server URL (AUTH_API_BASE_URL) is not configured in AI Studio Secrets. " +
                "Password hashing, OTP rate limiting, and server quiz scoring require a deployed HTTPS backend."
        }
        val normalized = if (configuredBaseUrl.endsWith("/")) configuredBaseUrl else "$configuredBaseUrl/"
        val moshi = Moshi.Builder().addLast(KotlinJsonAdapterFactory()).build()
        val logger = HttpLoggingInterceptor().apply {
            level = if (BuildConfig.DEBUG) HttpLoggingInterceptor.Level.BASIC else HttpLoggingInterceptor.Level.NONE
        }
        val client = OkHttpClient.Builder()
            .connectTimeout(15, TimeUnit.SECONDS)
            .readTimeout(20, TimeUnit.SECONDS)
            .addInterceptor(logger)
            .build()
        return Retrofit.Builder()
            .baseUrl(normalized)
            .client(client)
            .addConverterFactory(MoshiConverterFactory.create(moshi))
            .build()
            .create(QuizMasterBackendApi::class.java)
    }

    suspend fun registerWithMobilePassword(request: BackendRegisterRequest): Result<FirebaseUser> {
        return runCatching {
            val response = buildApi().registerMobilePassword(request)
            val authResult = firebaseAuth.signInWithCustomToken(response.customToken).await()
            authResult.user ?: throw IllegalStateException("Backend token failed to authenticate Firebase user.")
        }
    }

    suspend fun loginWithMobilePassword(mobileE164: String, password: String): Result<FirebaseUser> {
        return runCatching {
            val response = buildApi().loginMobilePassword(BackendLoginRequest(mobileE164, password))
            val authResult = firebaseAuth.signInWithCustomToken(response.customToken).await()
            authResult.user ?: throw IllegalStateException("Backend token failed to authenticate Firebase user.")
        }
    }

    suspend fun sendPasswordResetOtp(mobileE164: String): Result<BackendOtpSendResponse> {
        return runCatching {
            buildApi().sendServerOtp(BackendOtpSendRequest(mobileE164, "password_reset"))
        }
    }

    suspend fun resetPasswordWithOtp(
        mobileE164: String,
        otpCode: String,
        newPassword: String
    ): Result<FirebaseUser> {
        return runCatching {
            val response = buildApi().resetPasswordWithOtp(
                BackendPasswordResetRequest(mobileE164, otpCode, newPassword)
            )
            val authResult = firebaseAuth.signInWithCustomToken(response.customToken).await()
            authResult.user ?: throw IllegalStateException("Password reset failed to sign in.")
        }
    }

    suspend fun requestServerQuizScoring(attemptId: String): Result<BackendScoreAttemptResponse> {
        return runCatching {
            val user = firebaseAuth.currentUser
                ?: throw IllegalStateException("Sign in required before server scoring.")
            val token = user.getIdToken(false).await().token
                ?: throw IllegalStateException("Missing Firebase ID token.")
            buildApi().verifyAndScoreQuizAttempt(BackendScoreAttemptRequest(attemptId, token))
        }
    }
}
