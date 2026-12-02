package com.example.data.repository

import com.example.core.config.AppConstants
import com.example.core.config.FirestoreCollections
import com.example.core.error.OperationType
import com.example.core.error.handleFirestoreError
import com.example.domain.model.AdminAccount
import com.example.domain.model.ReferralCodeIndex
import com.example.domain.model.UserAccount
import com.example.domain.model.UserProfile
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.FirebaseUser
import com.google.firebase.firestore.DocumentSnapshot
import com.google.firebase.firestore.FieldValue
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.SetOptions
import kotlinx.coroutines.channels.awaitClose
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.callbackFlow
import kotlinx.coroutines.tasks.await
import java.util.Locale

class UserAuthRepository(
    private val db: FirebaseFirestore,
    private val auth: FirebaseAuth = FirebaseAuth.getInstance()
) {
    private val estimateOption = DocumentSnapshot.ServerTimestampBehavior.ESTIMATE

    fun observeUserAccount(uid: String): Flow<UserAccount?> = callbackFlow {
        val docRef = db.collection(FirestoreCollections.USERS).document(uid)
        val reg = docRef.addSnapshotListener { snapshot, error ->
            if (error != null) {
                close(handleFirestoreError(error, OperationType.GET, "${FirestoreCollections.USERS}/$uid", auth))
                return@addSnapshotListener
            }
            val account = snapshot?.takeIf { it.exists() }?.let { snap ->
                UserAccount(
                    id = snap.id,
                    userId = snap.getString("userId") ?: snap.id,
                    fullName = snap.getString("fullName").orEmpty(),
                    email = snap.getString("email"),
                    mobileNumber = snap.getString("mobileNumber"),
                    mobileVerified = snap.getBoolean("mobileVerified") ?: false,
                    accountVerificationStatus = snap.getString("accountVerificationStatus") ?: "unverified",
                    role = snap.getString("role") ?: "user",
                    status = snap.getString("status") ?: "active",
                    age18PlusConfirmed = snap.getBoolean("age18PlusConfirmed") ?: false,
                    termsAccepted = snap.getBoolean("termsAccepted") ?: false,
                    termsVersion = snap.getString("termsVersion") ?: AppConstants.TERMS_VERSION,
                    referralCode = snap.getString("referralCode").orEmpty(),
                    referredByUserId = snap.getString("referredByUserId"),
                    lastLoginAt = snap.getTimestamp("lastLoginAt", estimateOption),
                    createdAt = snap.getTimestamp("createdAt", estimateOption),
                    updatedAt = snap.getTimestamp("updatedAt", estimateOption)
                )
            }
            trySend(account)
        }
        awaitClose { reg.remove() }
    }

    fun observeUserProfile(uid: String): Flow<UserProfile?> = callbackFlow {
        val docRef = db.collection(FirestoreCollections.USER_PROFILES).document(uid)
        val reg = docRef.addSnapshotListener { snapshot, error ->
            if (error != null) {
                close(handleFirestoreError(error, OperationType.GET, "${FirestoreCollections.USER_PROFILES}/$uid", auth))
                return@addSnapshotListener
            }
            val profile = snapshot?.takeIf { it.exists() }?.let { snap ->
                UserProfile(
                    id = snap.id,
                    userId = snap.getString("userId") ?: snap.id,
                    displayName = snap.getString("displayName").orEmpty(),
                    avatarUrl = snap.getString("avatarUrl"),
                    mobileNumberMasked = snap.getString("mobileNumberMasked"),
                    bio = snap.getString("bio"),
                    country = snap.getString("country") ?: "Bangladesh",
                    preferredLanguage = snap.getString("preferredLanguage") ?: "bn",
                    dailyXp = snap.getLong("dailyXp") ?: 0L,
                    weeklyXp = snap.getLong("weeklyXp") ?: 0L,
                    referralXp = snap.getLong("referralXp") ?: 0L,
                    totalXp = snap.getLong("totalXp") ?: 0L,
                    currentLevel = (snap.getLong("currentLevel") ?: 1L).toInt(),
                    quizzesCompleted = (snap.getLong("quizzesCompleted") ?: 0L).toInt(),
                    winStreak = (snap.getLong("winStreak") ?: 0L).toInt(),
                    createdAt = snap.getTimestamp("createdAt", estimateOption),
                    updatedAt = snap.getTimestamp("updatedAt", estimateOption)
                )
            }
            trySend(profile)
        }
        awaitClose { reg.remove() }
    }

    fun observeAdminAccount(uid: String): Flow<AdminAccount?> = callbackFlow {
        val docRef = db.collection(FirestoreCollections.ADMINS).document(uid)
        val reg = docRef.addSnapshotListener { snapshot, error ->
            if (error != null) {
                close(handleFirestoreError(error, OperationType.GET, "${FirestoreCollections.ADMINS}/$uid", auth))
                return@addSnapshotListener
            }
            val admin = snapshot?.takeIf { it.exists() }?.let { snap ->
                AdminAccount(
                    id = snap.id,
                    userId = snap.getString("userId") ?: snap.id,
                    email = snap.getString("email").orEmpty(),
                    role = snap.getString("role") ?: "moderator",
                    active = snap.getBoolean("active") ?: false,
                    grantedBy = snap.getString("grantedBy").orEmpty(),
                    createdAt = snap.getTimestamp("createdAt", estimateOption),
                    updatedAt = snap.getTimestamp("updatedAt", estimateOption)
                )
            }
            trySend(admin)
        }
        awaitClose { reg.remove() }
    }

    suspend fun lookupReferralCode(rawCode: String): Result<ReferralCodeIndex?> {
        val normalized = rawCode.trim().uppercase(Locale.US)
        if (normalized.length !in 4..24 || !Regex("^[A-Z0-9]+$").matches(normalized)) {
            return Result.failure(IllegalArgumentException("Referral code must be 4–24 uppercase letters or digits."))
        }
        return try {
            val snap = db.collection(FirestoreCollections.REFERRAL_CODES).document(normalized).get().await()
            if (!snap.exists()) {
                Result.success(null)
            } else {
                Result.success(
                    ReferralCodeIndex(
                        id = snap.id,
                        code = snap.getString("code") ?: snap.id,
                        ownerUserId = snap.getString("ownerUserId").orEmpty(),
                        active = snap.getBoolean("active") ?: false,
                        createdAt = snap.getTimestamp("createdAt", estimateOption)
                    )
                )
            }
        } catch (t: Throwable) {
            Result.failure(
                handleFirestoreError(t, OperationType.GET, "${FirestoreCollections.REFERRAL_CODES}/$normalized", auth)
            )
        }
    }

    suspend fun completeUserOnboarding(
        firebaseUser: FirebaseUser,
        fullNameInput: String,
        mobileInput: String?,
        referralCodeInput: String?,
        age18PlusConfirmed: Boolean,
        termsAccepted: Boolean,
        preferredLanguage: String = "bn"
    ): Result<Unit> {
        val cleanName = fullNameInput.trim()
        if (cleanName.length !in 2..80) {
            return Result.failure(IllegalArgumentException("Full name must be between 2 and 80 characters."))
        }
        if (!age18PlusConfirmed) {
            return Result.failure(IllegalArgumentException("Quiz Master is strictly for users aged 18+."))
        }
        if (!termsAccepted) {
            return Result.failure(IllegalArgumentException("You must accept the Terms & Privacy Policy."))
        }

        val normalizedMobile = mobileInput
            ?.trim()
            ?.takeIf { it.isNotEmpty() }
            ?.let { AppConstants.normalizeBangladeshOrE164Mobile(it) }
            ?: firebaseUser.phoneNumber

        if (normalizedMobile != null && !AppConstants.isValidMobileE164(normalizedMobile)) {
            return Result.failure(IllegalArgumentException("Enter a valid mobile number (e.g., 01XXXXXXXXX or +8801XXXXXXXXX)."))
        }

        val uid = firebaseUser.uid
        return try {
            val existingUserSnap = db.collection(FirestoreCollections.USERS).document(uid).get().await()
            if (existingUserSnap.exists()) {
                db.collection(FirestoreCollections.USERS).document(uid)
                    .update(
                        mapOf(
                            "fullName" to cleanName,
                            "lastLoginAt" to FieldValue.serverTimestamp(),
                            "updatedAt" to FieldValue.serverTimestamp()
                        )
                    ).await()
                return Result.success(Unit)
            }

            var resolvedReferrerId: String? = null
            val cleanRefCode = referralCodeInput?.trim()?.uppercase(Locale.US)?.takeIf { it.isNotEmpty() }
            if (cleanRefCode != null) {
                val index = lookupReferralCode(cleanRefCode).getOrElse { throw it }
                if (index == null || !index.active) {
                    return Result.failure(IllegalArgumentException("Referral code '$cleanRefCode' was not found."))
                }
                if (index.ownerUserId == uid) {
                    return Result.failure(IllegalArgumentException("Self-referrals are not permitted."))
                }
                resolvedReferrerId = index.ownerUserId
            }

            val generatedCode = AppConstants.generateReferralCode(uid)
            val userPayload = mutableMapOf<String, Any>(
                "userId" to uid,
                "fullName" to cleanName,
                "mobileVerified" to false,
                "accountVerificationStatus" to "unverified",
                "role" to "user",
                "status" to "active",
                "age18PlusConfirmed" to true,
                "termsAccepted" to true,
                "termsVersion" to AppConstants.TERMS_VERSION,
                "referralCode" to generatedCode,
                "lastLoginAt" to FieldValue.serverTimestamp(),
                "createdAt" to FieldValue.serverTimestamp(),
                "updatedAt" to FieldValue.serverTimestamp()
            )
            firebaseUser.email?.takeIf { it.isNotBlank() }?.let { userPayload["email"] = it }
            normalizedMobile?.let { userPayload["mobileNumber"] = it }
            resolvedReferrerId?.let { userPayload["referredByUserId"] = it }

            val profilePayload = mutableMapOf<String, Any>(
                "userId" to uid,
                "displayName" to cleanName,
                "country" to "Bangladesh",
                "preferredLanguage" to preferredLanguage,
                "dailyXp" to 0L,
                "weeklyXp" to 0L,
                "referralXp" to 0L,
                "totalXp" to 0L,
                "currentLevel" to 1,
                "quizzesCompleted" to 0,
                "winStreak" to 0,
                "createdAt" to FieldValue.serverTimestamp(),
                "updatedAt" to FieldValue.serverTimestamp()
            )
            firebaseUser.photoUrl?.toString()?.takeIf { it.length <= 500 }?.let {
                profilePayload["avatarUrl"] = it
            }
            normalizedMobile?.let {
                profilePayload["mobileNumberMasked"] = AppConstants.maskMobileNumber(it)
            }

            val refIndexPayload = mapOf(
                "code" to generatedCode,
                "ownerUserId" to uid,
                "active" to true,
                "createdAt" to FieldValue.serverTimestamp()
            )

            // Commit account & profile first so downstream security checks see users/{uid}
            val batch = db.batch()
            batch.set(db.collection(FirestoreCollections.USERS).document(uid), userPayload)
            batch.set(db.collection(FirestoreCollections.USER_PROFILES).document(uid), profilePayload)
            batch.set(db.collection(FirestoreCollections.REFERRAL_CODES).document(generatedCode), refIndexPayload)
            batch.commit().await()

            if (resolvedReferrerId != null && cleanRefCode != null) {
                val referralPayload = mapOf(
                    "referrerUserId" to resolvedReferrerId,
                    "referredUserId" to uid,
                    "referralCodeUsed" to cleanRefCode,
                    "referredMobileVerified" to false,
                    "validQuizzesCompleted" to 0,
                    "validationDaysRequired" to AppConstants.REFERRAL_VALIDATION_DAYS,
                    "status" to "pending",
                    "createdAt" to FieldValue.serverTimestamp(),
                    "updatedAt" to FieldValue.serverTimestamp()
                )
                db.collection(FirestoreCollections.REFERRALS).document("ref_$uid").set(referralPayload).await()
            }

            Result.success(Unit)
        } catch (t: Throwable) {
            Result.failure(handleFirestoreError(t, OperationType.WRITE, "${FirestoreCollections.USERS}/$uid", auth))
        }
    }

    suspend fun recordLoginTimestamp(uid: String, email: String?): Result<Unit> {
        return try {
            val updates = mutableMapOf<String, Any>(
                "lastLoginAt" to FieldValue.serverTimestamp(),
                "updatedAt" to FieldValue.serverTimestamp()
            )
            email?.takeIf { it.isNotBlank() }?.let { updates["email"] = it }
            db.collection(FirestoreCollections.USERS).document(uid).update(updates).await()
            Result.success(Unit)
        } catch (t: Throwable) {
            Result.failure(handleFirestoreError(t, OperationType.UPDATE, "${FirestoreCollections.USERS}/$uid", auth))
        }
    }

    suspend fun updateProfile(
        uid: String,
        displayName: String,
        avatarUrl: String?,
        bio: String?,
        preferredLanguage: String
    ): Result<Unit> {
        val cleanDisplay = displayName.trim()
        if (cleanDisplay.length !in 2..80) {
            return Result.failure(IllegalArgumentException("Display name must be between 2 and 80 characters."))
        }
        val cleanBio = bio?.trim()?.take(200)
        val safeAvatar = avatarUrl?.takeIf { it.isNotBlank() && it.length <= 500 }

        return try {
            val updates = mutableMapOf<String, Any>(
                "displayName" to cleanDisplay,
                "preferredLanguage" to preferredLanguage,
                "updatedAt" to FieldValue.serverTimestamp()
            )
            if (safeAvatar != null) updates["avatarUrl"] = safeAvatar
            if (cleanBio != null) updates["bio"] = cleanBio

            db.collection(FirestoreCollections.USER_PROFILES).document(uid)
                .set(updates, SetOptions.merge())
                .await()

            db.collection(FirestoreCollections.USERS).document(uid)
                .update(
                    mapOf(
                        "fullName" to cleanDisplay,
                        "updatedAt" to FieldValue.serverTimestamp()
                    )
                ).await()
            Result.success(Unit)
        } catch (t: Throwable) {
            Result.failure(
                handleFirestoreError(t, OperationType.UPDATE, "${FirestoreCollections.USER_PROFILES}/$uid", auth)
            )
        }
    }
}
