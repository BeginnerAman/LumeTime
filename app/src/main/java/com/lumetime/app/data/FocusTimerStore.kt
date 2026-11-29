package com.lumetime.app.data

import android.content.Context
import com.lumetime.app.core.FocusTimerEngine
import com.lumetime.app.core.FocusTimerSnapshot
import com.lumetime.app.core.FocusToolTab

/**
 * Lightweight SharedPreferences store preserving Focus Timer & Stopwatch across closures.
 */
object FocusTimerStore {

    private const val PREFS_NAME = "lumetime_focus_timer_prefs"
    private const val KEY_TAB = "active_tab"
    private const val KEY_LABEL = "session_label"
    private const val KEY_DURATION = "timer_duration"
    private const val KEY_REMAINING = "timer_remaining"
    private const val KEY_TARGET_END = "timer_target_end"
    private const val KEY_TIMER_RUNNING = "timer_running"
    private const val KEY_COMPLETED_LOGGED = "completed_logged"
    private const val KEY_COMPLETED_ACK = "completed_acknowledged"
    private const val KEY_SW_START = "sw_start"
    private const val KEY_SW_ACCUM = "sw_accum"
    private const val KEY_SW_RUNNING = "sw_running"
    private const val KEY_SW_LAPS = "sw_laps"
    private const val KEY_LINKED_ID = "linked_countdown_id"
    private const val KEY_LINKED_TITLE = "linked_countdown_title"
    private const val KEY_COMPLETED_ROUNDS = "completed_focus_rounds"
    private const val KEY_IS_BREAK = "is_break_session"

    fun load(context: Context): FocusTimerSnapshot {
        val prefs = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
        val tabName = prefs.getString(KEY_TAB, FocusToolTab.TIMER.name)
        val tab = FocusToolTab.entries.firstOrNull { it.name == tabName } ?: FocusToolTab.TIMER
        val lapsRaw = prefs.getString(KEY_SW_LAPS, "").orEmpty()
        val laps = if (lapsRaw.isBlank()) {
            emptyList()
        } else {
            lapsRaw.split(",").mapNotNull { it.toLongOrNull() }
        }
        return FocusTimerSnapshot(
            activeTab = tab,
            sessionLabel = prefs.getString(KEY_LABEL, "Deep Focus").orEmpty().ifBlank { "Deep Focus" },
            timerDurationMillis = prefs.getLong(KEY_DURATION, FocusTimerEngine.DEFAULT_POMODORO_MILLIS),
            timerRemainingMillis = prefs.getLong(KEY_REMAINING, FocusTimerEngine.DEFAULT_POMODORO_MILLIS),
            timerTargetEndMillis = prefs.getLong(KEY_TARGET_END, 0L),
            isTimerRunning = prefs.getBoolean(KEY_TIMER_RUNNING, false),
            completedLogged = prefs.getBoolean(KEY_COMPLETED_LOGGED, false),
            completedAcknowledged = prefs.getBoolean(KEY_COMPLETED_ACK, true),
            stopwatchStartMillis = prefs.getLong(KEY_SW_START, 0L),
            stopwatchAccumulatedMillis = prefs.getLong(KEY_SW_ACCUM, 0L),
            isStopwatchRunning = prefs.getBoolean(KEY_SW_RUNNING, false),
            lapsMillis = laps,
            linkedCountdownId = prefs.getString(KEY_LINKED_ID, null)?.takeIf { it.isNotBlank() },
            linkedCountdownTitle = prefs.getString(KEY_LINKED_TITLE, null)?.takeIf { it.isNotBlank() },
            completedFocusRounds = prefs.getInt(KEY_COMPLETED_ROUNDS, 0).coerceAtLeast(0),
            isBreakSession = prefs.getBoolean(KEY_IS_BREAK, false)
        )
    }

    fun save(context: Context, snapshot: FocusTimerSnapshot) {
        context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
            .edit()
            .putString(KEY_TAB, snapshot.activeTab.name)
            .putString(KEY_LABEL, snapshot.sessionLabel)
            .putLong(KEY_DURATION, snapshot.timerDurationMillis)
            .putLong(KEY_REMAINING, snapshot.timerRemainingMillis)
            .putLong(KEY_TARGET_END, snapshot.timerTargetEndMillis)
            .putBoolean(KEY_TIMER_RUNNING, snapshot.isTimerRunning)
            .putBoolean(KEY_COMPLETED_LOGGED, snapshot.completedLogged)
            .putBoolean(KEY_COMPLETED_ACK, snapshot.completedAcknowledged)
            .putLong(KEY_SW_START, snapshot.stopwatchStartMillis)
            .putLong(KEY_SW_ACCUM, snapshot.stopwatchAccumulatedMillis)
            .putBoolean(KEY_SW_RUNNING, snapshot.isStopwatchRunning)
            .putString(KEY_SW_LAPS, snapshot.lapsMillis.joinToString(","))
            .putString(KEY_LINKED_ID, snapshot.linkedCountdownId)
            .putString(KEY_LINKED_TITLE, snapshot.linkedCountdownTitle)
            .putInt(KEY_COMPLETED_ROUNDS, snapshot.completedFocusRounds)
            .putBoolean(KEY_IS_BREAK, snapshot.isBreakSession)
            .apply()
    }
}
