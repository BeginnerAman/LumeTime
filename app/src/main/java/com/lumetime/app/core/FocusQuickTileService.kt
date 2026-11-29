package com.lumetime.app.core

import android.os.Build
import android.service.quicksettings.Tile
import android.service.quicksettings.TileService
import androidx.annotation.RequiresApi
import com.lumetime.app.data.FocusTimerStore

/**
 * Zero-drain Android Quick Settings Tile allowing 1-tap Focus Timer Start/Pause
 * directly from the notification shade without keeping any background service alive.
 */
@RequiresApi(Build.VERSION_CODES.N)
class FocusQuickTileService : TileService() {

    override fun onStartListening() {
        super.onStartListening()
        refreshTile()
    }

    override fun onClick() {
        super.onClick()
        val now = System.currentTimeMillis()
        var snapshot = FocusTimerStore.load(this)
        if (!snapshot.isTimerRunning && snapshot.timerRemainingMillis <= 0L) {
            snapshot = FocusTimerEngine.selectPreset(snapshot, FocusTimerEngine.DEFAULT_POMODORO_MILLIS)
        }
        snapshot = FocusTimerEngine.toggleTimer(snapshot, now)
        FocusTimerStore.save(this, snapshot)
        TimerAlertManager.syncFocusAlarm(this, snapshot)
        refreshTile()
    }

    private fun refreshTile() {
        val tile = qsTile ?: return
        val now = System.currentTimeMillis()
        val snapshot = FocusTimerStore.load(this)
        if (snapshot.isTimerRunning && !FocusTimerEngine.isTimerCompleted(snapshot, now)) {
            val rem = FocusTimerEngine.remainingTimerMillis(snapshot, now)
            tile.state = Tile.STATE_ACTIVE
            tile.label = "Focus ${FocusTimerEngine.formatMmSs(rem)}"
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
                tile.subtitle = snapshot.sessionLabel
            }
        } else {
            tile.state = Tile.STATE_INACTIVE
            tile.label = "LumeTime Focus"
            if (Build.VERSION_CODES.SDK_INT >= Build.VERSION_CODES.Q) {
                tile.subtitle = "Tap to start"
            }
        }
        tile.updateTile()
    }
}
