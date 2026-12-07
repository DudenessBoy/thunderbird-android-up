package net.thunderbird.feature.syncwakeup.ui

import net.thunderbird.core.ui.contract.mvi.BaseViewModel
import net.thunderbird.feature.syncwakeup.api.SyncWakeupRegistration
import net.thunderbird.feature.syncwakeup.ui.SyncWakeupSettingsContract.Effect
import net.thunderbird.feature.syncwakeup.ui.SyncWakeupSettingsContract.Event
import net.thunderbird.feature.syncwakeup.ui.SyncWakeupSettingsContract.State

internal class SyncWakeupSettingsViewModel(
    private val registration: SyncWakeupRegistration,
) : BaseViewModel<State, Event, Effect>(initialState = State()),
    SyncWakeupSettingsContract.ViewModel {

    init {
        refresh()
    }

    override fun event(event: Event) {
        when (event) {
            is Event.Enable -> {
                registration.enable(event.activity)
                refresh()
            }

            Event.Disable -> {
                registration.disable()
                refresh()
            }

            Event.Refresh -> refresh()
        }
    }

    private fun refresh() {
        updateState {
            it.copy(
                isEnabled = registration.isEnabled(),
                endpoint = registration.getEndpoint(),
            )
        }
    }
}
