package net.thunderbird.feature.syncwakeup.api

/**
 * Parses the raw payload of a sync wake-up signal.
 *
 * The payload is untrusted input and must be rejected when it does not match the expected format.
 */
fun interface WakeupPayloadParser {
    fun parse(content: ByteArray): WakeupPayloadResult
}
