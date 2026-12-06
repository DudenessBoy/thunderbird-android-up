package net.thunderbird.feature.debug.settings.ui.syncwakeup

import android.app.Activity
import net.thunderbird.core.ui.contract.mvi.UnidirectionalViewModel

internal interface DebugSyncWakeupSectionContract {

    interface ViewModel : UnidirectionalViewModel<State, Event, Effect>

    data class State(
        val isAvailable: Boolean = true,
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
