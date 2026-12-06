package net.thunderbird.feature.syncwakeup.domain

import net.thunderbird.core.android.account.LegacyAccount
import net.thunderbird.core.android.account.LegacyAccountManager
import net.thunderbird.feature.account.AccountId
import net.thunderbird.feature.syncwakeup.api.AccountAddressResolver

internal class LegacyAccountAddressResolver(
    private val accountManager: LegacyAccountManager,
) : AccountAddressResolver {

    override fun resolve(address: String): AccountId? {
        val normalizedAddress = address.trim()
        return accountManager.findAll()
            .filter { account -> account.matches(normalizedAddress) }
            .singleOrNull()
            ?.id
    }

    private fun LegacyAccount.matches(address: String): Boolean {
        return email.equals(address, ignoreCase = true) ||
            identities.any { identity -> identity.email?.equals(address, ignoreCase = true) == true }
    }
}
