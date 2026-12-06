package net.thunderbird.feature.syncwakeup.domain

import java.nio.ByteBuffer
import java.nio.charset.CharacterCodingException
import java.nio.charset.CodingErrorAction
import net.thunderbird.feature.syncwakeup.api.WakeupPayload
import net.thunderbird.feature.syncwakeup.api.WakeupPayloadError
import net.thunderbird.feature.syncwakeup.api.WakeupPayloadParser
import net.thunderbird.feature.syncwakeup.api.WakeupPayloadResult

internal class DefaultWakeupPayloadParser : WakeupPayloadParser {

    override fun parse(content: ByteArray): WakeupPayloadResult {
        val address = if (content.isEmpty() || content.size > MAX_PAYLOAD_BYTES) {
            null
        } else {
            decodeUtf8(content)?.trim()
        }

        return when {
            content.isEmpty() -> WakeupPayloadResult.Invalid(WakeupPayloadError.EMPTY)
            content.size > MAX_PAYLOAD_BYTES -> WakeupPayloadResult.Invalid(WakeupPayloadError.TOO_LARGE)
            address == null -> WakeupPayloadResult.Invalid(WakeupPayloadError.INVALID_ENCODING)
            !isValidAddress(address) -> WakeupPayloadResult.Invalid(WakeupPayloadError.INVALID_ADDRESS)
            else -> WakeupPayloadResult.Success(WakeupPayload(address = address))
        }
    }

    private fun decodeUtf8(content: ByteArray): String? {
        return try {
            Charsets.UTF_8.newDecoder()
                .onMalformedInput(CodingErrorAction.REPORT)
                .onUnmappableCharacter(CodingErrorAction.REPORT)
                .decode(ByteBuffer.wrap(content))
                .toString()
        } catch (_: CharacterCodingException) {
            null
        }
    }

    private fun isValidAddress(address: String): Boolean {
        if (address.length > MAX_ADDRESS_LENGTH) return false

        val parts = address.split('@')
        return address.none { character ->
            character.isWhitespace() || character.isISOControl() || character in FORBIDDEN_CHARACTERS
        } && parts.size == 2 && parts[0].isNotEmpty() && parts[1].isNotEmpty()
    }

    private companion object {
        const val MAX_PAYLOAD_BYTES = 4 * 1024
        const val MAX_ADDRESS_LENGTH = 254
        val FORBIDDEN_CHARACTERS = setOf('<', '>', ',', ';', '"')
    }
}
