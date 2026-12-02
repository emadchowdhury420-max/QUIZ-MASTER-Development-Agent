package com.example.domain.model

import androidx.annotation.Keep
import com.google.firebase.Timestamp
import com.google.firebase.firestore.DocumentId
import com.google.firebase.firestore.IgnoreExtraProperties
import com.google.firebase.firestore.ServerTimestamp

@Keep
@IgnoreExtraProperties
data class UserAccount(
    @DocumentId val id: String = "",
    val userId: String = "",
    val fullName: String = "",
    val email: String? = null,
    val mobileNumber: String? = null,
    val mobileVerified: Boolean = false,
    val accountVerificationStatus: String = "unverified",
    val role: String = "user",
    val status: String = "active",
    val age18PlusConfirmed: Boolean = false,
    val termsAccepted: Boolean = false,
    val termsVersion: String = "v1.0-2026",
    val referralCode: String = "",
    val referredByUserId: String? = null,
    val lastLoginAt: Timestamp? = null,
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class UserProfile(
    @DocumentId val id: String = "",
    val userId: String = "",
    val displayName: String = "",
    val avatarUrl: String? = null,
    val mobileNumberMasked: String? = null,
    val bio: String? = null,
    val country: String? = "Bangladesh",
    val preferredLanguage: String = "bn",
    val dailyXp: Long = 0L,
    val weeklyXp: Long = 0L,
    val referralXp: Long = 0L,
    val totalXp: Long = 0L,
    val currentLevel: Int = 1,
    val quizzesCompleted: Int = 0,
    val winStreak: Int = 0,
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class ReferralCodeIndex(
    @DocumentId val id: String = "",
    val code: String = "",
    val ownerUserId: String = "",
    val active: Boolean = true,
    @ServerTimestamp val createdAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class AuthSessionRecord(
    @DocumentId val id: String = "",
    val userId: String = "",
    val authMethod: String = "google",
    val status: String = "active",
    val expiresAt: Timestamp? = null,
    val lastSeenAt: Timestamp? = null,
    @ServerTimestamp val createdAt: Timestamp? = null
)
