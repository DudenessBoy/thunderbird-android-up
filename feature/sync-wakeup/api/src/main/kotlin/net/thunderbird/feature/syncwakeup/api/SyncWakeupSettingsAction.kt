package net.thunderbird.feature.syncwakeup.api

/**
 * Intent action for opening the sync wake-up settings screen.
 *
 * The screen is provided by the transport implementation module. Apps can use this action to show an entry point only
 * when the screen is available.
 */
const val ACTION_OPEN_SYNC_WAKEUP_SETTINGS: String =
    "net.thunderbird.feature.syncwakeup.action.OPEN_SETTINGS"
