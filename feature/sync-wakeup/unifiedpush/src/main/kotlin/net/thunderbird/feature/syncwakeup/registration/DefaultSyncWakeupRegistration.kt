package net.thunderbird.feature.syncwakeup.registration

import android.app.Activity
import android.content.Context
import net.thunderbird.components.core.logging.Logger
import net.thunderbird.feature.syncwakeup.api.SYNC_WAKEUP_INSTANCE
import net.thunderbird.feature.syncwakeup.api.SyncWakeupRegistration
import net.thunderbird.feature.syncwakeup.data.SyncWakeupStore
import org.unifiedpush.android.connector.UnifiedPush

internal class DefaultSyncWakeupRegistration(
    private val context: Context,
    private val store: SyncWakeupStore,
    private val logger: Logger,
) : SyncWakeupRegistration {

    override fun enable(activity: Activity) {
        UnifiedPush.tryUseCurrentOrDefaultDistributor(activity) { success ->
            if (success) {
                store.setEnabled(true)
                register()
            } else {
                logger.warn(TAG) { "No UnifiedPush distributor is available" }
            }
        }
    }

    override fun disable() {
        store.setEnabled(false)
        UnifiedPush.unregister(context, SYNC_WAKEUP_INSTANCE)
        store.removeEndpoint(SYNC_WAKEUP_INSTANCE)
    }

    override fun registerIfNeeded() {
        if (store.isEnabled() && UnifiedPush.getAckDistributor(context) != null) {
            register()
        }
    }

    override fun isEnabled(): Boolean {
        return store.isEnabled()
    }

    override fun getEndpoint(): String? {
        return store.getEndpoint(SYNC_WAKEUP_INSTANCE)
    }

    private fun register() {
        UnifiedPush.register(
            context = context,
            instance = SYNC_WAKEUP_INSTANCE,
            messageForDistributor = DESCRIPTION,
        )
        logger.info(TAG) { "Requested UnifiedPush registration" }
    }

    private companion object {
        const val DESCRIPTION = "Thunderbird mail sync wake-up"
        const val TAG = "SyncWakeupRegistration"
    }
}
