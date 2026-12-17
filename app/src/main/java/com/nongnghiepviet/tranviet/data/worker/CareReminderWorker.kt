package com.nongnghiepviet.tranviet.data.worker

import android.content.Context
import androidx.hilt.work.HiltWorker
import androidx.work.CoroutineWorker
import androidx.work.WorkerParameters
import com.nongnghiepviet.tranviet.data.datastore.UserPreferences
import com.nongnghiepviet.tranviet.data.local.dao.CareScheduleDao
import com.nongnghiepviet.tranviet.domain.util.DomainCalculators
import dagger.assisted.Assisted
import dagger.assisted.AssistedInject

/**
 * Option B (Zero-Permission) periodic care reminder worker:
 * Checks upcoming/overdue care tasks every 24 hours without requiring POST_NOTIFICATIONS or SCHEDULE_EXACT_ALARM,
 * persisting the daily due count so the Dashboard "Việc hôm nay" widget stays fresh.
 */
@HiltWorker
class CareReminderWorker @AssistedInject constructor(
    @Assisted appContext: Context,
    @Assisted workerParams: WorkerParameters,
    private val careScheduleDao: CareScheduleDao,
    private val userPreferences: UserPreferences
) : CoroutineWorker(appContext, workerParams) {

    override suspend fun doWork(): Result {
        return try {
            val allTasks = careScheduleDao.getAllSnapshot()
            val now = System.currentTimeMillis()
            val dueCount = allTasks.count { task ->
                !task.isArchived && !task.isCompleted && DomainCalculators.daysUntil(task.scheduledDate, now) <= 0
            }
            userPreferences.recordReminderCheck(dueCount, now)
            Result.success()
        } catch (_: Exception) {
            Result.retry()
        }
    }

    companion object {
        const val UNIQUE_WORK_NAME = "tranviet_daily_care_check"
    }
}

