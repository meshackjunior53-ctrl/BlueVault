package com.example.messages

import android.app.Notification
import android.content.Context
import android.content.Intent
import android.provider.Settings
import android.service.notification.NotificationListenerService
import android.service.notification.StatusBarNotification
import android.util.Log
import androidx.core.app.NotificationManagerCompat
import com.example.data.BlueVaultDatabase
import com.example.data.MoneyRepository
import com.example.data.UserPreferencesRepository
import com.example.util.KenyanMessageParser
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.cancel
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch

private const val TAG = "MessageListenerSvc"

class MessageNotificationListenerService : NotificationListenerService() {

    private val serviceScope = CoroutineScope(SupervisorJob() + Dispatchers.IO)

    override fun onNotificationPosted(sbn: StatusBarNotification?) {
        val notification = sbn?.notification ?: return
        if (sbn.packageName == packageName) return

        val extras = notification.extras ?: return
        val title = extras.getCharSequence(Notification.EXTRA_TITLE)?.toString().orEmpty()
        val bigText = extras.getCharSequence(Notification.EXTRA_BIG_TEXT)?.toString().orEmpty()
        val text = extras.getCharSequence(Notification.EXTRA_TEXT)?.toString().orEmpty()
        val subText = extras.getCharSequence(Notification.EXTRA_SUB_TEXT)?.toString().orEmpty()

        val bodyCandidate = when {
            bigText.length >= text.length && bigText.isNotBlank() -> bigText
            text.isNotBlank() -> text
            else -> subText
        }
        if (bodyCandidate.isBlank()) return

        val parsed = KenyanMessageParser.parseSingle(
            rawMessage = bodyCandidate,
            senderHint = title,
        ) ?: return

        val postTime = sbn.postTime.takeIf { it > 0L } ?: System.currentTimeMillis()
        serviceScope.launch {
            try {
                val prefs = UserPreferencesRepository(applicationContext).preferencesFlow.first()
                if (!prefs.autoUpdateFromMessages) return@launch

                val repository = MoneyRepository(BlueVaultDatabase.getInstance(applicationContext))
                val inserted = repository.importParsedMessage(
                    parsed = parsed,
                    preferredAccountId = prefs.autoImportAccountId,
                    timestampMillis = postTime,
                )
                if (inserted) {
                    Log.d(TAG, "Auto-logged message transaction: ${parsed.title} (${parsed.referenceCode})")
                }
            } catch (e: Exception) {
                Log.e(TAG, "Failed to auto-log message notification", e)
            }
        }
    }

    override fun onDestroy() {
        serviceScope.cancel()
        super.onDestroy()
    }

    companion object {
        fun isNotificationAccessEnabled(context: Context): Boolean {
            return try {
                NotificationManagerCompat.getEnabledListenerPackages(context)
                    .contains(context.packageName)
            } catch (_: Exception) {
                false
            }
        }

        fun openNotificationAccessSettings(context: Context) {
            val intent = Intent(Settings.ACTION_NOTIFICATION_LISTENER_SETTINGS).apply {
                addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            }
            context.startActivity(intent)
        }
    }
}
