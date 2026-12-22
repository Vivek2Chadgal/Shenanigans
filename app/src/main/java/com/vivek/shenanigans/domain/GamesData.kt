package com.vivek.shenanigans.domain

import com.vivek.shenanigans.data.model.Game

// Update URLs below if any are wrong. The game resets at midnight local time by default.
val ALL_GAMES: List<Game> = listOf(
    Game(
        id = "wordle",
        name = "Wordle",
        emoji = "\uD83D\uDFE9",
        url = "https://www.nytimes.com/games/wordle/index.html",
        description = "Guess the 5-letter word in 6 tries.",
    ),
    Game(
        id = "minute_cryptic",
        name = "Minute Cryptic",
        emoji = "\uD83D\uDD0D",
        url = "https://www.minutecryptic.com",
        description = "One cryptic crossword clue per day.",
    ),
    Game(
        id = "krillion",
        name = "Krillion",
        emoji = "\uD83D\uDCA1",
        url = "https://krillion.com",          // TODO: verify this URL
        description = "Daily Krillion puzzle.",
    ),
    Game(
        id = "jinxed",
        name = "Jinxed",
        emoji = "\uD83E\uDDE7",
        url = "https://jinxed.app",            // TODO: verify this URL
        description = "Daily Jinxed puzzle.",
    ),
)
