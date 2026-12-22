package com.vivek.shenanigans.data.model

data class Game(
    val id: String,
    val name: String,
    val emoji: String,
    val url: String,
    val description: String,
    // Hour (0-23, local time) when the daily puzzle resets
    val resetHour: Int = 0,
)
