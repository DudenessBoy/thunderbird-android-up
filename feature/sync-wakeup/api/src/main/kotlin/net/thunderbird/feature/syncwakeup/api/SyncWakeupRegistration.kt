package net.thunderbird.feature.syncwakeup.api

import android.app.Activity

/**
 * The UnifiedPush instance used for sync wake-up signals.
 *
 * A single instance is enough today. Using a stable name allows multiple app features to use UnifiedPush independently
 * and lets us move to one instance per account later.
 */
const val SYNC_WAKEUP_INSTANCE: String = "sync-wakeup"

/**
 * Manages the UnifiedPush registration used for sync wake-up signals.
 */
interface SyncWakeupRegistration {
    /**
     * Enables sync wake-up signals.
     *
     * An [Activity] is required because the distributor picker is an Activity.
     */
    fun enable(activity: Activity)

    /**
     * Disables sync wake-up signals and unregisters from the distributor.
     */
    fun disable()

    /**
     * Re-registers with the previously used distributor, if there is one.
     */
    fun registerIfNeeded()

    /**
     * @return `true` if the user enabled sync wake-up signals.
     */
    fun isEnabled(): Boolean

    /**
     * @return the current endpoint URL, or `null` if the app is not registered.
     */
    fun getEndpoint(): String?
}
