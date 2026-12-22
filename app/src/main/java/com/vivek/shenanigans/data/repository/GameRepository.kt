package com.vivek.shenanigans.data.repository

import android.content.Context
import com.vivek.shenanigans.data.db.AppDatabase
import com.vivek.shenanigans.data.model.GameResult
import kotlinx.coroutines.flow.Flow

class GameRepository(context: Context) {
    private val dao = AppDatabase.getInstance(context).gameResultDao()

    fun getResultsForDate(date: String): Flow<List<GameResult>> =
        dao.getResultsForDate(date)

    fun getHistoryForGame(gameId: String): Flow<List<GameResult>> =
        dao.getHistoryForGame(gameId)

    suspend fun getResult(gameId: String, date: String): GameResult? =
        dao.getResult(gameId, date)

    suspend fun saveResult(result: GameResult) = dao.upsert(result)

    suspend fun markPlayed(gameId: String, date: String, scoreText: String) {
        val existing = dao.getResult(gameId, date)
        dao.upsert(
            existing?.copy(played = true, scoreText = scoreText)
                ?: GameResult(gameId = gameId, date = date, played = true, scoreText = scoreText)
        )
    }

    suspend fun markUnplayed(gameId: String, date: String) {
        val existing = dao.getResult(gameId, date) ?: return
        dao.upsert(existing.copy(played = false, scoreText = ""))
    }
}
