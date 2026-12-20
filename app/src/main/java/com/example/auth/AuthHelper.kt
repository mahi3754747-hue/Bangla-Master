package com.example.auth

import android.app.Activity
import android.content.Context
import android.content.ContextWrapper
import android.util.Log
import androidx.credentials.ClearCredentialStateRequest
import androidx.credentials.CredentialManager
import androidx.credentials.CustomCredential
import androidx.credentials.GetCredentialRequest
import androidx.credentials.exceptions.GetCredentialCancellationException
import com.google.android.libraries.identity.googleid.GetGoogleIdOption
import com.google.android.libraries.identity.googleid.GetSignInWithGoogleOption
import com.google.android.libraries.identity.googleid.GoogleIdTokenCredential
import com.google.android.libraries.identity.googleid.GoogleIdTokenCredential.Companion.TYPE_GOOGLE_ID_TOKEN_CREDENTIAL
import com.google.firebase.Firebase
import com.google.firebase.auth.GoogleAuthProvider
import com.google.firebase.auth.OAuthProvider
import com.google.firebase.auth.auth
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.NonCancellable
import kotlinx.coroutines.launch
import kotlinx.coroutines.tasks.await
import kotlinx.coroutines.withContext

tailrec fun Context?.findActivity(): Activity? = when (this) {
    is Activity -> this
    is ContextWrapper -> baseContext.findActivity()
    else -> null
}

private fun resolveWebClientId(context: Context): String? {
    val resId = context.resources.getIdentifier(
        "default_web_client_id",
        "string",
        context.packageName
    )
    if (resId == 0) return null
    return try {
        context.getString(resId).takeIf { it.isNotBlank() }
    } catch (_: Exception) {
        null
    }
}

private fun isLikelyConfigError(message: String?): Boolean {
    val lower = message?.lowercase().orEmpty()
    if (lower.isBlank()) return false
    return listOf("28444", "developer", "whitelist", "not configured", "signature", "sha-1", "sha1", "code 10", "code: 10")
        .any { lower.contains(it) }
}

fun checkPendingGoogleAuthResult(
    onAuthSuccess: () -> Unit,
    onAuthError: (String) -> Unit
) {
    try {
        val pending = Firebase.auth.pendingAuthResult ?: return
        pending
            .addOnSuccessListener { onAuthSuccess() }
            .addOnFailureListener { e ->
                Log.e("Auth", "Pending Google browser sign-in failed", e)
                onAuthError(e.localizedMessage ?: "Google লগইন সম্পন্ন হয়নি।")
            }
    } catch (e: Exception) {
        Log.w("Auth", "checkPendingGoogleAuthResult failed: ${e.message}")
    }
}

fun attemptAutoSignIn(
    context: Context,
    credentialManager: CredentialManager,
    onAuthSuccess: () -> Unit,
    onUnauthenticated: () -> Unit,
    scope: CoroutineScope
) {
    if (Firebase.auth.currentUser != null) {
        onAuthSuccess()
        return
    }
    val activity = context.findActivity() ?: run {
        onUnauthenticated()
        return
    }
    val clientId = resolveWebClientId(context) ?: run {
        onUnauthenticated()
        return
    }
    val googleIdOption = GetGoogleIdOption.Builder()
        .setFilterByAuthorizedAccounts(true)
        .setServerClientId(clientId)
        .setAutoSelectEnabled(true)
        .build()
    val request = GetCredentialRequest.Builder()
        .addCredentialOption(googleIdOption)
        .build()
    scope.launch {
        try {
            val cred = credentialManager.getCredential(activity, request).credential
            if (cred is CustomCredential && cred.type == TYPE_GOOGLE_ID_TOKEN_CREDENTIAL) {
                val token = GoogleIdTokenCredential.createFrom(cred.data).idToken
                Firebase.auth.signInWithCredential(GoogleAuthProvider.getCredential(token, null)).await()
                onAuthSuccess()
            } else {
                onUnauthenticated()
            }
        } catch (e: CancellationException) {
            throw e
        } catch (_: Exception) {
            onUnauthenticated()
        }
    }
}

