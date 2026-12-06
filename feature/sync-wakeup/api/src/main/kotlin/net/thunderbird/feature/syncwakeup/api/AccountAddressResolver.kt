package net.thunderbird.feature.syncwakeup.api

import net.thunderbird.feature.account.AccountId

/**
 * Maps an email address to the local account it belongs to.
 */
fun interface AccountAddressResolver {
    /**
     * @return the matching account, or `null` if no account or more than one account matches.
     */
    fun resolve(address: String): AccountId?
}
