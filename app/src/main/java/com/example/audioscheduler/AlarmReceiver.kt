package com.example.audioscheduler

import android.app.AlarmManager
import android.content.*

class AlarmReceiver : BroadcastReceiver() {

    override fun onReceive(context: Context, intent: Intent) {

        val uri = intent.getStringExtra("audio_uri")
        val originalTime = intent.getLongExtra("time", 0)
        val id = intent.getIntExtra("id", 0)

        // 🔊 Play audio
        val serviceIntent = Intent(context, AudioService::class.java)
        serviceIntent.putExtra("audio_uri", uri)

        context.startForegroundService(serviceIntent)

        // 🔁 Schedule next day
        val nextTime = originalTime + AlarmManager.INTERVAL_DAY

        Scheduler.schedule(context, id, nextTime, uri!!)
    }
}