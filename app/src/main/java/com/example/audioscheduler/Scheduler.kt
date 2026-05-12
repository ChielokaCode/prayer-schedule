package com.example.audioscheduler

import android.app.*
import android.content.*

object Scheduler {

    fun schedule(context: Context, id: Int, time: Long, uri: String) {

        val intent = Intent(context, AlarmReceiver::class.java)
        intent.putExtra("audio_uri", uri)
        intent.putExtra("time", time)
        intent.putExtra("id", id)

        val pendingIntent = PendingIntent.getBroadcast(
            context,
            id, // ✅ stable ID
            intent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )

        val alarmManager = context.getSystemService(Context.ALARM_SERVICE) as AlarmManager

        // 🔥 Cancel old alarm first
        alarmManager.cancel(pendingIntent)

        // ✅ Schedule new one
        alarmManager.setExactAndAllowWhileIdle(
            AlarmManager.RTC_WAKEUP,
            time,
            pendingIntent
        )
    }
}