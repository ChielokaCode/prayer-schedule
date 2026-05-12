package com.example.audioscheduler

import android.content.Intent
import android.net.Uri
import android.os.Bundle
import android.widget.*
import androidx.appcompat.app.AppCompatActivity
import com.example.audioscheduler.model.ScheduleItem
import java.util.*

class MainActivity : AppCompatActivity() {

    private lateinit var container: LinearLayout
    private lateinit var activateBtn: Button

    private lateinit var deactivateBtn: Button

    private var currentItem: ScheduleItem? = null

    private val scheduleList = mutableListOf(
        ScheduleItem("Joyful Mystery", 1, 6, 0),
        ScheduleItem("Luminous Mystery", 2, 9, 0),
        ScheduleItem("Sorrowful Mystery", 3, 12, 0),
        ScheduleItem("Divine Mercy", 4, 15, 0),
        ScheduleItem("Glorious Mystery", 5, 16, 0)
    )

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        val scroll = ScrollView(this)
        val mainLayout = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(24, 24, 24, 24)
        }

        container = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
        }


        activateBtn = Button(this).apply {
            text = "Activate Daily Schedule"
        }

        deactivateBtn = Button(this).apply {
            text = "Deactivate All Schedules"
        }

        mainLayout.addView(container)
        mainLayout.addView(activateBtn)
        mainLayout.addView(deactivateBtn)
        scroll.addView(mainLayout)

        setContentView(scroll)

        loadSavedAudios()
        loadSavedTimes()
        buildUI()

        activateBtn.setOnClickListener {
            activateSchedules()
        }

        deactivateBtn.setOnClickListener {
            deactivateAllSchedules()
        }
    }

    private fun buildUI() {
        container.removeAllViews()

        scheduleList.forEach { item ->

            val card = LinearLayout(this).apply {
                orientation = LinearLayout.VERTICAL
                setPadding(24, 24, 24, 24)
                setBackgroundColor(0xFFFFFFFF.toInt())

                val params = LinearLayout.LayoutParams(
                    LinearLayout.LayoutParams.MATCH_PARENT,
                    LinearLayout.LayoutParams.WRAP_CONTENT
                )
                params.setMargins(0, 0, 0, 24)
                layoutParams = params
            }

            val title = TextView(this).apply {
                text = item.name
                textSize = 18f
            }

            val timePicker = TimePicker(this).apply {
                setIs24HourView(true)
                hour = item.hour
                minute = item.minute
            }

            // 🔒 Load lock state
            val isLocked = loadLockState(item)

            timePicker.isEnabled = !isLocked

            timePicker.setOnTimeChangedListener { _, h, m ->
                if (!isLocked) {
                    item.hour = h
                    item.minute = m
                    saveTime(item)
                }
            }

            val lockBtn = Button(this).apply {
                text = if (isLocked) "🔓 Unlock Time" else "🔒 Lock Time"

                setOnClickListener {
                    val currentlyLocked = loadLockState(item)

                    saveLockState(item, !currentlyLocked)

                    buildUI() // refresh UI
                }
            }

            val status = TextView(this).apply {
                text = if (item.audioUri != null) {
                    val fileName = getFileName(Uri.parse(item.audioUri))
                    "Audio Selected - $fileName"
                } else {
                    "No audio ❌"
                }

                textSize = 14f
                setPadding(0, 8, 0, 8)
            }

            val btn = Button(this).apply {
                text = "Select Audio"
                setOnClickListener { pickAudioForItem(item) }
            }

            card.addView(title)
            card.addView(timePicker)
            card.addView(lockBtn)
            card.addView(status)
            card.addView(btn)

            container.addView(card)
        }
    }

    private fun pickAudioForItem(item: ScheduleItem) {
        currentItem = item

        val intent = Intent(Intent.ACTION_OPEN_DOCUMENT).apply {
            type = "audio/*"
            addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
            addFlags(Intent.FLAG_GRANT_PERSISTABLE_URI_PERMISSION)
        }

        startActivityForResult(intent, 2001)
    }

    override fun onActivityResult(requestCode: Int, resultCode: Int, data: Intent?) {
        if (requestCode == 2001 && resultCode == RESULT_OK) {

            val uri = data?.data

            uri?.let {
                contentResolver.takePersistableUriPermission(
                    it,
                    Intent.FLAG_GRANT_READ_URI_PERMISSION
                )

                currentItem?.audioUri = it.toString()
                saveAudio(currentItem!!)
                buildUI()
            }
        }
        super.onActivityResult(requestCode, resultCode, data)
    }

    private fun activateSchedules() {

        scheduleList.forEach { item ->

            if (item.audioUri != null) {

                val calendar = Calendar.getInstance().apply {
                    set(Calendar.HOUR_OF_DAY, item.hour)
                    set(Calendar.MINUTE, item.minute)
                    set(Calendar.SECOND, 0)

                    if (before(Calendar.getInstance())) {
                        add(Calendar.DAY_OF_MONTH, 1)
                    }
                }

                Scheduler.schedule(
                    this,
                    item.id,
                    calendar.timeInMillis,
                    item.audioUri!!
                )
            }
        }

        Toast.makeText(this, "Schedules Activated", Toast.LENGTH_LONG).show()
    }

    private fun saveAudio(item: ScheduleItem) {
        val prefs = getSharedPreferences("audio_prefs", MODE_PRIVATE)
        prefs.edit().putString(item.name, item.audioUri).apply()
    }

    private fun loadSavedAudios() {
        val prefs = getSharedPreferences("audio_prefs", MODE_PRIVATE)
        scheduleList.forEach {
            it.audioUri = prefs.getString(it.name, null)
        }
    }

    private fun saveTime(item: ScheduleItem) {
        val prefs = getSharedPreferences("time_prefs", MODE_PRIVATE)
        prefs.edit()
            .putInt("${item.name}_hour", item.hour)
            .putInt("${item.name}_minute", item.minute)
            .apply()
    }

    private fun loadSavedTimes() {
        val prefs = getSharedPreferences("time_prefs", MODE_PRIVATE)

        scheduleList.forEach {
            it.hour = prefs.getInt("${it.name}_hour", it.hour)
            it.minute = prefs.getInt("${it.name}_minute", it.minute)
        }
    }

    // 🔒 SAVE LOCK STATE
    private fun saveLockState(item: ScheduleItem, locked: Boolean) {
        val prefs = getSharedPreferences("lock_prefs", MODE_PRIVATE)
        prefs.edit().putBoolean("${item.name}_locked", locked).apply()
    }

    // 🔓 LOAD LOCK STATE
    private fun loadLockState(item: ScheduleItem): Boolean {
        val prefs = getSharedPreferences("lock_prefs", MODE_PRIVATE)
        return prefs.getBoolean("${item.name}_locked", false)
    }

    private fun getFileName(uri: Uri): String {
        var name = "unknown.mp3"

        val cursor = contentResolver.query(uri, null, null, null, null)
        cursor?.use {
            val nameIndex = it.getColumnIndex(android.provider.OpenableColumns.DISPLAY_NAME)
            if (it.moveToFirst() && nameIndex != -1) {
                name = it.getString(nameIndex)
            }
        }

        return name
    }

    private fun deactivateAllSchedules() {

        val alarmManager = getSystemService(ALARM_SERVICE) as android.app.AlarmManager

        scheduleList.forEach { item ->

            val intent = Intent(this, AlarmReceiver::class.java)

            val pendingIntent = android.app.PendingIntent.getBroadcast(
                this,
                item.id, // ✅ same ID used when scheduling
                intent,
                android.app.PendingIntent.FLAG_UPDATE_CURRENT or android.app.PendingIntent.FLAG_IMMUTABLE
            )

            alarmManager.cancel(pendingIntent)
        }

        Toast.makeText(this, "All schedules deactivated", Toast.LENGTH_LONG).show()
    }
}