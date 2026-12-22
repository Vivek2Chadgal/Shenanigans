package com.vivek.shenanigans.ui.home

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.vivek.shenanigans.data.model.Game
import com.vivek.shenanigans.data.model.GameResult
import com.vivek.shenanigans.data.repository.GameRepository
import com.vivek.shenanigans.domain.ALL_GAMES
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import java.time.LocalDate

data class GameWithStatus(
    val game: Game,
    val result: GameResult?,
) {
    val played: Boolean get() = result?.played == true
    val scoreText: String get() = result?.scoreText ?: ""
}

data class HomeUiState(
    val today: String = "",
    val games: List<GameWithStatus> = emptyList(),
) {
    val playedCount: Int get() = games.count { it.played }
    val totalCount: Int get() = games.size
}

class HomeViewModel(app: Application) : AndroidViewModel(app) {
    private val repo = GameRepository(app)
    private val today = LocalDate.now().toString()

    val uiState = repo.getResultsForDate(today)
        .map { results ->
            val resultMap = results.associateBy { it.gameId }
            HomeUiState(
                today = today,
                games = ALL_GAMES.map { game ->
                    GameWithStatus(game = game, result = resultMap[game.id])
                },
            )
        }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), HomeUiState(today = today))
}
