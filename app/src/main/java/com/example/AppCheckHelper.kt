package com.example

import android.content.Context
import android.content.Intent
import android.os.SystemClock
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

// Prevent hammering Firebase App Check / reCAPTCHA Enterprise and triggering "Too many attempts."
private const val MIN_FORCE_REFRESH_INTERVAL_MS = 30_000L
private const val RATE_LIMIT_BACKOFF_MS = 60_000L

@Volatile
private var lastAppCheckDiagnostic: String = "Not initialized"

@Volatile
private var lastForceRefreshElapsedMs: Long = 0L

@Volatile
private var rateLimitedUntilElapsedMs: Long = 0L

fun getAppCheckDiagnostic(): String = lastAppCheckDiagnostic

fun isAppCheckRateLimited(): Boolean = SystemClock.elapsedRealtime() < rateLimitedUntilElapsedMs

fun markAppCheckRateLimitedIfNeeded(rawError: String?) {
    val msg = rawError.orEmpty()
    if (msg.contains("too many attempts", ignoreCase = true) ||
        (msg.contains("app check", ignoreCase = true) && (msg.contains("quota", ignoreCase = true) || msg.contains("429")))
    ) {
        rateLimitedUntilElapsedMs = SystemClock.elapsedRealtime() + RATE_LIMIT_BACKOFF_MS
        lastAppCheckDiagnostic = "Rate limited (wait ${appCheckCooldownRemainingSeconds()}s)"
    }
}

fun appCheckCooldownRemainingSeconds(): Int {
    val remMs = rateLimitedUntilElapsedMs - SystemClock.elapsedRealtime()
    return if (remMs <= 0L) 0 else ((remMs + 999L) / 1000L).toInt()
}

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
                appContext.getString(R.string.recaptcha_site_key).takeIf { it.isNotBlank() }
            }.getOrNull() ?: runCatching {
                val resId = appContext.resources.getIdentifier(
                    RECAPTCHA_SITE_KEY_RES,
                    "string",
                    appContext.packageName
                )
                if (resId != 0) appContext.getString(resId).takeIf { it.isNotBlank() } else null
            }.getOrNull()

            if (siteKey != null) {
                appCheck.installAppCheckProviderFactory(
                    RecaptchaAppCheckProviderFactory.getInstance(siteKey)
                )
                // Let the SDK manage token refresh lazily on demand so startup never triggers throttling.
                appCheck.setTokenAutoRefreshEnabled(true)
                lastAppCheckDiagnostic = "reCAPTCHA App Check active"
                Log.d(TAG, "RecaptchaAppCheckProviderFactory installed cleanly.")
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
 * Safely fetches the cached Firebase App Check token first, and only force-refreshes once per cooldown
 * window to avoid triggering reCAPTCHA / App Check "Too many attempts." rate-limit lockouts.
 */
fun tryRefreshAppCheckTokenAsync(forceRefresh: Boolean = false, onDone: (Boolean, String) -> Unit) {
    try {
        val now = SystemClock.elapsedRealtime()
        if (now < rateLimitedUntilElapsedMs) {
            val sec = appCheckCooldownRemainingSeconds()
            lastAppCheckDiagnostic = "Rate limited (wait ${sec}s)"
            onDone(false, lastAppCheckDiagnostic)
            return
        }

        val shouldForce = forceRefresh && (now - lastForceRefreshElapsedMs >= MIN_FORCE_REFRESH_INTERVAL_MS)
        if (shouldForce) {
            lastForceRefreshElapsedMs = now
        }

        val appCheck = FirebaseAppCheck.getInstance()
        appCheck.getAppCheckToken(shouldForce)
            .addOnSuccessListener { result ->
                val ok = result.token.isNotBlank()
                lastAppCheckDiagnostic = if (ok) "App Check token ready" else "App Check token empty"
                if (ok) rateLimitedUntilElapsedMs = 0L
                onDone(ok, lastAppCheckDiagnostic)
            }
            .addOnFailureListener { err ->
                val msg = err.localizedMessage ?: err.javaClass.simpleName
                if (msg.contains("too many attempts", ignoreCase = true) ||
                    msg.contains("quota", ignoreCase = true) ||
                    msg.contains("429")
                ) {
                    rateLimitedUntilElapsedMs = SystemClock.elapsedRealtime() + RATE_LIMIT_BACKOFF_MS
                }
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
