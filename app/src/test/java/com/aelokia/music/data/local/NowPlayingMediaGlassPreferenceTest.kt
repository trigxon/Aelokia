package com.aelokia.music.data.local

import android.content.Context
import androidx.datastore.preferences.core.PreferenceDataStoreFactory
import com.google.common.truth.Truth.assertThat
import com.aelokia.music.ui.settings.EntryType
import com.aelokia.music.ui.settings.SettingsSearchIndex
import com.aelokia.music.ui.settings.SettingsTab
import com.aelokia.music.ui.settings.getTargetSectionIndex
import io.mockk.mockk
import java.io.File
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.cancelAndJoin
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.job
import kotlinx.coroutines.runBlocking
import org.junit.Rule
import org.junit.Test
import org.junit.rules.TemporaryFolder

class NowPlayingMediaGlassPreferenceTest {
    @get:Rule val tmpDir = TemporaryFolder()

    @Test fun mediaGlassSurvivesRestartWithoutChangingGlobalGlass() = runBlocking {
        val file = File(tmpDir.root, "media_glass.preferences_pb")
        val context = mockk<Context>(relaxed = true)
        val writerScope = CoroutineScope(Dispatchers.IO + SupervisorJob())
        try {
            val store = PreferenceDataStoreFactory.create(scope = writerScope, produceFile = { file })
            val prefs = SettingsPreferences(store, context)
            val theme = ThemePreferences(store)
            assertThat(prefs.settings.first().nowPlayingMediaGlassEnabled).isFalse()
            prefs.setNowPlayingMediaGlassEnabled(true)
            assertThat(theme.prefs.first().liquidGlass).isFalse()
        } finally {
            writerScope.coroutineContext.job.cancelAndJoin()
        }

        val readerScope = CoroutineScope(Dispatchers.IO + SupervisorJob())
        try {
            val store = PreferenceDataStoreFactory.create(scope = readerScope, produceFile = { file })
            val prefs = SettingsPreferences(store, context)
            val theme = ThemePreferences(store)
            assertThat(prefs.settings.first().nowPlayingMediaGlassEnabled).isTrue()
            assertThat(theme.prefs.first().liquidGlass).isFalse()

            theme.setLiquidGlass(true)
            prefs.setNowPlayingMediaGlassEnabled(false)
            assertThat(prefs.settings.first().nowPlayingMediaGlassEnabled).isFalse()
            assertThat(theme.prefs.first().liquidGlass).isTrue()
        } finally {
            readerScope.coroutineContext.job.cancelAndJoin()
        }
    }

    @Test fun searchFindsMediaGlassInBackgroundAndColors() {
        val entry = SettingsSearchIndex.allEntries.single { it.id == "now_playing.media_glass" }
        assertThat(entry.parentTab).isEqualTo(SettingsTab.NOW_PLAYING)
        assertThat(entry.section).isEqualTo("Background & Colors")
        assertThat(entry.type).isEqualTo(EntryType.TOGGLE)
        assertThat(getTargetSectionIndex(entry.id)).isEqualTo(0)
    }
}
