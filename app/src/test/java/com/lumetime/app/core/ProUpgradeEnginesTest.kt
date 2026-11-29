package com.lumetime.app.core

import com.lumetime.app.data.CountdownJsonCodec
import com.lumetime.app.model.CountdownCategory
import com.lumetime.app.model.CountdownItem
import com.lumetime.app.ui.ThemeManager
import com.lumetime.app.widget.WidgetPrefs
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test
import kotlin.math.abs

class ProUpgradeEnginesTest {

    @Test
    fun `StandbyBurnInProtector keeps pixel shifts safely within 3dp`() {
        for (minute in 0L..48L) {
            val (dx, dy) = StandbyBurnInProtector.computePixelOffsetDp(minute * 60_000L)
            assertTrue(abs(dx) <= 3.01f)
            assertTrue(abs(dy) <= 3.01f)
        }
        val cycle0 = StandbyBurnInProtector.computePixelOffsetDp(0L)
        val cycle1 = StandbyBurnInProtector.computePixelOffsetDp(60_000L)
        assertTrue(cycle0 != cycle1)
    }

    @Test
    fun `ClockSurfaceMode cycles cleanly through Glass AMOLED and Night Red`() {
        val m0 = ThemeManager.ClockSurfaceMode.GLASS
        val m1 = m0.next()
        val m2 = m1.next()
        val m3 = m2.next()
        assertEquals(ThemeManager.ClockSurfaceMode.AMOLED, m1)
        assertEquals(ThemeManager.ClockSurfaceMode.NIGHT_RED, m2)
        assertEquals(ThemeManager.ClockSurfaceMode.GLASS, m3)
    }

    @Test
    fun `Pomodoro goal focus links rounds and suggests long break every fourth round`() {
        val now = 1_700_000_000_000L
        var snap = FocusTimerEngine.startFocusForGoal(
            snapshot = FocusTimerSnapshot(),
            countdownId = "goal_1",
            countdownTitle = "Physics Finals",
            durationMillis = FocusTimerEngine.DEFAULT_POMODORO_MILLIS,
            nowMillis = now
        )
        assertTrue(snap.isTimerRunning)
        assertEquals("goal_1", snap.linkedCountdownId)
        assertEquals("Physics Finals", snap.sessionLabel)

        repeat(3) {
            snap = FocusTimerEngine.completeTimerSnapshot(snap)
            assertEquals(FocusTimerEngine.SHORT_BREAK_MILLIS, FocusTimerEngine.suggestedBreakMillis(snap))
        }
        snap = FocusTimerEngine.completeTimerSnapshot(snap)
        assertEquals(4, snap.completedFocusRounds)
        assertEquals(FocusTimerEngine.LONG_BREAK_MILLIS, FocusTimerEngine.suggestedBreakMillis(snap))

        val breakSnap = FocusTimerEngine.startRecommendedBreak(snap, now)
        assertTrue(breakSnap.isBreakSession)
        assertTrue(breakSnap.isTimerRunning)
        assertEquals(FocusTimerEngine.LONG_BREAK_MILLIS, breakSnap.timerDurationMillis)
    }

    @Test
    fun `CountdownJsonCodec persists focusedMinutes and handles legacy JSON safely`() {
        val item = CountdownItem(
            id = "c_focus",
            title = "Gate Prep",
            targetEpochMillis = 1_800_000_000_000L,
            category = CountdownCategory.EXAM,
            focusedMinutes = 135
        )
        val encoded = CountdownJsonCodec.encode(listOf(item))
        val decoded = CountdownJsonCodec.decode(encoded)
        assertEquals(1, decoded.size)
        assertEquals(135, decoded[0].focusedMinutes)

        val legacyJson = """[{"id":"legacy1","title":"Launch","targetEpochMillis":1800000000000}]"""
        val legacyDecoded = CountdownJsonCodec.decode(legacyJson)
        assertEquals(1, legacyDecoded.size)
        assertEquals(0, legacyDecoded[0].focusedMinutes)
    }

    @Test
    fun `WidgetGlassStyle resolves AMOLED pure dark surface safely`() {
        assertEquals(
            WidgetPrefs.WidgetGlassStyle.AMOLED,
            WidgetPrefs.WidgetGlassStyle.fromId("amoled")
        )
        assertTrue(WidgetPrefs.WidgetGlassStyle.AMOLED.isDarkSurface())
        assertTrue(WidgetPrefs.WidgetGlassStyle.DARK.isDarkSurface())
        assertFalse(WidgetPrefs.WidgetGlassStyle.FROST.isDarkSurface())
    }
}
