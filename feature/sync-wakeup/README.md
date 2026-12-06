# Sync Wake-up (UnifiedPush)

Wakes the app up when the mail server has new mail for an account and triggers a single mail sync for that account.

The feature is wired into `app-thunderbird` only. `app-k9mail` is not affected.

## Modules

- `api` – small contracts shared with the app (`SyncWakeupRegistration`, `AccountSyncTrigger`, `AccountAddressResolver`,
  `WakeupPayloadParser`, `SyncWakeupScheduler`). Adding a second transport (for example WebPush or an SSE connection)
  only requires new implementations of these interfaces.
- `unifiedpush` – the UnifiedPush implementation: `PushService`, payload parsing, account lookup, WorkManager sync,
  endpoint storage, registration, and the Koin module.

## Flow

```text
mail server ──POST──> UnifiedPush distributor ──> SyncWakeupService
                                                        │
                                       parse + resolve account
                                                        │
                                              WorkManager (unique work)
                                                        │
                                        MessagingController.checkMail(ignoreLastCheckedTime = true)
```

`SyncWakeupService` intentionally performs no network I/O. It validates untrusted input, resolves the account, and
enqueues work. The actual sync runs in `SyncWakeupWorker`.

## Payload protocol

The first iteration sends the account's email address as UTF-8 plain text:

```text
user@example.com
```

The parser rejects empty, oversized, malformed UTF-8, control characters, and multi-address payloads. An address is
matched case-insensitively against the account's address and its identities. If more than one account matches, the
wake-up is ignored.

**This is a skeleton.** The address is a stable, guessable identifier and is visible to the distributor. For production
use, switch to an opaque, per-account token (or a dedicated UnifiedPush instance per account) and resolve the account
server-side as well as locally.

## Enabling the feature

Registration is opt-in and must not run in `Application.onCreate`.

```kotlin
val registration: SyncWakeupRegistration = getKoin().get()
registration.enable(activity) // shows the UnifiedPush distributor picker if needed
val endpoint = registration.getEndpoint() // send this to the mail server
```

`registerIfNeeded()` re-registers with the previously chosen distributor if the feature is enabled. It is safe to call
after startup (for example when the settings screen opens) but is not required on every launch: the distributor keeps
the registration across process restarts, app updates, and reboots. It never selects a distributor and never re-enables
a feature the user turned off.

### Debug entry

Debug builds of `app-thunderbird` expose a **Sync wake-up** tab in the secret debug screen
(*Settings → Debugging → Open Secret debug screen*). It can enable or disable the registration and shows or copies the
current endpoint. This screen is only wired up in debug builds and is not part of the production UI.

## Server side

1. Store the endpoint URL for the account.
2. When new mail arrives, send a POST request with the account's email address as the body.
3. UnifiedPush handles delivery. The connector passes the decrypted payload to `onMessage`.

The endpoint is a capability URL: never log it and never send it to third parties.

**Payload encryption is not implemented yet.** In debug builds, the app accepts unencrypted messages so the endpoint can
be tested with a plain POST body. Release builds still reject messages they cannot decrypt. Never rely on the debug
fallback for production: the address is visible to the distributor and anyone who knows the endpoint can trigger a sync.

## Privacy and security

- No message content, credentials, or addresses are written to logs.
- Payloads are treated as untrusted input and validated before use.
- The app only syncs accounts it already knows about.
- Bursts of wake-up signals are de-duplicated in memory and by unique WorkManager work.

## Limitations

- The production settings UI is not included yet; the secret debug screen is the only entry point.
- The in-memory de-duplication window resets when the process dies.
- The address-based payload should be replaced by opaque tokens before this is shipped.
