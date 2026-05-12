package com.example.audioscheduler.model

data class ScheduleItem(
    val name: String,
    val id: Int,
    var hour: Int,
    var minute: Int,
    var audioUri: String? = null
)