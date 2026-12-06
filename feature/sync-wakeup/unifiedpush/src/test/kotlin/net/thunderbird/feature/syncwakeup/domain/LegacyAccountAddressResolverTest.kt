package net.thunderbird.feature.syncwakeup.domain

import assertk.assertThat
import assertk.assertions.isEqualTo
import assertk.assertions.isNull
import com.fsck.k9.mail.AuthType
import com.fsck.k9.mail.ConnectionSecurity
import com.fsck.k9.mail.ServerSettings
import kotlin.test.Test
import net.thunderbird.account.fake.FakeAccountData
import net.thunderbird.core.android.account.Identity
import net.thunderbird.core.android.account.LegacyAccount
import net.thunderbird.core.android.account.fake.FakeLegacyAccountManager
import net.thunderbird.feature.account.AccountId
import net.thunderbird.feature.account.storage.profile.AvatarDto
import net.thunderbird.feature.account.storage.profile.AvatarTypeDto
import net.thunderbird.feature.account.storage.profile.ProfileDto

class LegacyAccountAddressResolverTest {

    @Test
    fun `given the primary account address when resolving then returns the account`() {
        // Arrange
        val account = account(id = FakeAccountData.ACCOUNT_ID, email = PRIMARY_ADDRESS)
        val testSubject = LegacyAccountAddressResolver(FakeLegacyAccountManager(listOf(account)))

        // Act
        val result = testSubject.resolve(PRIMARY_ADDRESS.uppercase())

        // Assert
        assertThat(result).isEqualTo(account.id)
    }

    @Test
    fun `given an identity address when resolving then returns the account`() {
        // Arrange
        val account = account(
            id = FakeAccountData.ACCOUNT_ID,
            email = PRIMARY_ADDRESS,
            identityAddress = IDENTITY_ADDRESS,
        )
        val testSubject = LegacyAccountAddressResolver(FakeLegacyAccountManager(listOf(account)))

        // Act
        val result = testSubject.resolve(IDENTITY_ADDRESS)

        // Assert
        assertThat(result).isEqualTo(account.id)
    }

    @Test
    fun `given an unknown address when resolving then returns null`() {
        // Arrange
        val account = account(id = FakeAccountData.ACCOUNT_ID, email = PRIMARY_ADDRESS)
        val testSubject = LegacyAccountAddressResolver(FakeLegacyAccountManager(listOf(account)))

        // Act
        val result = testSubject.resolve("unknown@example.com")

        // Assert
        assertThat(result).isNull()
    }

    @Test
    fun `given two accounts with the same address when resolving then returns null`() {
        // Arrange
        val firstAccount = account(id = FakeAccountData.ACCOUNT_ID, email = PRIMARY_ADDRESS)
        val secondAccount = account(id = FakeAccountData.ACCOUNT_ID_OTHER, email = PRIMARY_ADDRESS)
        val testSubject = LegacyAccountAddressResolver(
            FakeLegacyAccountManager(listOf(firstAccount, secondAccount)),
        )

        // Act
        val result = testSubject.resolve(PRIMARY_ADDRESS)

        // Assert
        assertThat(result).isNull()
    }

    private fun account(
        id: AccountId,
        email: String,
        identityAddress: String = email,
    ): LegacyAccount {
        return LegacyAccount(
            id = id,
            name = "Account",
            email = email,
            profile = ProfileDto(
                id = id,
                name = "Account",
                color = 0,
                avatar = AvatarDto(
                    accountId = id,
                    avatarType = AvatarTypeDto.MONOGRAM,
                    avatarMonogram = null,
                    avatarImageUri = null,
                    avatarIconName = null,
                ),
            ),
            incomingServerSettings = serverSettings(),
            outgoingServerSettings = serverSettings(),
            identities = listOf(Identity(email = identityAddress)),
        )
    }

    private fun serverSettings(): ServerSettings {
        return ServerSettings(
            type = "imap",
            host = "imap.example.com",
            port = 993,
            connectionSecurity = ConnectionSecurity.SSL_TLS_REQUIRED,
            authenticationType = AuthType.PLAIN,
            username = "user",
            password = "password",
            clientCertificateAlias = null,
        )
    }

    private companion object {
        const val PRIMARY_ADDRESS = "primary@example.com"
        const val IDENTITY_ADDRESS = "identity@example.com"
    }
}
