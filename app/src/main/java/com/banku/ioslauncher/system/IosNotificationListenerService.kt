package com.banku.ioslauncher.system

import android.app.Notification
import android.service.notification.NotificationListenerService
import android.service.notification.StatusBarNotification
import com.banku.ioslauncher.model.NotificationItem
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

class IosNotificationListenerService : NotificationListenerService() {

    override fun onListenerConnected() {
        super.onListenerConnected()
        refreshAllNotifications()
    }

    override fun onNotificationPosted(sbn: StatusBarNotification?) {
        refreshAllNotifications()
    }

    override fun onNotificationRemoved(sbn: StatusBarNotification?) {
        refreshAllNotifications()
    }

    private fun refreshAllNotifications() {
        val pm = packageManager
        val list = try {
            activeNotifications
                ?.filter { sbn ->
                    sbn.packageName != packageName &&
                        (sbn.notification.flags and Notification.FLAG_GROUP_SUMMARY) == 0
                }
                ?.mapNotNull { sbn ->
                    val extras = sbn.notification.extras
                    val title = extras.getCharSequence(Notification.EXTRA_TITLE)?.toString()?.trim().orEmpty()
                    val text = extras.getCharSequence(Notification.EXTRA_TEXT)?.toString()?.trim().orEmpty()
                    if (title.isEmpty() && text.isEmpty()) return@mapNotNull null

                    val appName = try {
                        val ai = pm.getApplicationInfo(sbn.packageName, 0)
                        pm.getApplicationLabel(ai).toString()
                    } catch (_: Throwable) {
                        sbn.packageName.substringAfterLast('.')
                    }

                    NotificationItem(
                        key = sbn.key,
                        packageName = sbn.packageName,
                        appName = appName,
                        title = title.ifEmpty { appName },
                        text = text,
                        postTime = sbn.postTime
                    )
                }
                ?.sortedByDescending { it.postTime }
                ?.take(12)
                ?: emptyList()
        } catch (_: Throwable) {
            emptyList()
        }
        _notifications.value = list
    }

    companion object {
        private val _notifications = MutableStateFlow<List<NotificationItem>>(emptyList())
        val notifications: StateFlow<List<NotificationItem>> = _notifications.asStateFlow()
    }
}
