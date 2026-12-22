package com.example

import android.content.Context
import android.content.Intent
import android.util.Log
import com.google.firebase.FirebaseApp
import com.google.firebase.appcheck.FirebaseAppCheck
import com.google.firebase.appcheck.debug.DebugAppCheckProviderFactory
import com.google.firebase.appcheck.recaptcha.RecaptchaAppCheckProviderFactory

private const val TAG = "AppCheckInit"

private const val DEBUG_TOKEN_EXTRA = "FIREBASE_APPCHECK_DEBUG_TOKEN"
private const val DEBUG_STORE_PREFIX = "com.google.firebase.appcheck.debug.store."
private const val DEBUG_SECRET_KEY = "com.google.firebase.appcheck.debug.DEBUG_SECRET"
private const val RECAPTCHA_SITE_KEY_RES = "recaptcha_site_key"

@Volatile
private var lastAppCheckDiagnostic: String = "Not initialized"

fun getAppCheckDiagnostic(): String = lastAppCheckDiagnostic

fun isFirebaseReady(context: Context): Boolean = try {
    val appCtx = context.applicationContext
    FirebaseApp.getApps(appCtx).isNotEmpty() || FirebaseApp.initializeApp(appCtx) != null
} catch (e: Exception) {
    Log.w(TAG, "FirebaseApp is not configured in this build.", e)
    false
} catch (e: LinkageError) {
    Log.w(TAG, "FirebaseApp linkage unavailable in this build.", e)
    false
}

fun configureAppCheck(context: Context, intent: Intent?) {
    try {
        val appContext = context.applicationContext
        if (!isFirebaseReady(appContext)) {
            lastAppCheckDiagnostic = "FirebaseApp not initialized"
            Log.w(TAG, "Skipping App Check setup: FirebaseApp not initialized.")
            return
        }

        val appCheck = FirebaseAppCheck.getInstance()
        if (BuildConfig.DEBUG) {
            val debugToken = intent?.getStringExtra(DEBUG_TOKEN_EXTRA)

            if (!debugToken.isNullOrEmpty()) {
                val persistenceKey = FirebaseApp.getInstance().persistenceKey
                val prefs = appContext.getSharedPreferences(
                    "$DEBUG_STORE_PREFIX$persistenceKey",
                    Context.MODE_PRIVATE
                )
                // Must use synchronous commit() so secret is saved before DebugAppCheckProviderFactory reads it.
                prefs.edit()
                    .putString(DEBUG_SECRET_KEY, debugToken)
                    .commit()
                Log.d(TAG, "App Check debug secret configured successfully.")
            } else {
                Log.w(TAG, "No debug token found in Intent extra.")
            }

            appCheck.installAppCheckProviderFactory(
                DebugAppCheckProviderFactory.getInstance()
            )
            appCheck.setTokenAutoRefreshEnabled(true)
            lastAppCheckDiagnostic = "DebugAppCheckProviderFactory active"
            Log.d(TAG, lastAppCheckDiagnostic)
        } else {
            val siteKey = runCatching {
                appContext.getString(R.string.recaptcha_site_key)
            }.getOrNull()?.takeIf { it.isNotBlank() } ?: run {
                val resId = appContext.resources.getIdentifier(
                    RECAPTCHA_SITE_KEY_RES,
                    "string",
                    appContext.packageName
                )
                if (resId != 0) appContext.getString(resId).takeIf { it.isNotBlank() } else null
            }

            if (siteKey != null) {
                appCheck.installAppCheckProviderFactory(
                    RecaptchaAppCheckProviderFactory.getInstance(siteKey)
                )
                appCheck.setTokenAutoRefreshEnabled(true)
                lastAppCheckDiagnostic = "reCAPTCHA App Check installed"
                Log.d(TAG, "RecaptchaAppCheckProviderFactory installed.")
                // Warm up token asynchronously so first AI Coach message has a valid attestation token.
                appCheck.getAppCheckToken(false)
                    .addOnSuccessListener {
                        lastAppCheckDiagnostic = "reCAPTCHA App Check token ready"
                        Log.d(TAG, lastAppCheckDiagnostic)
                    }
                    .addOnFailureListener { err ->
                        lastAppCheckDiagnostic = "reCAPTCHA token error: ${err.localizedMessage ?: err.javaClass.simpleName}"
                        Log.e(TAG, lastAppCheckDiagnostic, err)
                    }
            } else {
                lastAppCheckDiagnostic = "recaptcha_site_key missing in release build"
                Log.e(TAG, lastAppCheckDiagnostic)
            }
        }
    } catch (e: Exception) {
        lastAppCheckDiagnostic = "App Check init failed: ${e.localizedMessage ?: e.javaClass.simpleName}"
        Log.e(TAG, "Failed to initialize Firebase App Check", e)
    }
}

/**
 * Attempts to obtain or force-refresh the current Firebase App Check token before retrying AI requests.
 * Returns true if a non-empty token was obtained.
 */
fun tryRefreshAppCheckTokenAsync(forceRefresh: Boolean = true, onDone: (Boolean, String) -> Unit) {
    try {
        val appCheck = FirebaseAppCheck.getInstance()
        appCheck.getAppCheckToken(forceRefresh)
            .addOnSuccessListener { result ->
                val ok = result.token.isNotBlank()
                lastAppCheckDiagnostic = if (ok) "App Check token refreshed" else "App Check token empty"
                onDone(ok, lastAppCheckDiagnostic)
            }
            .addOnFailureListener { err ->
                val msg = err.localizedMessage ?: err.javaClass.simpleName
                lastAppCheckDiagnostic = "App Check token failed: $msg"
                Log.w(TAG, lastAppCheckDiagnostic, err)
                onDone(false, msg)
            }
    } catch (e: Exception) {
        val msg = e.localizedMessage ?: e.javaClass.simpleName
        lastAppCheckDiagnostic = "App Check error: $msg"
        onDone(false, msg)
    }
}

