package io.github.ranidasrina1.archflow.discord

import com.google.common.truth.Truth.assertThat
import org.junit.Test

class DiscordFossIsolationTest {
    @Test
    fun `foss classpath excludes functional Discord implementation`() {
        val forbiddenClasses = listOf(
            "io.github.ranidasrina1.archflow.discord.DiscordTokenStore",
            "io.github.ranidasrina1.archflow.discord.DiscordAuthTokens",
            "io.github.ranidasrina1.archflow.discord.DiscordPlaybackSource",
            "io.github.ranidasrina1.archflow.discord.DiscordPresenceCoordinator",
            "io.github.ranidasrina1.archflow.discord.KizzyDiscordPresenceTransport",
            "io.github.ranidasrina1.archflow.discord.KizzyGatewayProtocol",
        )

        forbiddenClasses.forEach { className ->
            assertThat(runCatching { Class.forName(className) }.isFailure).isTrue()
        }
    }

    @Test
    fun `foss runtime reports Discord unavailable`() {
        assertThat(DiscordPresenceRuntime.settingsState.value.isAvailable).isFalse()
        assertThat(DiscordPresenceRuntime.settingsState.value.isEnabled).isFalse()
        assertThat(DiscordPresenceRuntime.settingsState.value.summary)
            .isEqualTo(DiscordSettingsSummary.UNAVAILABLE)
    }
}
