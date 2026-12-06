package net.thunderbird.feature.syncwakeup.domain

import android.content.Context
import app.k9mail.legacy.message.controller.MessagingControllerMailChecker
import app.k9mail.legacy.message.controller.SimpleMessagingListener
import java.util.concurrent.CountDownLatch
import java.util.concurrent.TimeUnit
import java.util.concurrent.atomic.AtomicBoolean
import net.thunderbird.components.core.logging.Logger
import net.thunderbird.feature.account.AccountId
import net.thunderbird.feature.syncwakeup.api.AccountSyncTrigger

internal class LegacyAccountSyncTrigger(
    private val messagingController: MessagingControllerMailChecker,
    private val logger: Logger,
) : AccountSyncTrigger {

    override fun sync(accountId: AccountId): Boolean {
        val latch = CountDownLatch(1)
        val failed = AtomicBoolean(false)
        val listener = object : SimpleMessagingListener() {
            override fun checkMailFinished(context: Context?, accountId: AccountId?) {
                latch.countDown()
            }

            override fun synchronizeMailboxFailed(accountId: AccountId?, folderId: Long, message: String?) {
                failed.set(true)
            }
        }

        messagingController.checkMail(
            accountId = accountId,
            ignoreLastCheckedTime = true,
            useManualWakeLock = false,
            notify = true,
            listener = listener,
        )

        return awaitCompletion(accountId, latch, failed)
    }

    private fun awaitCompletion(
        accountId: AccountId,
        latch: CountDownLatch,
        failed: AtomicBoolean,
    ): Boolean {
        return try {
            if (latch.await(TIMEOUT_MINUTES, TimeUnit.MINUTES)) {
                val success = !failed.get()
                logger.debug(TAG) { "Mail sync for account $accountId finished. success=$success" }
                success
            } else {
                logger.warn(TAG) { "Timed out waiting for mail sync for account $accountId" }
                false
            }
        } catch (_: InterruptedException) {
            Thread.currentThread().interrupt()
            false
        }
    }

    private companion object {
        const val TIMEOUT_MINUTES = 8L
        const val TAG = "AccountSyncTrigger"
    }
}
