package com.example.data.repository

import com.example.core.config.AppConstants
import com.example.core.config.FirestoreCollections
import com.example.core.error.OperationType
import com.example.core.error.handleFirestoreError
import com.example.domain.model.Wallet
import com.example.domain.model.WithdrawalRequest
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.DocumentSnapshot
import com.google.firebase.firestore.FieldValue
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.Query
import kotlinx.coroutines.channels.awaitClose
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.callbackFlow
import kotlinx.coroutines.tasks.await
import java.util.UUID

class WalletWithdrawalRepository(
    private val db: FirebaseFirestore,
    private val auth: FirebaseAuth = FirebaseAuth.getInstance()
) {
    private val est = DocumentSnapshot.ServerTimestampBehavior.ESTIMATE

    fun observeWallet(uid: String): Flow<Wallet?> = callbackFlow {
        val reg = db.collection(FirestoreCollections.WALLETS).document(uid)
            .addSnapshotListener { d, err ->
                if (err != null) {
                    close(handleFirestoreError(err, OperationType.GET, "${FirestoreCollections.WALLETS}/$uid", auth))
                    return@addSnapshotListener
                }
                val wallet = d?.takeIf { it.exists() }?.let { snap ->
                    Wallet(
                        id = snap.id,
                        userId = snap.getString("userId") ?: uid,
                        cashRewardsPaisa = snap.getLong("cashRewardsPaisa") ?: 0L,
                        referralCommissionPaisa = snap.getLong("referralCommissionPaisa") ?: 0L,
                        pendingBalancePaisa = snap.getLong("pendingBalancePaisa") ?: 0L,
                        availableBalancePaisa = snap.getLong("availableBalancePaisa") ?: 0L,
                        totalWithdrawnPaisa = snap.getLong("totalWithdrawnPaisa") ?: 0L,
                        currency = snap.getString("currency") ?: AppConstants.CURRENCY_CODE,
                        frozen = snap.getBoolean("frozen") ?: false,
                        createdAt = snap.getTimestamp("createdAt", est),
                        updatedAt = snap.getTimestamp("updatedAt", est)
                    )
                }
                trySend(wallet)
            }
        awaitClose { reg.remove() }
    }

    fun observeUserWithdrawals(uid: String): Flow<List<WithdrawalRequest>> = callbackFlow {
        val reg = db.collection(FirestoreCollections.WITHDRAWALS)
            .whereEqualTo("userId", uid)
            .orderBy("createdAt", Query.Direction.DESCENDING)
            .addSnapshotListener { snap, err ->
                if (err != null) {
                    close(handleFirestoreError(err, OperationType.LIST, FirestoreCollections.WITHDRAWALS, auth))
                    return@addSnapshotListener
                }
                val list = snap?.documents.orEmpty().map { d ->
                    WithdrawalRequest(
                        id = d.id,
                        userId = d.getString("userId") ?: uid,
                        amountPaisa = d.getLong("amountPaisa") ?: 0L,
                        method = d.getString("method") ?: "bkash",
                        paymentNumber = d.getString("paymentNumber").orEmpty(),
                        status = d.getString("status") ?: "pending",
                        transactionId = d.getString("transactionId"),
                        reviewedByAdminId = d.getString("reviewedByAdminId"),
                        reviewNote = d.getString("reviewNote"),
                        paidAt = d.getTimestamp("paidAt", est),
                        createdAt = d.getTimestamp("createdAt", est),
                        updatedAt = d.getTimestamp("updatedAt", est)
                    )
                }
                trySend(list)
            }
        awaitClose { reg.remove() }
    }

    suspend fun submitWithdrawalRequest(
        uid: String,
        wallet: Wallet?,
        minWithdrawalPaisa: Long,
        amountTaka: Long,
        method: String,
        paymentNumber: String
    ): Result<Unit> {
        if (wallet == null) {
            return Result.failure(IllegalStateException("Wallet is initialized upon verified reward or commission credit."))
        }
        if (wallet.frozen) {
            return Result.failure(IllegalStateException("Your wallet is currently frozen pending security review."))
        }
        val cleanMethod = method.trim().lowercase()
        if (cleanMethod !in listOf("bkash", "nagad")) {
            return Result.failure(IllegalArgumentException("Withdrawal method must be bKash or Nagad."))
        }
        val cleanNumber = paymentNumber.trim().replace(Regex("[\\s\\-]"), "")
        if (!AppConstants.isValidBangladeshPaymentNumber(cleanNumber)) {
            return Result.failure(IllegalArgumentException("Enter a valid Bangladesh bKash/Nagad number (01XXXXXXXXX)."))
        }
        val amountPaisa = amountTaka * 100L
        val effectiveMin = maxOf(minWithdrawalPaisa, AppConstants.DEFAULT_MIN_WITHDRAWAL_PAISA)
        if (amountPaisa < effectiveMin) {
            return Result.failure(
                IllegalArgumentException("Minimum withdrawal amount is ${AppConstants.formatBdt(effectiveMin)}.")
            )
        }
        if (amountPaisa > wallet.availableBalancePaisa) {
            return Result.failure(
                IllegalArgumentException("Insufficient available balance (${AppConstants.formatBdt(wallet.availableBalancePaisa)}).")
            )
        }

        val withdrawalId = "wd_${UUID.randomUUID().toString().replace("-", "").take(18)}"
        val payload = mapOf(
            "userId" to uid,
            "amountPaisa" to amountPaisa,
            "method" to cleanMethod,
            "paymentNumber" to cleanNumber,
            "status" to "pending",
            "createdAt" to FieldValue.serverTimestamp(),
            "updatedAt" to FieldValue.serverTimestamp()
        )
        return try {
            db.collection(FirestoreCollections.WITHDRAWALS).document(withdrawalId).set(payload).await()
            Result.success(Unit)
        } catch (t: Throwable) {
            Result.failure(
                handleFirestoreError(t, OperationType.CREATE, "${FirestoreCollections.WITHDRAWALS}/$withdrawalId", auth)
            )
        }
    }
}
