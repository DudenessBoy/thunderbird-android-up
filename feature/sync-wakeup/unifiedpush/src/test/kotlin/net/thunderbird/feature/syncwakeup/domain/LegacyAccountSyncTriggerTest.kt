package net.thunderbird.feature.syncwakeup.domain

import app.k9mail.legacy.message.controller.MessagingControllerMailChecker
import app.k9mail.legacy.message.controller.MessagingListener
import assertk.assertThat
import assertk.assertions.isFalse
import assertk.assertions.isTrue
import kotlin.test.Test
import net.thunderbird.account.fake.FakeAccountData
import net.thunderbird.components.core.logging.testing.TestLogger
import net.thunderbird.feature.account.AccountId

class LegacyAccountSyncTriggerTest {

    @Test
    fun `given a successful sync when syncing then returns true`() {
        // Arrange
        val mailChecker = FakeMailChecker()
        val testSubject = LegacyAccountSyncTrigger(mailChecker, TestLogger())

        // Act
        val result = testSubject.sync(FakeAccountData.ACCOUNT_ID)

        // Assert
        assertThat(result).isTrue()
    }

    @Test
    fun `given a failing sync when syncing then returns false`() {
        // Arrange
        val mailChecker = FakeMailChecker(failFolderSync = true)
        val testSubject = LegacyAccountSyncTrigger(mailChecker, TestLogger())

        // Act
        val result = testSubject.sync(FakeAccountData.ACCOUNT_ID)

        // Assert
        assertThat(result).isFalse()
    }

    @Test
    fun `when syncing then ignores the last checked time and notifies the user`() {
        // Arrange
        val mailChecker = FakeMailChecker()
        val testSubject = LegacyAccountSyncTrigger(mailChecker, TestLogger())

        // Act
        testSubject.sync(FakeAccountData.ACCOUNT_ID)

        // Assert
        assertThat(mailChecker.ignoreLastCheckedTime).isTrue()
        assertThat(mailChecker.notify).isTrue()
    }

    private class FakeMailChecker(
        private val failFolderSync: Boolean = false,
    ) : MessagingControllerMailChecker {
        var ignoreLastCheckedTime: Boolean = false
            private set
        var notify: Boolean = false
            private set

        override fun checkMail(
            accountId: AccountId?,
            ignoreLastCheckedTime: Boolean,
            useManualWakeLock: Boolean,
            notify: Boolean,
            listener: MessagingListener?,
        ) {
            this.ignoreLastCheckedTime = ignoreLastCheckedTime
            this.notify = notify

            if (failFolderSync) {
                listener?.synchronizeMailboxFailed(accountId, FOLDER_ID, "Sync failed")
            }
            listener?.checkMailFinished(null, accountId)
        }
    }

    private companion object {
        const val FOLDER_ID = 1L
    }
}
