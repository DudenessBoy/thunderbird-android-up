package net.thunderbird.feature.syncwakeup.ui

import android.app.Activity
import assertk.assertThat
import assertk.assertions.isEqualTo
import assertk.assertions.isFalse
import assertk.assertions.isNull
import assertk.assertions.isTrue
import kotlin.test.Test
import net.thunderbird.feature.syncwakeup.api.SyncWakeupRegistration
import net.thunderbird.feature.syncwakeup.ui.SyncWakeupSettingsContract.Event

class SyncWakeupSettingsViewModelTest {

    @Test
    fun `given an enabled registration when created then the state reflects it`() {
        // Arrange & Act
        val testSubject = SyncWakeupSettingsViewModel(
            registration = FakeSyncWakeupRegistration(
                enabled = true,
                storedEndpoint = ENDPOINT,
            ),
        )

        // Assert
        assertThat(testSubject.state.value.isEnabled).isTrue()
        assertThat(testSubject.state.value.endpoint).isEqualTo(ENDPOINT)
    }

    @Test
    fun `given changed registration state when refreshing then the state is updated`() {
        // Arrange
        val registration = FakeSyncWakeupRegistration()
        val testSubject = SyncWakeupSettingsViewModel(registration)
        registration.enabled = true
        registration.storedEndpoint = ENDPOINT

        // Act
        testSubject.event(Event.Refresh)

        // Assert
        assertThat(testSubject.state.value.isEnabled).isTrue()
        assertThat(testSubject.state.value.endpoint).isEqualTo(ENDPOINT)
    }

    @Test
    fun `given a disabled registration when enabling then the registration is enabled`() {
        // Arrange
        val registration = FakeSyncWakeupRegistration()
        val testSubject = SyncWakeupSettingsViewModel(registration)

        // Act
        testSubject.event(Event.Enable(Activity()))

        // Assert
        assertThat(registration.enabled).isTrue()
        assertThat(testSubject.state.value.isEnabled).isTrue()
    }

    @Test
    fun `given an enabled registration when disabling then the registration is disabled`() {
        // Arrange
        val registration = FakeSyncWakeupRegistration(
            enabled = true,
            storedEndpoint = ENDPOINT,
        )
        val testSubject = SyncWakeupSettingsViewModel(registration)

        // Act
        testSubject.event(Event.Disable)

        // Assert
        assertThat(registration.disableCalls).isEqualTo(1)
        assertThat(testSubject.state.value.isEnabled).isFalse()
        assertThat(testSubject.state.value.endpoint).isNull()
    }

    private class FakeSyncWakeupRegistration(
        var enabled: Boolean = false,
        var storedEndpoint: String? = null,
    ) : SyncWakeupRegistration {
        var disableCalls: Int = 0
            private set

        override fun enable(activity: Activity) {
            enabled = true
        }

        override fun disable() {
            disableCalls++
            enabled = false
            storedEndpoint = null
        }

        override fun registerIfNeeded() = Unit

        override fun isEnabled(): Boolean = enabled

        override fun getEndpoint(): String? = storedEndpoint
    }

    private companion object {
        const val ENDPOINT = "https://push.example.com/up-test"
    }
}
