package net.thunderbird.feature.debug.settings.ui.syncwakeup

import android.app.Activity
import assertk.assertThat
import assertk.assertions.isEqualTo
import assertk.assertions.isFalse
import assertk.assertions.isNull
import assertk.assertions.isTrue
import kotlin.test.Test
import net.thunderbird.feature.debug.settings.ui.syncwakeup.DebugSyncWakeupSectionContract.Event
import net.thunderbird.feature.syncwakeup.api.SyncWakeupRegistration

class DebugSyncWakeupSectionViewModelTest {

    @Test
    fun `given a missing registration when created then sync wake-up is unavailable`() {
        // Arrange
        val testSubject = DebugSyncWakeupSectionViewModel(registration = null)

        // Act
        val state = testSubject.state.value

        // Assert
        assertThat(state.isAvailable).isFalse()
        assertThat(state.isEnabled).isFalse()
        assertThat(state.endpoint).isNull()
    }

    @Test
    fun `given an enabled registration when refreshing then the state reflects it`() {
        // Arrange
        val registration = FakeSyncWakeupRegistration(
            enabled = true,
            endpoint = ENDPOINT,
        )
        val testSubject = DebugSyncWakeupSectionViewModel(registration)

        // Act
        testSubject.event(Event.Refresh)

        // Assert
        assertThat(testSubject.state.value.isAvailable).isTrue()
        assertThat(testSubject.state.value.isEnabled).isTrue()
        assertThat(testSubject.state.value.endpoint).isEqualTo(ENDPOINT)
    }

    @Test
    fun `given an enabled registration when disabling then the registration is disabled`() {
        // Arrange
        val registration = FakeSyncWakeupRegistration(
            enabled = true,
            endpoint = ENDPOINT,
        )
        val testSubject = DebugSyncWakeupSectionViewModel(registration)

        // Act
        testSubject.event(Event.Disable)

        // Assert
        assertThat(registration.disableCalls).isEqualTo(1)
        assertThat(testSubject.state.value.isEnabled).isFalse()
        assertThat(testSubject.state.value.endpoint).isNull()
    }

    private class FakeSyncWakeupRegistration(
        private var enabled: Boolean = false,
        private var endpoint: String? = null,
    ) : SyncWakeupRegistration {
        var disableCalls: Int = 0
            private set

        override fun enable(activity: Activity) {
            enabled = true
        }

        override fun disable() {
            disableCalls++
            enabled = false
            endpoint = null
        }

        override fun registerIfNeeded() = Unit

        override fun isEnabled(): Boolean = enabled

        override fun getEndpoint(): String? = endpoint
    }

    private companion object {
        const val ENDPOINT = "https://push.example.com/up-test"
    }
}
