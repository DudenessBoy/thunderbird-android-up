package net.thunderbird.feature.syncwakeup.domain

import assertk.assertThat
import assertk.assertions.isEqualTo
import kotlin.test.Test
import net.thunderbird.feature.syncwakeup.api.WakeupPayload
import net.thunderbird.feature.syncwakeup.api.WakeupPayloadError
import net.thunderbird.feature.syncwakeup.api.WakeupPayloadResult

class DefaultWakeupPayloadParserTest {

    private val testSubject = DefaultWakeupPayloadParser()

    @Test
    fun `given a plain address when parsing then returns the address`() {
        // Arrange
        val content = "user@example.com".toByteArray()

        // Act
        val result = testSubject.parse(content)

        // Assert
        assertThat(result).isEqualTo(WakeupPayloadResult.Success(WakeupPayload("user@example.com")))
    }

    @Test
    fun `given an address with surrounding whitespace when parsing then trims the address`() {
        // Arrange
        val content = "  user@example.com \n".toByteArray()

        // Act
        val result = testSubject.parse(content)

        // Assert
        assertThat(result).isEqualTo(WakeupPayloadResult.Success(WakeupPayload("user@example.com")))
    }

    @Test
    fun `given an empty payload when parsing then returns empty error`() {
        // Act
        val result = testSubject.parse(ByteArray(0))

        // Assert
        assertThat(result).isEqualTo(WakeupPayloadResult.Invalid(WakeupPayloadError.EMPTY))
    }

    @Test
    fun `given an oversized payload when parsing then returns too large error`() {
        // Arrange
        val content = ByteArray(4 * 1024 + 1) { 'a'.code.toByte() }

        // Act
        val result = testSubject.parse(content)

        // Assert
        assertThat(result).isEqualTo(WakeupPayloadResult.Invalid(WakeupPayloadError.TOO_LARGE))
    }

    @Test
    fun `given invalid UTF-8 when parsing then returns invalid encoding error`() {
        // Arrange
        val content = byteArrayOf(0xFF.toByte())

        // Act
        val result = testSubject.parse(content)

        // Assert
        assertThat(result).isEqualTo(WakeupPayloadResult.Invalid(WakeupPayloadError.INVALID_ENCODING))
    }

    @Test
    fun `given a payload without an at sign when parsing then returns invalid address error`() {
        // Act
        val result = testSubject.parse("user.example.com".toByteArray())

        // Assert
        assertThat(result).isEqualTo(WakeupPayloadResult.Invalid(WakeupPayloadError.INVALID_ADDRESS))
    }

    @Test
    fun `given multiple addresses when parsing then returns invalid address error`() {
        // Act
        val result = testSubject.parse("first@example.com,second@example.com".toByteArray())

        // Assert
        assertThat(result).isEqualTo(WakeupPayloadResult.Invalid(WakeupPayloadError.INVALID_ADDRESS))
    }

    @Test
    fun `given a payload with a line break when parsing then returns invalid address error`() {
        // Act
        val result = testSubject.parse("first@example.com\nsecond@example.com".toByteArray())

        // Assert
        assertThat(result).isEqualTo(WakeupPayloadResult.Invalid(WakeupPayloadError.INVALID_ADDRESS))
    }
}
