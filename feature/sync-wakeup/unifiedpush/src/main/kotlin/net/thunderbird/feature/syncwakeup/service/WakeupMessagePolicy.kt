package net.thunderbird.feature.syncwakeup.service

/**
 * Determines whether a wake-up message may be processed.
 *
 * Encrypted messages are always accepted. Unencrypted messages are only accepted in debuggable builds so the endpoint
 * can be tested before Web Push payload encryption is implemented.
 *
 * This must never apply to release builds: the address would be visible to the distributor and anyone who knows the
 * endpoint could trigger a synchronization.
 */
internal fun isWakeupMessageAcceptable(
    decrypted: Boolean,
    debuggable: Boolean,
): Boolean = decrypted || debuggable
