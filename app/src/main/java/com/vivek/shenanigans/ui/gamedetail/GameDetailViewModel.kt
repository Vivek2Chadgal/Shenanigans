package com.vivek.shenanigans.ui.gamedetail

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.viewModelScope
import com.vivek.shenanigans.data.model.Game
import com.vivek.shenanigans.data.model.GameResult
import com.vivek.shenanigans.data.repository.GameRepository
import com.vivek.shenanigans.domain.ALL_GAMES
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import java.time.LocalDate

data class GameDetailUiState(
    val game: Game? = null,
    val todayResult: GameResult? = null,
    val history: List<GameResult> = emptyList(),
    val today: String = "",
) {
    val played: Boolean get() = todayResult?.played == true
    val scoreText: String get() = todayResult?.scoreText ?: ""
}

class GameDetailViewModel(
    app: Application,
    savedState: SavedStateHandle,
) : AndroidViewModel(app) {

    private val gameId: String = checkNotNull(savedState["gameId"])
    private val repo = GameRepository(app)
    private val today = LocalDate.now().toString()

    val game: Game? = ALL_GAMES.find { it.id == gameId }

    val uiState = combine(
        repo.getResultsForDate(today),
        repo.getHistoryForGame(gameId),
    ) { todayResults, history ->
        GameDetailUiState(
            game = game,
            todayResult = todayResults.find { it.gameId == gameId },
            history = history,
            today = today,
        )
    }.stateIn(
        viewModelScope,
        SharingStarted.WhileSubscribed(5_000),
        GameDetailUiState(game = game, today = today),
    )

    fun markPlayed(scoreText: String) {
        viewModelScope.launch {
            repo.markPlayed(gameId, today, scoreText)
        }
    }

    fun markUnplayed() {
        viewModelScope.launch {
            repo.markUnplayed(gameId, today)
        }
    }
}
