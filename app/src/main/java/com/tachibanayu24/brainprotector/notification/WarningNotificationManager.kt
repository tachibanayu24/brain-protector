package com.tachibanayu24.brainprotector.notification

import android.app.NotificationChannel
import android.app.NotificationManager
import android.content.Context
import android.os.Build
import androidx.core.app.NotificationCompat
import com.tachibanayu24.brainprotector.R
import kotlin.random.Random

/**
 * ブロック時の警告通知を管理
 */
class WarningNotificationManager(private val context: Context) {

    private val notificationManager =
        context.getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager

    private var lastNotificationTime = 0L
    private val notificationCooldown = 3000L // 3秒間は連続通知しない

    companion object {
        private const val CHANNEL_ID = "brain_protector_warning"
        private const val NOTIFICATION_ID = 1001
    }

    init {
        createNotificationChannel()
    }

    /**
     * 通知チャンネルを作成
     */
    private fun createNotificationChannel() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val name = context.getString(R.string.notification_channel_name)
            val description = context.getString(R.string.notification_channel_description)
            val importance = NotificationManager.IMPORTANCE_HIGH

            val channel = NotificationChannel(CHANNEL_ID, name, importance).apply {
                this.description = description
                enableVibration(true)
                vibrationPattern = longArrayOf(0, 200, 100, 200)
            }

            notificationManager.createNotificationChannel(channel)
        }
    }

    /**
     * 警告通知を表示
     * @param blockerName ブロックしたブロッカーの名前
     */
    fun showWarning(blockerName: String) {
        val currentTime = System.currentTimeMillis()

        // クールダウン中は通知しない
        if (currentTime - lastNotificationTime < notificationCooldown) {
            return
        }
        lastNotificationTime = currentTime

        val messages = context.resources.getStringArray(R.array.warning_messages)
        val randomMessage = messages[Random.nextInt(messages.size)]

        val notification = NotificationCompat.Builder(context, CHANNEL_ID)
            .setSmallIcon(R.drawable.ic_notification)
            .setContentTitle(context.getString(R.string.notification_title))
            .setContentText(randomMessage)
            .setStyle(NotificationCompat.BigTextStyle().bigText(randomMessage))
            .setPriority(NotificationCompat.PRIORITY_HIGH)
            .setAutoCancel(true)
            .setVibrate(longArrayOf(0, 200, 100, 200))
            .build()

        notificationManager.notify(NOTIFICATION_ID, notification)
    }
}
