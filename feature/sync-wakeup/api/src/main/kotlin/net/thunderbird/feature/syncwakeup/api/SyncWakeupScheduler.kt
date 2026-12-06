package net.thunderbird.feature.syncwakeup.api

import net.thunderbird.feature.account.AccountId

/**
 * Schedules an immediate, one-off mail synchronization.
 *
 * Implementations are responsible for de-duplicating bursts of wake-up signals.
 */
fun interface SyncWakeupScheduler {
    fun schedule(accountId: AccountId)
}
