package com.example.core.error

import android.util.Log
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestoreException
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.map
import org.json.JSONArray
import org.json.JSONObject

enum class OperationType(val wireValue: String) {
    CREATE("create"),
    UPDATE("update"),
    DELETE("delete"),
    LIST("list"),
    GET("get"),
    WRITE("write")
}

sealed interface UiState<out T> {
    data object Loading : UiState<Nothing>
    data class Success<T>(val data: T) : UiState<T>
    data class Error(val message: String, val cause: Throwable? = null) : UiState<Nothing>
}

class FirestoreOperationException(
    val structuredJson: String,
    message: String,
    cause: Throwable
) : RuntimeException(message, cause)

fun handleFirestoreError(
    error: Throwable,
    operationType: OperationType,
    path: String,
    auth: FirebaseAuth? = null
): FirestoreOperationException {
    if (error is CancellationException) throw error
    if (error is FirestoreOperationException) return error

    val currentUser = auth?.currentUser
    val providerArray = JSONArray()
    currentUser?.providerData?.forEach { info ->
        providerArray.put(
            JSONObject().apply {
                put("providerId", info.providerId)
                put("displayName", info.displayName ?: JSONObject.NULL)
                put("email", info.email ?: JSONObject.NULL)
                put("photoUrl", info.photoUrl?.toString() ?: JSONObject.NULL)
            }
        )
    }

    val authInfoJson = JSONObject().apply {
        put("userId", currentUser?.uid ?: JSONObject.NULL)
        put("email", currentUser?.email ?: JSONObject.NULL)
        put("emailVerified", currentUser?.isEmailVerified ?: false)
        put("isAnonymous", currentUser?.isAnonymous ?: false)
        put("tenantId", currentUser?.tenantId ?: JSONObject.NULL)
        put("providerInfo", providerArray)
    }

    val rawMessage = error.message ?: "Unknown Firestore error"
    val errorJson = JSONObject().apply {
        put("error", rawMessage)
        put("operationType", operationType.wireValue)
        put("path", path)
        put("authInfo", authInfoJson)
    }.toString()

    runCatching { Log.e("FirestoreError", "ERROR: $errorJson", error) }

    val userFriendlyMessage = when (error) {
        is FirebaseFirestoreException -> when (error.code) {
            FirebaseFirestoreException.Code.PERMISSION_DENIED ->
                "Access denied for this action. Please confirm your account status and sign-in."
            FirebaseFirestoreException.Code.UNAVAILABLE ->
                "Network unavailable. Changes will sync or can be retried once online."
            FirebaseFirestoreException.Code.NOT_FOUND ->
                "Requested record could not be found."
            FirebaseFirestoreException.Code.FAILED_PRECONDITION ->
                "Precondition not met for this operation."
            else -> rawMessage
        }
        else -> rawMessage
    }

    return FirestoreOperationException(
        structuredJson = errorJson,
        message = userFriendlyMessage,
        cause = error
    )
}

fun <T> Flow<T>.asUiState(
    operationType: OperationType = OperationType.LIST,
    path: String,
    auth: FirebaseAuth? = null
): Flow<UiState<T>> {
    return this
        .map<T, UiState<T>> { UiState.Success(it) }
        .catch { throwable ->
            if (throwable is CancellationException) throw throwable
            val wrapped = handleFirestoreError(throwable, operationType, path, auth)
            emit(UiState.Error(wrapped.message ?: "Firestore operation failed", wrapped))
        }
}