/**
 * Browser-based Firebase Google OAuth sign-in.
 * Works on ANY signed APK (including GitHub Actions builds) because it does not depend on local keystore SHA-1.
 */
fun onGoogleBrowserSignInClicked(
    context: Context,
    onAuthSuccess: () -> Unit,
    onAuthError: (String) -> Unit
) {
    val activity = context.findActivity() ?: run {
        onAuthError("Unable to launch Google Sign-In without an Activity context")
        return
    }
    try {
        val provider = OAuthProvider.newBuilder("google.com")
            .addCustomParameter("prompt", "select_account")
            .build()
        Firebase.auth.startActivityForSignInWithProvider(activity, provider)
            .addOnSuccessListener {
                onAuthSuccess()
            }
            .addOnFailureListener { e ->
                Log.e("Auth", "Browser Google Sign-In failed", e)
                onAuthError(
                    "Google লগইন ব্যর্থ হয়েছে: ${e.localizedMessage ?: "ইন্টারনেট চেক করে আবার চেষ্টা করুন।"}"
                )
            }
    } catch (e: Exception) {
        Log.e("Auth", "Failed to start Browser Google Sign-In", e)
        onAuthError("Google লগইন চালু করা যায়নি: ${e.localizedMessage ?: "Unknown error"}")
    }
}

fun onGoogleSignInClicked(
    context: Context,
    credentialManager: CredentialManager,
    onAuthSuccess: () -> Unit,
    onAuthError: (String) -> Unit,
    scope: CoroutineScope,
    onAuthCancelled: () -> Unit = {}
) {
    val activity = context.findActivity() ?: run {
        onAuthError("Unable to launch Google Sign-In without an Activity context")
        return
    }
    val clientId = resolveWebClientId(context)
    if (clientId == null) {
        // Fallback straight to browser OAuth when web client resource is missing
        onGoogleBrowserSignInClicked(context, onAuthSuccess, onAuthError)
        return
    }
    val signInOption = GetSignInWithGoogleOption.Builder(serverClientId = clientId).build()
    val request = GetCredentialRequest.Builder()
        .addCredentialOption(signInOption)
        .build()
    scope.launch {
        try {
            val cred = credentialManager.getCredential(activity, request).credential
            if (cred is CustomCredential && cred.type == TYPE_GOOGLE_ID_TOKEN_CREDENTIAL) {
                val token = GoogleIdTokenCredential.createFrom(cred.data).idToken
                Firebase.auth.signInWithCredential(GoogleAuthProvider.getCredential(token, null)).await()
                onAuthSuccess()
            } else {
                onGoogleBrowserSignInClicked(context, onAuthSuccess, onAuthError)
            }
        } catch (e: GetCredentialCancellationException) {
            Log.w("Auth", "Google Sign-In flow cancelled or rejected: ${e.message}", e)
            if (isLikelyConfigError(e.message)) {
                onGoogleBrowserSignInClicked(context, onAuthSuccess, onAuthError)
            } else {
                onAuthCancelled()
                onAuthError("লগইন সম্পন্ন হয়নি। নিচের 'Browser দিয়ে Google Login' বাটনে চাপ দিয়ে লগইন করুন।")
            }
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            Log.e("Auth", "Native Google Sign-In failed, falling back to browser OAuth", e)
            onGoogleBrowserSignInClicked(context, onAuthSuccess, onAuthError)
        }
    }
}

fun signOutUser(
    credentialManager: CredentialManager,
    scope: CoroutineScope,
    onSignOutComplete: () -> Unit = {}
) {
    scope.launch {
        withContext(NonCancellable) {
            try {
                credentialManager.clearCredentialState(ClearCredentialStateRequest())
            } catch (e: Exception) {
                Log.w("Auth", "Failed to clear credential state: ${e.message}")
            } finally {
                Firebase.auth.signOut()
                onSignOutComplete()
            }
        }
    }
}
