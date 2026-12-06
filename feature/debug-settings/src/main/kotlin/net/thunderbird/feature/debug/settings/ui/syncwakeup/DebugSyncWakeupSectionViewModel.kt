package net.thunderbird.feature.debug.settings.ui.syncwakeup

import net.thunderbird.core.ui.contract.mvi.BaseViewModel
import net.thunderbird.feature.debug.settings.ui.syncwakeup.DebugSyncWakeupSectionContract.Effect
import net.thunderbird.feature.debug.settings.ui.syncwakeup.DebugSyncWakeupSectionContract.Event
import net.thunderbird.feature.debug.settings.ui.syncwakeup.DebugSyncWakeupSectionContract.State
import net.thunderbird.feature.syncwakeup.api.SyncWakeupRegistration

internal class DebugSyncWakeupSectionViewModel(
    private val registration: SyncWakeupRegistration?,
) : BaseViewModel<State, Event, Effect>(
    initialState = State(isAvailable = registration != null),
),
    DebugSyncWakeupSectionContract.ViewModel {

    init {
        refresh()
    }

    override fun event(event: Event) {
        when (event) {
            is Event.Enable -> {
                registration?.enable(event.activity)
                refresh()
            }

            Event.Disable -> {
                registration?.disable()
                refresh()
            }

            Event.Refresh -> refresh()
        }
    }

    private fun refresh() {
        updateState {
            it.copy(
                isEnabled = registration?.isEnabled() == true,
                endpoint = registration?.getEndpoint(),
            )
        }
    }
}
