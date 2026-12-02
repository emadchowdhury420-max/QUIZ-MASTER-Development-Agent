package com.example.core.auth

import android.app.Activity
import com.google.firebase.FirebaseException
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.FirebaseUser
import com.google.firebase.auth.PhoneAuthCredential
import com.google.firebase.auth.PhoneAuthOptions
import com.google.firebase.auth.PhoneAuthProvider
import kotlinx.coroutines.tasks.await
import java.util.concurrent.TimeUnit

sealed interface PhoneOtpDispatchState {
    data object Idle : PhoneOtpDispatchState
    data object Sending : PhoneOtpDispatchState
    data class CodeSent(
        val verificationId: String,
        val resendToken: PhoneAuthProvider.ForceResendingToken
    ) : PhoneOtpDispatchState
    data class AutoVerified(val user: FirebaseUser) : PhoneOtpDispatchState
    data class Failed(val message: String) : PhoneOtpDispatchState
}

/**
 * Real Firebase Phone Authentication OTP verification wrapper.
 * Does not generate or accept fake/simulated OTP codes.
 */
class PhoneOtpHelper(
    private val firebaseAuth: FirebaseAuth = FirebaseAuth.getInstance()
) {
    fun sendOtp(
        activity: Activity,
        phoneE164: String,
        resendToken: PhoneAuthProvider.ForceResendingToken? = null,
        onStateChanged: (PhoneOtpDispatchState) -> Unit
    ) {
        onStateChanged(PhoneOtpDispatchState.Sending)
        val callbacks = object : PhoneAuthProvider.OnVerificationStateChangedCallbacks() {
            override fun onVerificationCompleted(credential: PhoneAuthCredential) {
                val existingUser = firebaseAuth.currentUser
                val task = if (existingUser != null) {
                    existingUser.linkWithCredential(credential)
                } else {
                    firebaseAuth.signInWithCredential(credential)
                }
                task.addOnSuccessListener { result ->
                    val user = result.user
                    if (user != null) {
                        onStateChanged(PhoneOtpDispatchState.AutoVerified(user))
                    } else {
                        onStateChanged(PhoneOtpDispatchState.Failed("Phone verification completed without active user."))
                    }
                }.addOnFailureListener { err ->
                    onStateChanged(
                        PhoneOtpDispatchState.Failed(
                            err.localizedMessage ?: "Failed to attach verified mobile credential."
                        )
                    )
                }
            }

            override fun onVerificationFailed(e: FirebaseException) {
                onStateChanged(
                    PhoneOtpDispatchState.Failed(
                        e.localizedMessage
                            ?: "Firebase Phone Auth failed. Confirm Phone provider & SHA-1/Play Integrity setup in Firebase Console."
                    )
                )
            }

            override fun onCodeSent(
                verificationId: String,
                token: PhoneAuthProvider.ForceResendingToken
            ) {
                onStateChanged(PhoneOtpDispatchState.CodeSent(verificationId, token))
            }
        }

        val builder = PhoneAuthOptions.newBuilder(firebaseAuth)
            .setPhoneNumber(phoneE164)
            .setTimeout(60L, TimeUnit.SECONDS)
            .setActivity(activity)
            .setCallbacks(callbacks)
        if (resendToken != null) {
            builder.setForceResendingToken(resendToken)
        }
        PhoneAuthProvider.verifyPhoneNumber(builder.build())
    }

    suspend fun verifyOtpCode(
        verificationId: String,
        smsCode: String,
        linkToExistingUser: Boolean
    ): Result<FirebaseUser> {
        return runCatching {
            val credential = PhoneAuthProvider.getCredential(verificationId, smsCode.trim())
            val currentUser = firebaseAuth.currentUser
            val authResult = if (linkToExistingUser && currentUser != null) {
                currentUser.linkWithCredential(credential).await()
            } else {
                firebaseAuth.signInWithCredential(credential).await()
            }
            authResult.user ?: throw IllegalStateException("OTP verification did not return a Firebase user.")
        }
    }
}
