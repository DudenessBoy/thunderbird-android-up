package net.thunderbird.feature.syncwakeup.ui

import android.os.Bundle
import androidx.activity.compose.setContent
import com.fsck.k9.ui.base.BaseActivity
import net.thunderbird.core.ui.theme.api.FeatureThemeProvider
import org.koin.android.ext.android.inject

/**
 * Entry point for the sync wake-up settings screen.
 *
 * The activity lives in this module so the entry point is only available in apps that include the UnifiedPush
 * transport.
 */
class SyncWakeupSettingsActivity : BaseActivity() {
    private val themeProvider: FeatureThemeProvider by inject()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        setContent {
            themeProvider.WithTheme {
                SyncWakeupSettingsScreen(onNavigateBack = ::finish)
            }
        }
    }
}
