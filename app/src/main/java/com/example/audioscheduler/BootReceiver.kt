package com.example.audioscheduler

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import com.example.audioscheduler.model.ScheduleItem
import java.util.*

class BootReceiver : BroadcastReceiver() {

    override fun onReceive(context: Context, intent: Intent?) {

        if (intent?.action == Intent.ACTION_BOOT_COMPLETED) {

            val scheduleList = listOf(
                ScheduleItem("Joyful Mystery", 1, 6, 0),
                ScheduleItem("Luminous Mystery", 2, 9, 0),
                ScheduleItem("Sorrowful Mystery", 3, 12, 0),
                ScheduleItem("Divine Mercy", 4, 15, 0),
                ScheduleItem("Glorious Mystery", 5, 16, 0)
            )

            val audioPrefs = context.getSharedPreferences("audio_prefs", Context.MODE_PRIVATE)
            val timePrefs = context.getSharedPreferences("time_prefs", Context.MODE_PRIVATE)

            scheduleList.forEach { item ->

                // 🔊 restore audio
                val audioUri = audioPrefs.getString(item.name, null)
                item.audioUri = audioUri

                // ⏰ restore time
                item.hour = timePrefs.getInt("${item.name}_hour", item.hour)
                item.minute = timePrefs.getInt("${item.name}_minute", item.minute)

                if (audioUri != null) {

                    val calendar = Calendar.getInstance().apply {
                        set(Calendar.HOUR_OF_DAY, item.hour)
                        set(Calendar.MINUTE, item.minute)
                        set(Calendar.SECOND, 0)

                        if (before(Calendar.getInstance())) {
                            add(Calendar.DAY_OF_MONTH, 1)
                        }
                    }

                    Scheduler.schedule(
                        context,
                        item.id,
                        calendar.timeInMillis,
                        audioUri
                    )
                }
            }
        }
    }
}