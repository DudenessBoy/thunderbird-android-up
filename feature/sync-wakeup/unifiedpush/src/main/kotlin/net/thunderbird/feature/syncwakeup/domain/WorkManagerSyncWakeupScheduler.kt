package net.thunderbird.feature.syncwakeup.domain

import androidx.work.Constraints
import androidx.work.ExistingWorkPolicy
import androidx.work.NetworkType
import androidx.work.OneTimeWorkRequestBuilder
import androidx.work.WorkManager
import androidx.work.workDataOf
import java.util.concurrent.TimeUnit
import net.thunderbird.components.core.logging.Logger
import net.thunderbird.feature.account.AccountId
import net.thunderbird.feature.syncwakeup.api.SyncWakeupScheduler
import net.thunderbird.feature.syncwakeup.worker.SyncWakeupWorker

internal class WorkManagerSyncWakeupScheduler(
    private val workManager: WorkManager,
    private val logger: Logger,
) : SyncWakeupScheduler {

    private val lastScheduledAt = mutableMapOf<String, Long>()

    override fun schedule(accountId: AccountId) {
        if (!shouldSchedule(accountId)) return

        val request = OneTimeWorkRequestBuilder<SyncWakeupWorker>()
            .setInputData(workDataOf(SyncWakeupWorker.EXTRA_ACCOUNT_ID to accountId.toString()))
            .setConstraints(
                Constraints.Builder()
                    .setRequiredNetworkType(NetworkType.CONNECTED)
                    .build(),
            )
            .setInitialDelay(DEBOUNCE_SECONDS, TimeUnit.SECONDS)
            .addTag(TAG)
            .build()

        workManager.enqueueUniqueWork(uniqueWorkName(accountId), ExistingWorkPolicy.KEEP, request)
        logger.debug(TAG) { "Scheduled sync work for account $accountId" }
    }

    private fun shouldSchedule(accountId: AccountId): Boolean = synchronized(lastScheduledAt) {
        val now = System.currentTimeMillis()
        val previous = lastScheduledAt[accountId.toString()]
        val isAllowed = previous == null || now - previous >= MIN_INTERVAL_MILLIS
        if (isAllowed) {
            lastScheduledAt[accountId.toString()] = now
        }
        isAllowed
    }

    private fun uniqueWorkName(accountId: AccountId): String = "$TAG:$accountId"

    private companion object {
        const val TAG = "SyncWakeup"
        const val DEBOUNCE_SECONDS = 5L
        const val MIN_INTERVAL_MILLIS = 10_000L
    }
}
