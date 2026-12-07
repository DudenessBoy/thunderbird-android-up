package net.thunderbird.feature.syncwakeup.ui

import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import android.os.Build
import android.widget.Toast
import androidx.activity.compose.LocalActivity
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.selection.SelectionContainer
import androidx.compose.foundation.verticalScroll
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import kotlinx.coroutines.delay
import kotlinx.coroutines.isActive
import net.thunderbird.components.ui.bolt.atom.button.ButtonFilled
import net.thunderbird.components.ui.bolt.atom.button.ButtonIcon
import net.thunderbird.components.ui.bolt.atom.button.ButtonText
import net.thunderbird.components.ui.bolt.atom.icon.Icons
import net.thunderbird.components.ui.bolt.atom.text.TextBodyMedium
import net.thunderbird.components.ui.bolt.organism.TopAppBar
import net.thunderbird.components.ui.bolt.template.Scaffold
import net.thunderbird.components.ui.bolt.theme.BoltTheme
import net.thunderbird.core.ui.contract.mvi.observe
import net.thunderbird.feature.syncwakeup.R
import net.thunderbird.feature.syncwakeup.ui.SyncWakeupSettingsContract.Event
import org.koin.compose.viewmodel.koinViewModel

@Composable
internal fun SyncWakeupSettingsScreen(
    onNavigateBack: () -> Unit,
    modifier: Modifier = Modifier,
    viewModel: SyncWakeupSettingsContract.ViewModel = koinViewModel<SyncWakeupSettingsViewModel>(),
) {
    val (state, dispatch) = viewModel.observe { }
    val activity = LocalActivity.current

    LaunchedEffect(viewModel) {
        while (isActive) {
            dispatch(Event.Refresh)
            delay(REFRESH_INTERVAL_MS)
        }
    }

    SyncWakeupSettingsScreen(
        state = state.value,
        onNavigateBack = onNavigateBack,
        onEnableClick = { activity?.let { dispatch(Event.Enable(it)) } },
        onDisableClick = { dispatch(Event.Disable) },
        onRefreshClick = { dispatch(Event.Refresh) },
        modifier = modifier,
    )
}

@Composable
internal fun SyncWakeupSettingsScreen(
    state: SyncWakeupSettingsContract.State,
    onNavigateBack: () -> Unit,
    onEnableClick: () -> Unit,
    onDisableClick: () -> Unit,
    onRefreshClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Scaffold(
        topBar = {
            TopAppBar(
                title = stringResource(R.string.sync_wakeup_settings_title),
                navigationIcon = {
                    ButtonIcon(
                        onClick = onNavigateBack,
                        imageVector = Icons.Outlined.ArrowBack,
                    )
                },
            )
        },
        modifier = modifier,
    ) { paddingValues ->
        Column(
            verticalArrangement = Arrangement.spacedBy(BoltTheme.spacings.default),
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(paddingValues)
                .padding(BoltTheme.spacings.double),
        ) {
            TextBodyMedium(text = stringResource(R.string.sync_wakeup_settings_description))
            TextBodyMedium(
                text = stringResource(
                    if (state.isEnabled) {
                        R.string.sync_wakeup_settings_status_enabled
                    } else {
                        R.string.sync_wakeup_settings_status_disabled
                    },
                ),
            )

            ButtonFilled(
                text = stringResource(R.string.sync_wakeup_settings_enable),
                onClick = onEnableClick,
            )
            ButtonText(
                text = stringResource(R.string.sync_wakeup_settings_disable),
                onClick = onDisableClick,
                enabled = state.isEnabled,
            )
            ButtonText(
                text = stringResource(R.string.sync_wakeup_settings_refresh),
                onClick = onRefreshClick,
            )

            EndpointDetails(endpoint = state.endpoint)
        }
    }
}

@Composable
private fun EndpointDetails(endpoint: String?) {
    if (endpoint == null) {
        TextBodyMedium(text = stringResource(R.string.sync_wakeup_settings_endpoint_missing))
    } else {
        val context = LocalContext.current
        Column(verticalArrangement = Arrangement.spacedBy(BoltTheme.spacings.oneHalf)) {
            TextBodyMedium(text = stringResource(R.string.sync_wakeup_settings_endpoint))
            SelectionContainer {
                TextBodyMedium(text = endpoint)
            }
            TextBodyMedium(text = stringResource(R.string.sync_wakeup_settings_endpoint_hint))
            ButtonText(
                text = stringResource(R.string.sync_wakeup_settings_copy_endpoint),
                onClick = { copyEndpoint(context, endpoint) },
            )
        }
    }
}

private fun copyEndpoint(context: Context, endpoint: String) {
    val clipboardManager = context.getSystemService(ClipboardManager::class.java)
    val label = context.getString(R.string.sync_wakeup_settings_endpoint)
    clipboardManager.setPrimaryClip(ClipData.newPlainText(label, endpoint))

    // Android 13 and newer show their own confirmation when content is copied to the clipboard.
    if (Build.VERSION.SDK_INT <= Build.VERSION_CODES.S_V2) {
        Toast.makeText(context, R.string.sync_wakeup_settings_endpoint_copied, Toast.LENGTH_SHORT).show()
    }
}

private const val REFRESH_INTERVAL_MS = 1_000L
