package com.example.core

import android.Manifest
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.os.Build
import androidx.core.app.NotificationCompat
import androidx.core.app.NotificationManagerCompat
import androidx.core.content.ContextCompat
import com.example.MainActivity
import com.example.R

const val SM_GYAN_REMINDER_CHANNEL_ID = "sm_gyan_revision_reminders"
const val SM_GYAN_REMINDER_NOTIFICATION_ID = 4102
const val EXTRA_REMINDER_LANG = "extra_reminder_lang"

class RevisionReminderReceiver : BroadcastReceiver() {
    override fun onReceive(context: Context, intent: Intent?) {
        val isHindi = intent?.getStringExtra(EXTRA_REMINDER_LANG) == "HI"
        ensureReminderChannel(context, isHindi)

        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            val granted = ContextCompat.checkSelfPermission(
                context,
                Manifest.permission.POST_NOTIFICATIONS
            ) == PackageManager.PERMISSION_GRANTED
            if (!granted) return
        }

        val launchIntent = Intent(context, MainActivity::class.java).apply {
            flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP
        }
        val contentPendingIntent = PendingIntent.getActivity(
            context,
            0,
            launchIntent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )

        val title = if (isHindi) {
            "SM GYAN रिवीज़न समय 📚"
        } else {
            "SM GYAN Revision Time 📚"
        }
        val body = if (isHindi) {
            "आज का 5-प्रश्न चैलेंज पूरा करें और अपनी स्ट्रीक जारी रखें!"
        } else {
            "Complete today's 5-question challenge and keep your study streak going!"
        }

        val notification = NotificationCompat.Builder(context, SM_GYAN_REMINDER_CHANNEL_ID)
            .setSmallIcon(R.mipmap.ic_launcher)
            .setContentTitle(title)
            .setContentText(body)
            .setStyle(NotificationCompat.BigTextStyle().bigText(body))
            .setPriority(NotificationCompat.PRIORITY_DEFAULT)
            .setAutoCancel(true)
            .setContentIntent(contentPendingIntent)
            .build()

        runCatching {
            NotificationManagerCompat.from(context).notify(SM_GYAN_REMINDER_NOTIFICATION_ID, notification)
        }
    }
}

fun ensureReminderChannel(context: Context, isHindi: Boolean) {
    if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
        val name = if (isHindi) "अध्ययन व रिवीज़न रिमाइंडर" else "Study & Revision Reminders"
        val description = if (isHindi) {
            "दैनिक 5-प्रश्न चैलेंज और अध्याय रिवीज़न के लिए स्थानीय सूचनाएँ।"
        } else {
            "Local reminders for the daily 5-question challenge and chapter revision."
        }
        val channel = NotificationChannel(
            SM_GYAN_REMINDER_CHANNEL_ID,
            name,
            NotificationManager.IMPORTANCE_DEFAULT
        ).apply {
            this.description = description
        }
        val manager = context.getSystemService(NotificationManager::class.java)
        manager?.createNotificationChannel(channel)
    }
}
