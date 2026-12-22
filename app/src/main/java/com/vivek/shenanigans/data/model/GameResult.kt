package com.vivek.shenanigans.data.model

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "game_results")
data class GameResult(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val gameId: String,
    // Date in "yyyy-MM-dd" format, e.g. "2024-12-22"
    val date: String,
    val played: Boolean = false,
    // Raw score/result text the user pastes (e.g. the Wordle emoji grid)
    val scoreText: String = "",
)
