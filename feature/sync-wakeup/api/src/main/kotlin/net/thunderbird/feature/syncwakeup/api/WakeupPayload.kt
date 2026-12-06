package net.thunderbird.feature.syncwakeup.api

/**
 * The content of a sync wake-up signal.
 *
 * For now the payload is the email address of the account that should be synchronized. The wire format is intentionally
 * kept small so it can be replaced by an opaque account handle later without touching the rest of the feature.
 */
data class WakeupPayload(
    val address: String,
)

sealed interface WakeupPayloadResult {
    data class Success(val payload: WakeupPayload) : WakeupPayloadResult
    data class Invalid(val error: WakeupPayloadError) : WakeupPayloadResult
}

enum class WakeupPayloadError {
    EMPTY,
    TOO_LARGE,
    INVALID_ENCODING,
    INVALID_ADDRESS,
}
