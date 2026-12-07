package net.thunderbird.feature.syncwakeup.ui

import android.app.Activity
import net.thunderbird.core.ui.contract.mvi.UnidirectionalViewModel

internal interface SyncWakeupSettingsContract {

    interface ViewModel : UnidirectionalViewModel<State, Event, Effect>

    data class State(
        val isEnabled: Boolean = false,
        val endpoint: String? = null,
    )

    sealed interface Event {
        data class Enable(val activity: Activity) : Event
        data object Disable : Event
        data object Refresh : Event
    }

    sealed interface Effect
}
