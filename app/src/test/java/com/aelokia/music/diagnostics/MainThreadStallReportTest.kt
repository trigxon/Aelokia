package com.aelokia.music.diagnostics

import com.google.common.truth.Truth.assertThat
import org.junit.Test

class MainThreadStallReportTest {

    private fun frame(cls: String, method: String) = StackTraceElement(cls, method, "F.kt", 1)

    private val stack = arrayOf(
        frame("android.os.MessageQueue", "nativePollOnce"),
        frame("com.aelokia.music.playback.MusicPlayer", "refresh"),
        frame("com.aelokia.music.MainActivity", "onStop"),
    )

    @Test
    fun exceptionCarriesMainThreadStackAndDuration() {
        val error = MainThreadStallException(5026, stack)
        assertThat(error.stackTrace.toList()).isEqualTo(stack.toList())
        assertThat(error.stalledMillis).isEqualTo(5026)
        assertThat(error.message).isEqualTo("Main thread stalled for 5026ms")
    }

    @Test
    fun fingerprintUsesFirstAppFrame() {
        assertThat(MainThreadStallReport.fingerprint(stack))
            .containsExactly("main-thread-stall", "com.aelokia.music.playback.MusicPlayer.refresh").inOrder()
    }

    @Test
    fun fingerprintSkipsWatchdogFrames() {
        val withWatchdog = arrayOf(frame("com.aelokia.music.diagnostics.AnrWatchdog", "watch")) + stack
        assertThat(MainThreadStallReport.fingerprint(withWatchdog)[1])
            .isEqualTo("com.aelokia.music.playback.MusicPlayer.refresh")
    }

    @Test
    fun fingerprintFallsBackToTopFrameWithoutAppCode() {
        val frameworkOnly = arrayOf(frame("android.os.Binder", "transact"))
        assertThat(MainThreadStallReport.fingerprint(frameworkOnly)[1]).isEqualTo("android.os.Binder.transact")
        assertThat(MainThreadStallReport.fingerprint(emptyArray())[1]).isEqualTo("unknown")
    }

    @Test
    fun stallsLongerThanFiveMinutesAreNotReported() {
        assertThat(MainThreadStallReport.isActionable(5_000)).isTrue()
        assertThat(MainThreadStallReport.isActionable(46_000)).isTrue()
        assertThat(MainThreadStallReport.isActionable(1_465_738)).isFalse()
    }
}
