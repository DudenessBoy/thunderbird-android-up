package net.thunderbird.feature.syncwakeup.data

import android.content.Context
import net.thunderbird.components.core.logging.Logger

/**
 * Stores the sync wake-up state.
 *
 * The endpoint is a capability URL and must never be written to logs.
 */
internal class SyncWakeupStore(
    context: Context,
    private val logger: Logger,
) {
    private val preferences = context.applicationContext
        .getSharedPreferences(PREFERENCES_NAME, Context.MODE_PRIVATE)

    fun setEndpoint(instance: String, endpoint: String) {
        preferences.edit().putString(endpointKey(instance), endpoint).apply()
        logger.info(TAG) { "Stored UnifiedPush endpoint" }
    }

    fun getEndpoint(instance: String): String? {
        return preferences.getString(endpointKey(instance), null)
    }

    fun removeEndpoint(instance: String) {
        preferences.edit().remove(endpointKey(instance)).apply()
        logger.info(TAG) { "Removed UnifiedPush endpoint" }
    }

    fun isEnabled(): Boolean {
        return preferences.getBoolean(KEY_ENABLED, false)
    }

    fun setEnabled(enabled: Boolean) {
        preferences.edit().putBoolean(KEY_ENABLED, enabled).apply()
    }

    private fun endpointKey(instance: String): String = "endpoint:$instance"

    private companion object {
        const val PREFERENCES_NAME = "sync_wakeup"
        const val KEY_ENABLED = "enabled"
        const val TAG = "SyncWakeupStore"
    }
}
