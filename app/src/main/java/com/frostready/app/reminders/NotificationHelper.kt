package com.frostready.app.reminders

import android.Manifest
import android.app.Notification
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.net.Uri
import android.os.Build
import android.provider.Settings
import com.frostready.app.MainActivity
import com.frostready.app.R
import com.frostready.app.core.AppPreferencesStore
import com.frostready.app.core.LocaleHelper

/**
 * Manages offline notification channels, permission checks, safe deep-link intents,
 * posting, and cancellation without logging user content or using implicit intents.
 */
open class NotificationHelper(private val context: Context) {

    private val appContext: Context = context.applicationContext
    private val manager: NotificationManager? =
        appContext.getSystemService(Context.NOTIFICATION_SERVICE) as? NotificationManager

    private fun localizedContext(): Context =
        LocaleHelper.wrapContext(appContext, AppPreferencesStore(appContext).getLocaleMode())

    fun ensureChannels() {
        if (Build.VERSION.SDK_INT < Build.VERSION_CODES.O) return
        val nm = manager ?: return
        val resCtx = localizedContext()
        val dueChannel = NotificationChannel(
            CHANNEL_DUE,
            resCtx.getString(R.string.notif_channel_due_name),
            NotificationManager.IMPORTANCE_DEFAULT
        ).apply {
            description = resCtx.getString(R.string.notif_channel_due_desc)
            enableLights(true)
        }
        val overdueChannel = NotificationChannel(
            CHANNEL_OVERDUE,
            resCtx.getString(R.string.notif_channel_overdue_name),
            NotificationManager.IMPORTANCE_HIGH
        ).apply {
            description = resCtx.getString(R.string.notif_channel_overdue_desc)
            enableLights(true)
            enableVibration(true)
        }
        nm.createNotificationChannel(dueChannel)
        nm.createNotificationChannel(overdueChannel)
    }

    open fun hasRuntimePermission(): Boolean {
        if (Build.VERSION.SDK_INT < Build.VERSION_CODES.TIRAMISU) return true
        return appContext.checkSelfPermission(Manifest.permission.POST_NOTIFICATIONS) ==
            PackageManager.PERMISSION_GRANTED
    }

