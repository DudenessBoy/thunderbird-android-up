package net.thunderbird.feature.debug.settings.ui.syncwakeup

import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import android.os.Build
import android.widget.Toast
import androidx.activity.compose.LocalActivity
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.text.selection.SelectionContainer
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import kotlinx.coroutines.delay
import kotlinx.coroutines.isActive
import net.thunderbird.components.ui.bolt.atom.button.ButtonFilled
import net.thunderbird.components.ui.bolt.atom.button.ButtonText
import net.thunderbird.components.ui.bolt.atom.text.TextBodyMedium
import net.thunderbird.components.ui.bolt.theme.BoltTheme
import net.thunderbird.core.ui.contract.mvi.observe
import net.thunderbird.feature.debug.settings.R
import net.thunderbird.feature.debug.settings.ui.DebugSection
import net.thunderbird.feature.debug.settings.ui.DebugSubSection
import net.thunderbird.feature.debug.settings.ui.syncwakeup.DebugSyncWakeupSectionContract.Event
import org.koin.compose.viewmodel.koinViewModel

@Composable
internal fun DebugSyncWakeupSection(
    modifier: Modifier = Modifier,
    viewModel: DebugSyncWakeupSectionViewModel = koinViewModel(),
) {
    val (state, dispatch) = viewModel.observe { }
    val activity = LocalActivity.current

    LaunchedEffect(viewModel) {
        while (isActive) {
            dispatch(Event.Refresh)
            delay(REFRESH_INTERVAL_MS)
        }
    }

    DebugSyncWakeupSection(
        state = state.value,
        onEnableClick = { activity?.let { dispatch(Event.Enable(it)) } },
        onDisableClick = { dispatch(Event.Disable) },
        onRefreshClick = { dispatch(Event.Refresh) },
        modifier = modifier,
    )
}

@Composable
internal fun DebugSyncWakeupSection(
    state: DebugSyncWakeupSectionContract.State,
    onEnableClick: () -> Unit,
    onDisableClick: () -> Unit,
    onRefreshClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Column(
        verticalArrangement = Arrangement.spacedBy(BoltTheme.spacings.double),
        modifier = modifier,
    ) {
        DebugSection(title = stringResource(R.string.debug_settings_sync_wakeup_title)) {
            if (state.isAvailable) {
                SyncWakeupContent(
                    state = state,
                    onEnableClick = onEnableClick,
                    onDisableClick = onDisableClick,
                    onRefreshClick = onRefreshClick,
                )
            } else {
                TextBodyMedium(text = stringResource(R.string.debug_settings_sync_wakeup_unavailable))
            }
        }
    }
}

@Composable
private fun SyncWakeupContent(
    state: DebugSyncWakeupSectionContract.State,
    onEnableClick: () -> Unit,
    onDisableClick: () -> Unit,
    onRefreshClick: () -> Unit,
) {
    Column(verticalArrangement = Arrangement.spacedBy(BoltTheme.spacings.default)) {
        TextBodyMedium(text = stringResource(R.string.debug_settings_sync_wakeup_description))
        TextBodyMedium(
            text = stringResource(
                if (state.isEnabled) {
                    R.string.debug_settings_sync_wakeup_status_enabled
                } else {
                    R.string.debug_settings_sync_wakeup_status_disabled
                },
            ),
        )

        Row(horizontalArrangement = Arrangement.spacedBy(BoltTheme.spacings.default)) {
            ButtonFilled(
                text = stringResource(R.string.debug_settings_sync_wakeup_enable),
                onClick = onEnableClick,
            )
            ButtonText(
                text = stringResource(R.string.debug_settings_sync_wakeup_disable),
                onClick = onDisableClick,
                enabled = state.isEnabled,
            )
            ButtonText(
                text = stringResource(R.string.debug_settings_sync_wakeup_refresh),
                onClick = onRefreshClick,
            )
        }

        DebugSubSection(title = stringResource(R.string.debug_settings_sync_wakeup_endpoint)) {
            EndpointDetails(endpoint = state.endpoint)
        }
    }
}

@Composable
private fun EndpointDetails(endpoint: String?) {
    if (endpoint == null) {
        TextBodyMedium(text = stringResource(R.string.debug_settings_sync_wakeup_endpoint_missing))
    } else {
        val context = LocalContext.current
        Column(verticalArrangement = Arrangement.spacedBy(BoltTheme.spacings.oneHalf)) {
            SelectionContainer {
                TextBodyMedium(text = endpoint)
            }
            TextBodyMedium(text = stringResource(R.string.debug_settings_sync_wakeup_endpoint_hint))
            ButtonText(
                text = stringResource(R.string.debug_settings_sync_wakeup_copy_endpoint),
                onClick = { copyEndpoint(context, endpoint) },
            )
        }
    }
}

private fun copyEndpoint(context: Context, endpoint: String) {
    val clipboardManager = context.getSystemService(ClipboardManager::class.java)
    val label = context.getString(R.string.debug_settings_sync_wakeup_endpoint)
    clipboardManager.setPrimaryClip(ClipData.newPlainText(label, endpoint))

    // Android 13 and newer show their own confirmation when content is copied to the clipboard.
    if (Build.VERSION.SDK_INT <= Build.VERSION_CODES.S_V2) {
        Toast.makeText(context, R.string.debug_settings_sync_wakeup_endpoint_copied, Toast.LENGTH_SHORT).show()
    }
}

private const val REFRESH_INTERVAL_MS = 1_000L
