package com.vivek.shenanigans.data.db

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import com.vivek.shenanigans.data.model.GameResult
import kotlinx.coroutines.flow.Flow

@Dao
interface GameResultDao {

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsert(result: GameResult)

    @Query("SELECT * FROM game_results WHERE date = :date ORDER BY gameId ASC")
    fun getResultsForDate(date: String): Flow<List<GameResult>>

    @Query("SELECT * FROM game_results WHERE gameId = :gameId ORDER BY date DESC")
    fun getHistoryForGame(gameId: String): Flow<List<GameResult>>

    @Query("SELECT * FROM game_results WHERE gameId = :gameId AND date = :date LIMIT 1")
    suspend fun getResult(gameId: String, date: String): GameResult?

    @Query("SELECT * FROM game_results WHERE gameId = :gameId AND played = 1 ORDER BY date DESC")
    fun getPlayedResultsForGame(gameId: String): Flow<List<GameResult>>

    @Query("DELETE FROM game_results WHERE gameId = :gameId AND date = :date")
    suspend fun deleteResult(gameId: String, date: String)
}
