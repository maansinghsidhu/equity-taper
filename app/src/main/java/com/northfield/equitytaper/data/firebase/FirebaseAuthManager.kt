package com.northfield.equitytaper.data.firebase

import android.content.Context
import androidx.credentials.CredentialManager
import androidx.credentials.GetCredentialRequest
import com.google.android.libraries.identity.googleid.GetGoogleIdOption
import com.google.android.libraries.identity.googleid.GoogleIdTokenCredential
import com.google.firebase.FirebaseApp
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.FirebaseUser
import com.google.firebase.auth.GoogleAuthProvider
import com.northfield.equitytaper.BuildConfig
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.tasks.await

data class AuthAccountState(
    val isFirebaseConfigured: Boolean = false,
    val isSignedIn: Boolean = false,
    val uid: String? = null,
    val displayName: String? = null,
    val email: String? = null,
    val statusNote: String? = null,
)

class FirebaseAuthManager(
    private val context: Context,
) {
    private val _authState = MutableStateFlow(readCurrentState())
    val authState: StateFlow<AuthAccountState> = _authState.asStateFlow()

    private fun getTenantAuth(): FirebaseAuth? {
        if (FirebaseApp.getApps(context).isEmpty()) return null
        return runCatching {
            FirebaseAuth.getInstance().apply {
                setTenantId(BuildConfig.FIREBASE_TENANT_ID)
            }
        }.getOrNull()
    }

    private fun readCurrentState(): AuthAccountState {
        val auth = getTenantAuth() ?: return AuthAccountState(
            isFirebaseConfigured = false,
            statusNote = "Offline local mode (Firebase optional).",
        )
        return toAccountState(auth.currentUser)
    }

    private fun toAccountState(user: FirebaseUser?): AuthAccountState =
        AuthAccountState(
            isFirebaseConfigured = true,
            isSignedIn = user != null,
            uid = user?.uid,
            displayName = user?.displayName,
            email = user?.email,
            statusNote = if (user != null) {
                "Signed in to tenant ${BuildConfig.FIREBASE_TENANT_ID}"
            } else {
                "Optional cloud sync ready when signed in."
            },
        )

    suspend fun signInWithGoogle(activityContext: Context): Result<AuthAccountState> {
        val auth = getTenantAuth()
        val webClientIdRes = activityContext.resources.getIdentifier(
            "default_web_client_id",
            "string",
            activityContext.packageName,
        )
        val webClientId = if (webClientIdRes != 0) activityContext.getString(webClientIdRes) else ""

        return when {
            auth == null -> {
                val state = AuthAccountState(
                    isFirebaseConfigured = false,
                    statusNote = "Firebase not provisioned in this build; local storage active.",
                )
                _authState.value = state
                Result.failure(IllegalStateException(state.statusNote))
            }
            webClientId.isBlank() -> {
                val msg = "Google Web OAuth Client ID not configured in google-services.json yet."
                _authState.value = readCurrentState().copy(statusNote = msg)
                Result.failure(IllegalStateException(msg))
            }
            else -> performCredentialSignIn(activityContext, auth, webClientId)
        }
    }

    private suspend fun performCredentialSignIn(
        activityContext: Context,
        auth: FirebaseAuth,
        webClientId: String,
    ): Result<AuthAccountState> = runCatching {
        val googleIdOption = GetGoogleIdOption.Builder()
            .setFilterByAuthorizedAccounts(false)
            .setServerClientId(webClientId)
            .build()
        val request = GetCredentialRequest.Builder()
            .addCredentialOption(googleIdOption)
            .build()
        val credentialManager = CredentialManager.create(activityContext)
        val result = credentialManager.getCredential(activityContext, request)
        val googleCred = GoogleIdTokenCredential.createFrom(result.credential.data)
        val firebaseCred = GoogleAuthProvider.getCredential(googleCred.idToken, null)
        val authResult = auth.signInWithCredential(firebaseCred).await()
        val updated = toAccountState(authResult.user)
        _authState.value = updated
        updated
    }.onFailure { err ->
        _authState.value = readCurrentState().copy(
            statusNote = err.localizedMessage ?: "Sign-in canceled or unavailable.",
        )
    }

    fun signOut() {
        getTenantAuth()?.signOut()
        _authState.value = readCurrentState().copy(statusNote = "Signed out.")
    }

    fun refreshState() {
        _authState.value = readCurrentState()
    }
}
