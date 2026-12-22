package com.vivek.shenanigans.notifications

import android.content.Context
import androidx.work.CoroutineWorker
import androidx.work.WorkerParameters
import com.vivek.shenanigans.data.db.AppDatabase
import com.vivek.shenanigans.domain.ALL_GAMES
import kotlinx.coroutines.flow.first
import java.time.LocalDate

class DailyReminderWorker(
    context: Context,
    params: WorkerParameters,
) : CoroutineWorker(context, params) {

    override suspend fun doWork(): Result {
        val today = LocalDate.now().toString()
        val dao = AppDatabase.getInstance(applicationContext).gameResultDao()
        val results = dao.getResultsForDate(today).first()
        val playedIds = results.filter { it.played }.map { it.gameId }.toSet()
        val unplayed = ALL_GAMES.filter { it.id !in playedIds }.map { it.name }
        NotificationHelper.showDailyReminder(applicationContext, unplayed)
        return Result.success()
    }
}
