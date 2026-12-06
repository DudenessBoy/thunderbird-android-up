package net.thunderbird.feature.syncwakeup.api

import net.thunderbird.feature.account.AccountId

/**
 * Triggers an immediate mail synchronization for an account.
 *
 * Implementations are allowed to block until the synchronization has finished.
 *
 * @return `true` if the synchronization completed without errors.
 */
fun interface AccountSyncTrigger {
    fun sync(accountId: AccountId): Boolean
}
