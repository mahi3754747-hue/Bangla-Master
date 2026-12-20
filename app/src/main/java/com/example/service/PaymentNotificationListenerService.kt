package com.example.service

import android.app.Notification
import android.content.ComponentName
import android.content.Context
import android.provider.Settings
import android.service.notification.NotificationListenerService
import android.service.notification.StatusBarNotification
import android.util.Log
import com.example.R
import com.example.data.AdminConfig
import com.example.data.PaymentSmsParser
import com.example.isFirebaseReady
import com.google.firebase.Firebase
import com.google.firebase.auth.auth
import com.google.firebase.firestore.FieldValue
import com.google.firebase.firestore.FirebaseFirestore
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.cancel
import kotlinx.coroutines.launch
import kotlinx.coroutines.tasks.await

/**
 * Google Play-compliant opt-in listener that watches notifications on an Admin's device
 * (no restricted READ_SMS/RECEIVE_SMS permissions required). When a bKash/Nagad/Rocket
 * payment confirmation arrives and the signed-in user is an Admin, the parsed TrxID is
 * automatically uploaded to /paymentSmsInbox/{trxId} in Firestore for instant verification.
 */
class PaymentNotificationListenerService : NotificationListenerService() {

    private val serviceScope = CoroutineScope(SupervisorJob() + Dispatchers.IO)

    override fun onNotificationPosted(sbn: StatusBarNotification?) {
        val notification = sbn?.notification ?: return
        val pkg = sbn.packageName.orEmpty().lowercase()

        // Fast filter: only inspect messaging / mobile banking apps
        val looksRelevantPkg = listOf(
            "messaging", "mms", "sms", "bkash", "nagad", "dbbl", "rocket", "upay", "whatsapp", "google.android.apps.messaging", "samsung.android.messaging"
        ).any { pkg.contains(it) }
        if (!looksRelevantPkg) return

        val extras = notification.extras ?: return
        val title = extras.getCharSequence(Notification.EXTRA_TITLE)?.toString().orEmpty()
        val text = extras.getCharSequence(Notification.EXTRA_BIG_TEXT)?.toString()
            ?: extras.getCharSequence(Notification.EXTRA_TEXT)?.toString().orEmpty()
        if (text.isBlank()) return

        val parsed = PaymentSmsParser.parse("$title $text", sourceHint = "$pkg $title") ?: return
        if (!isFirebaseReady(applicationContext)) return

        val user = try {
            Firebase.auth.currentUser
        } catch (_: Exception) {
            null
        } ?: return

        val email = AdminConfig.normalizeEmail(user.email)
        val prefs = getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
        if (!prefs.getBoolean(KEY_AUTO_SYNC_ENABLED, true)) return

        serviceScope.launch {
            try {
                val dbId = getString(R.string.firestore_database_id)
                val db = FirebaseFirestore.getInstance(dbId)
                val isAuthorizedAdmin = AdminConfig.isOwnerEmail(email) || (
                    email.isNotBlank() &&
                        db.collection("adminRoles").document(email).get().await()
                            .let { it.exists() && it.getBoolean("active") == true }
                    )
                if (!isAuthorizedAdmin) return@launch

                val ref = db.collection("paymentSmsInbox").document(parsed.trxId)
                val snap = ref.get().await()
                if (!snap.exists()) {
                    ref.set(
                        mapOf(
                            "trxId" to parsed.trxId,
                            "method" to parsed.method,
                            "amount" to parsed.amount,
                            "senderNumber" to parsed.senderNumber,
                            "rawMessage" to parsed.rawMessage,
                            "claimed" to false,
                            "claimedByUid" to "",
                            "uploadedByEmail" to email,
                            "createdAt" to FieldValue.serverTimestamp(),
                            "updatedAt" to FieldValue.serverTimestamp()
                        )
                    ).await()
                    Log.i(TAG, "Auto-uploaded payment SMS TrxID=${parsed.trxId} (${parsed.method} ৳${parsed.amount})")
                }
            } catch (e: Exception) {
                Log.w(TAG, "Auto SMS upload skipped/failed for ${parsed.trxId}: ${e.message}")
            }
        }
    }

    override fun onDestroy() {
        serviceScope.cancel()
        super.onDestroy()
    }

    companion object {
        private const val TAG = "PaymentSmsSync"
        private const val PREFS_NAME = "bm_payment_sync_prefs"
        private const val KEY_AUTO_SYNC_ENABLED = "auto_sync_enabled"

        fun isPermissionEnabled(context: Context): Boolean {
            val flat = Settings.Secure.getString(context.contentResolver, "enabled_notification_listeners").orEmpty()
            val target = ComponentName(context, PaymentNotificationListenerService::class.java).flattenToString()
            return flat.contains(target) || flat.contains(context.packageName)
        }

        fun isAutoSyncEnabled(context: Context): Boolean =
            context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
                .getBoolean(KEY_AUTO_SYNC_ENABLED, true)

        fun setAutoSyncEnabled(context: Context, enabled: Boolean) {
            context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
                .edit()
                .putBoolean(KEY_AUTO_SYNC_ENABLED, enabled)
                .apply()
        }
    }
}
