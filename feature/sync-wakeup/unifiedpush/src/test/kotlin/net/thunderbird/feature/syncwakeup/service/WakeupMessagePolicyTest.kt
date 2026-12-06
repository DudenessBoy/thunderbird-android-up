package net.thunderbird.feature.syncwakeup.service

import assertk.assertThat
import assertk.assertions.isFalse
import assertk.assertions.isTrue
import kotlin.test.Test

class WakeupMessagePolicyTest {

    @Test
    fun `given an encrypted message when checking acceptability then it is accepted`() {
        // Arrange
        val decrypted = true
        val debuggable = false

        // Act
        val result = isWakeupMessageAcceptable(decrypted = decrypted, debuggable = debuggable)

        // Assert
        assertThat(result).isTrue()
    }

    @Test
    fun `given an unencrypted message in a release build when checking acceptability then it is rejected`() {
        // Arrange
        val decrypted = false
        val debuggable = false

        // Act
        val result = isWakeupMessageAcceptable(decrypted = decrypted, debuggable = debuggable)

        // Assert
        assertThat(result).isFalse()
    }

    @Test
    fun `given an unencrypted message in a debug build when checking acceptability then it is accepted`() {
        // Arrange
        val decrypted = false
        val debuggable = true

        // Act
        val result = isWakeupMessageAcceptable(decrypted = decrypted, debuggable = debuggable)

        // Assert
        assertThat(result).isTrue()
    }
}
