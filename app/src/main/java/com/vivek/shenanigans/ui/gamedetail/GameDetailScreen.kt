package com.vivek.shenanigans.ui.gamedetail

import android.content.Intent
import androidx.browser.customtabs.CustomTabsIntent
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.OpenInBrowser
import androidx.compose.material.icons.filled.Share
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.core.net.toUri
import androidx.lifecycle.viewmodel.compose.viewModel
import com.vivek.shenanigans.data.model.GameResult

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun GameDetailScreen(
    gameId: String,
    onBack: () -> Unit,
    vm: GameDetailViewModel = viewModel(),
) {
    val state by vm.uiState.collectAsState()
    val context = LocalContext.current
    val game = state.game ?: return

    var scoreInput by rememberSaveable { mutableStateOf(state.scoreText) }
    // Sync input field when state changes (e.g. after first composition)
    if (state.played && scoreInput.isBlank() && state.scoreText.isNotBlank()) {
        scoreInput = state.scoreText
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("${game.emoji}  ${game.name}") },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back")
                    }
                },
                actions = {
                    IconButton(onClick = {
                        val uri = game.url.toUri()
                        runCatching {
                            CustomTabsIntent.Builder().build().launchUrl(context, uri)
                        }.onFailure {
                            context.startActivity(Intent(Intent.ACTION_VIEW, uri))
                        }
                    }) {
                        Icon(Icons.Default.OpenInBrowser, contentDescription = "Open game")
                    }
                },
            )
        },
    ) { innerPadding ->
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp),
        ) {
            item {
                Text(
                    text = game.description,
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }

            item {
                TodayCard(
                    played = state.played,
                    scoreInput = scoreInput,
                    onScoreInputChange = { scoreInput = it },
                    onMarkPlayed = { vm.markPlayed(scoreInput) },
                    onMarkUnplayed = {
                        vm.markUnplayed()
                        scoreInput = ""
                    },
                    onShare = {
                        val shareText = scoreInput.ifBlank { game.name }
                        val sendIntent = Intent(Intent.ACTION_SEND).apply {
                            type = "text/plain"
                            putExtra(Intent.EXTRA_TEXT, shareText)
                        }
                        context.startActivity(Intent.createChooser(sendIntent, "Share result"))
                    },
                )
            }

            if (state.history.isNotEmpty()) {
                item {
                    Text(
                        text = "History",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.SemiBold,
                    )
                    HorizontalDivider(modifier = Modifier.padding(top = 4.dp))
                }
                items(state.history.filter { it.played }, key = { it.id }) { result ->
                    HistoryItem(result)
                }
            }
        }
    }
}

@Composable
private fun TodayCard(
    played: Boolean,
    scoreInput: String,
    onScoreInputChange: (String) -> Unit,
    onMarkPlayed: () -> Unit,
    onMarkUnplayed: () -> Unit,
    onShare: () -> Unit,
) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(
            containerColor = if (played)
                MaterialTheme.colorScheme.secondaryContainer
            else
                MaterialTheme.colorScheme.surfaceVariant,
        ),
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Text(
                text = "Today",
                style = MaterialTheme.typography.labelMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
            Spacer(modifier = Modifier.height(8.dp))

            OutlinedTextField(
                value = scoreInput,
                onValueChange = onScoreInputChange,
                modifier = Modifier.fillMaxWidth(),
                label = { Text("Paste your score / result") },
                placeholder = { Text("e.g. Wordle 1,234 4/6\n⬛🟨🟩...") },
                minLines = 3,
                maxLines = 8,
                textStyle = MaterialTheme.typography.bodyMedium.copy(fontFamily = FontFamily.Monospace),
            )

            Spacer(modifier = Modifier.height(12.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                if (!played) {
                    Button(
                        onClick = onMarkPlayed,
                        modifier = Modifier.weight(1f),
                    ) {
                        Text("Mark as Played")
                    }
                } else {
                    FilledTonalButton(
                        onClick = onShare,
                        modifier = Modifier.weight(1f),
                    ) {
                        Icon(
                            Icons.Default.Share,
                            contentDescription = null,
                            modifier = Modifier.padding(end = 6.dp),
                        )
                        Text("Share")
                    }
                    FilledTonalButton(
                        onClick = onMarkPlayed,
                        modifier = Modifier.weight(1f),
                    ) {
                        Text("Update")
                    }
                }
            }

            if (played) {
                Spacer(modifier = Modifier.height(4.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.End,
                ) {
                    FilledTonalButton(onClick = onMarkUnplayed) {
                        Text("Undo — mark unplayed")
                    }
                }
            }
        }
    }
}

@Composable
private fun HistoryItem(result: GameResult) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 6.dp),
    ) {
        Text(
            text = result.date,
            style = MaterialTheme.typography.labelSmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
        if (result.scoreText.isNotBlank()) {
            Text(
                text = result.scoreText,
                style = MaterialTheme.typography.bodySmall.copy(fontFamily = FontFamily.Monospace),
                modifier = Modifier.padding(top = 2.dp),
            )
        } else {
            Text(
                text = "Played",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.secondary,
            )
        }
    }
}
