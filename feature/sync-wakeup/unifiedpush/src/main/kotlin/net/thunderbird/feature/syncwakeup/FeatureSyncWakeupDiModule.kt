package net.thunderbird.feature.syncwakeup

import net.thunderbird.feature.syncwakeup.api.AccountAddressResolver
import net.thunderbird.feature.syncwakeup.api.AccountSyncTrigger
import net.thunderbird.feature.syncwakeup.api.SyncWakeupRegistration
import net.thunderbird.feature.syncwakeup.api.SyncWakeupScheduler
import net.thunderbird.feature.syncwakeup.api.WakeupPayloadParser
import net.thunderbird.feature.syncwakeup.data.SyncWakeupStore
import net.thunderbird.feature.syncwakeup.domain.DefaultWakeupPayloadParser
import net.thunderbird.feature.syncwakeup.domain.LegacyAccountAddressResolver
import net.thunderbird.feature.syncwakeup.domain.LegacyAccountSyncTrigger
import net.thunderbird.feature.syncwakeup.domain.WorkManagerSyncWakeupScheduler
import net.thunderbird.feature.syncwakeup.registration.DefaultSyncWakeupRegistration
import net.thunderbird.feature.syncwakeup.ui.SyncWakeupSettingsViewModel
import org.koin.android.ext.koin.androidApplication
import org.koin.core.module.dsl.viewModel
import org.koin.dsl.module

val featureSyncWakeupDiModule = module {
    single<WakeupPayloadParser> { DefaultWakeupPayloadParser() }
    single<AccountAddressResolver> {
        LegacyAccountAddressResolver(accountManager = get())
    }
    single<AccountSyncTrigger> {
        LegacyAccountSyncTrigger(
            messagingController = get(),
            logger = get(),
        )
    }
    single<SyncWakeupScheduler> {
        WorkManagerSyncWakeupScheduler(
            workManager = get(),
            logger = get(),
        )
    }
    single {
        SyncWakeupStore(
            context = androidApplication(),
            logger = get(),
        )
    }
    single<SyncWakeupRegistration> {
        DefaultSyncWakeupRegistration(
            context = androidApplication(),
            store = get(),
            logger = get(),
        )
    }
    viewModel {
        SyncWakeupSettingsViewModel(registration = get())
    }
}