    open fun areNotificationsAllowed(): Boolean {
        if (!hasRuntimePermission()) return false
        val nm = manager ?: return false
        return if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.N) {
            nm.areNotificationsEnabled()
        } else {
            true
        }
    }

    open fun notifyItem(item: ReminderItem): Boolean {
        if (!areNotificationsAllowed()) return false
        val nm = manager ?: return false
        val resCtx = localizedContext()
        ensureChannels()

        val title = when (item.kind) {
            ReminderKind.UPCOMING -> resCtx.getString(R.string.notif_upcoming_title, item.title)
            ReminderKind.DUE_TODAY -> resCtx.getString(R.string.notif_due_today_title, item.title)
            ReminderKind.OVERDUE -> resCtx.getString(R.string.notif_overdue_title, item.title)
            ReminderKind.EXPIRING_SOON -> resCtx.getString(R.string.notif_expiring_title, item.title)
            ReminderKind.EXPIRED -> resCtx.getString(R.string.notif_expired_title, item.title)
        }
        val formattedDate = LocaleHelper.formatDisplayDate(resCtx, item.dateIso)
        val destinationLabel = when (item.targetType) {
            ReminderTargetType.TASK -> resCtx.getString(R.string.tab_checklist)
            ReminderTargetType.SUPPLY -> resCtx.getString(R.string.tab_inventory)
            ReminderTargetType.MAINTENANCE -> resCtx.getString(R.string.tab_maintenance)
        }
        val body = resCtx.getString(R.string.notif_body_due, formattedDate, destinationLabel)
        val channelId = if (item.kind.isUrgent) CHANNEL_OVERDUE else CHANNEL_DUE
        val priority = if (item.kind.isUrgent) Notification.PRIORITY_HIGH else Notification.PRIORITY_DEFAULT
        val deepLinkIntent = createSafeDeepLinkIntent(item.targetType.navTabKey, item.entityId, item.reminderKey)

        return try {
            val builder = buildBaseNotification(channelId, title, body, priority)
                .setContentIntent(deepLinkIntent)
                .addAction(
                    Notification.Action.Builder(
                        null,
                        resCtx.getString(R.string.notif_open_section_action, destinationLabel),
                        deepLinkIntent
                    ).build()
                )
            nm.notify(notificationIdFor(item.reminderKey), builder.build())
            true
        } catch (_: Throwable) {
            false
        }
    }

    open fun notifySummary(count: Int, primaryTabKey: String): Boolean {
        if (count <= 0 || !areNotificationsAllowed()) return false
        val nm = manager ?: return false
        val resCtx = localizedContext()
        ensureChannels()
        val destLabel = when (primaryTabKey) {
            "checklist" -> resCtx.getString(R.string.tab_checklist)
            "supplies", "inventory" -> resCtx.getString(R.string.tab_inventory)
            "maintenance" -> resCtx.getString(R.string.tab_maintenance)
            else -> resCtx.getString(R.string.tab_dashboard)
        }
        val deepLinkIntent = createSafeDeepLinkIntent(primaryTabKey, null, SUMMARY_KEY)
        return try {
            val title = resCtx.getString(R.string.notif_summary_title, count)
            val body = resCtx.getString(R.string.notif_summary_body)
            val builder = buildBaseNotification(CHANNEL_OVERDUE, title, body, Notification.PRIORITY_DEFAULT)
                .setContentIntent(deepLinkIntent)
                .addAction(
                    Notification.Action.Builder(
                        null,
                        resCtx.getString(R.string.notif_open_section_action, destLabel),
                        deepLinkIntent
                    ).build()
                )
            nm.notify(SUMMARY_NOTIFICATION_ID, builder.build())
            true
        } catch (_: Throwable) {
            false
        }
    }

    open fun cancelByKey(reminderKey: String) {
        try {
            manager?.cancel(notificationIdFor(reminderKey))
        } catch (_: Throwable) {
            // Safe no-op
        }
    }

    open fun cancelSummary() {
        try {
            manager?.cancel(SUMMARY_NOTIFICATION_ID)
        } catch (_: Throwable) {
            // Safe no-op
        }
    }

    fun buildAppNotificationSettingsIntent(): Intent {
        return if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            Intent(Settings.ACTION_APP_NOTIFICATION_SETTINGS).apply {
                putExtra(Settings.EXTRA_APP_PACKAGE, appContext.packageName)
            }
        } else {
            Intent(Settings.ACTION_APPLICATION_DETAILS_SETTINGS).apply {
                data = Uri.fromParts("package", appContext.packageName, null)
            }
        }
    }

    private fun buildBaseNotification(
        channelId: String,
        title: String,
        body: String,
        priority: Int
    ): Notification.Builder {
        val builder = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            Notification.Builder(appContext, channelId)
        } else {
            @Suppress("DEPRECATION")
            Notification.Builder(appContext).setPriority(priority)
        }
        return builder
            .setSmallIcon(R.drawable.ic_notification_frost)
            .setContentTitle(title)
            .setContentText(body)
            .setStyle(Notification.BigTextStyle().bigText(body))
            .setAutoCancel(true)
            .setOnlyAlertOnce(true)
            .setVisibility(Notification.VISIBILITY_PRIVATE)
    }

    private fun createSafeDeepLinkIntent(
        tabKey: String,
        entityId: Long?,
        reminderKey: String
    ): PendingIntent {
        // Explicit component only — never implicit broadcast/activity intents
        val intent = Intent(appContext, MainActivity::class.java).apply {
            flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_SINGLE_TOP or Intent.FLAG_ACTIVITY_CLEAR_TOP
            putExtra(EXTRA_NAV_TAB, tabKey)
            if (entityId != null && entityId > 0L) putExtra(EXTRA_ENTITY_ID, entityId)
        }
        val flags = PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        return PendingIntent.getActivity(appContext, notificationIdFor(reminderKey), intent, flags)
    }

    companion object {
        const val CHANNEL_DUE = "frostready_due_reminders"
        const val CHANNEL_OVERDUE = "frostready_overdue_alerts"
        const val EXTRA_NAV_TAB = "extra_nav_tab"
        const val EXTRA_ENTITY_ID = "extra_entity_id"
        private const val SUMMARY_KEY = "frostready_summary"
        private const val SUMMARY_NOTIFICATION_ID = 900_001

        fun notificationIdFor(reminderKey: String): Int =
            (reminderKey.hashCode() and 0x7FFFFFFF).let { if (it == SUMMARY_NOTIFICATION_ID) it + 1 else it }
    }
}
