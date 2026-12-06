package net.thunderbird.feature.syncwakeup.worker

import android.content.Context
import androidx.work.Worker
import androidx.work.WorkerParameters
import net.thunderbird.components.core.logging.Logger
import net.thunderbird.feature.account.AccountIdFactory
import net.thunderbird.feature.syncwakeup.api.AccountSyncTrigger
import org.koin.core.component.KoinComponent
import org.koin.core.component.inject

/**
 * Runs a single mail synchronization in response to a UnifiedPush wake-up signal.
 *
 * WorkManager creates this worker through its default factory because the app's custom worker factory only knows the
 * legacy namespaces. Keep the constructor signature and the ProGuard rule in sync with that.
 */
class SyncWakeupWorker(
    context: Context,
    parameters: WorkerParameters,
) : Worker(context, parameters), KoinComponent {

    private val trigger: AccountSyncTrigger by inject()
    private val logger: Logger by inject()

    override fun doWork(): Result {
        val accountId = inputData.getString(EXTRA_ACCOUNT_ID)
            ?.let { accountId -> runCatching { AccountIdFactory.of(accountId) }.getOrNull() }
            ?: return Result.failure()

        return try {
            if (trigger.sync(accountId)) Result.success() else Result.retry()
        } catch (expectedException: Exception) {
            logger.error(TAG, expectedException) { "Mail sync for account $accountId failed" }
            Result.retry()
        }
    }

    companion object {
        const val EXTRA_ACCOUNT_ID = "accountId"

        private const val TAG = "SyncWakeupWorker"
    }
}
