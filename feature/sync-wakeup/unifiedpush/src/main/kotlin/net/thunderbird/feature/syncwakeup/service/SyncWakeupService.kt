package net.thunderbird.feature.syncwakeup.service

import android.content.pm.ApplicationInfo
import net.thunderbird.components.core.logging.Logger
import net.thunderbird.feature.syncwakeup.api.AccountAddressResolver
import net.thunderbird.feature.syncwakeup.api.SYNC_WAKEUP_INSTANCE
import net.thunderbird.feature.syncwakeup.api.SyncWakeupScheduler
import net.thunderbird.feature.syncwakeup.api.WakeupPayloadParser
import net.thunderbird.feature.syncwakeup.api.WakeupPayloadResult
import net.thunderbird.feature.syncwakeup.data.SyncWakeupStore
import org.koin.core.component.KoinComponent
import org.koin.core.component.inject
import org.unifiedpush.android.connector.FailedReason
import org.unifiedpush.android.connector.PushService
import org.unifiedpush.android.connector.data.PushEndpoint
import org.unifiedpush.android.connector.data.PushMessage

/**
 * Receives UnifiedPush events and turns a valid wake-up payload into a scheduled mail synchronization.
 *
 * This service deliberately does not perform network I/O. It validates the input, resolves the account, and asks
 * WorkManager to do the actual sync.
 */
class SyncWakeupService : PushService(), KoinComponent {

    private val logger: Logger by inject()
    private val payloadParser: WakeupPayloadParser by inject()
    private val addressResolver: AccountAddressResolver by inject()
    private val scheduler: SyncWakeupScheduler by inject()
    private val store: SyncWakeupStore by inject()

    override fun onNewEndpoint(endpoint: PushEndpoint, instance: String) {
        if (instance != SYNC_WAKEUP_INSTANCE) return

        store.setEndpoint(instance, endpoint.url)
        logger.info(TAG) { "Received new UnifiedPush endpoint" }
    }

    override fun onMessage(message: PushMessage, instance: String) {
        if (instance != SYNC_WAKEUP_INSTANCE) return

        // if (!isWakeupMessageAcceptable(decrypted = message.decrypted, debuggable = isDebuggable())) {
        //     logger.warn(TAG) { "Ignoring a wake-up message that could not be decrypted" }
        //     return
        // }

        // if (!message.decrypted) {
        //     logger.warn(TAG) { "Accepting an unencrypted wake-up message in a debuggable build" }
        // }

        when (val result = payloadParser.parse(message.content)) {
            is WakeupPayloadResult.Invalid -> {
                logger.warn(TAG) { "Ignoring invalid wake-up payload: ${result.error}" }
            }

            is WakeupPayloadResult.Success -> {
                handleAddress(result.payload.address)
            }
        }
    }

    override fun onRegistrationFailed(reason: FailedReason, instance: String) {
        if (instance != SYNC_WAKEUP_INSTANCE) return

        logger.warn(TAG) { "UnifiedPush registration failed: $reason" }
    }

    override fun onUnregistered(instance: String) {
        if (instance != SYNC_WAKEUP_INSTANCE) return

        store.removeEndpoint(instance)
        logger.info(TAG) { "UnifiedPush registration was removed" }
    }

    override fun onTempUnavailable(instance: String) {
        if (instance != SYNC_WAKEUP_INSTANCE) return

        logger.warn(TAG) { "UnifiedPush distributor is temporarily unavailable" }
    }

    private fun handleAddress(address: String) {
        val accountId = addressResolver.resolve(address)
        if (accountId == null) {
            logger.info(TAG) { "Ignoring wake-up for an unknown address" }
            return
        }

        scheduler.schedule(accountId)
        logger.verbose(TAG) { "Scheduled sync for account $accountId" }
    }

    private fun isDebuggable(): Boolean {
        return (applicationInfo.flags and ApplicationInfo.FLAG_DEBUGGABLE) != 0
    }

    private companion object {
        const val TAG = "SyncWakeupService"
    }
}
