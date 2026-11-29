package com.lumetime.app.core

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import com.lumetime.app.data.FocusTimerStore

/**
 * Handles one-tap notification actions ("Start Break", "+5m Focus", "Dismiss")
 * without forcing the user to open the full UI.
 */
class FocusTimerActionReceiver : BroadcastReceiver() {

    override fun onReceive(context: Context, intent: Intent?) {
        val action = intent?.action ?: return
        val now = System.currentTimeMillis()
        var snapshot = FocusTimerStore.load(context)

        when (action) {
            ACTION_START_BREAK -> {
                snapshot = FocusTimerEngine.startRecommendedBreak(snapshot, now)
                FocusTimerStore.save(context, snapshot)
                TimerAlertManager.syncFocusAlarm(context, snapshot)
                TimerAlertManager.cancelFocusNotification(context)
            }

            ACTION_EXTEND_5M -> {
                snapshot = FocusTimerEngine.startExtendFocus(snapshot, 5, now)
                FocusTimerStore.save(context, snapshot)
                TimerAlertManager.syncFocusAlarm(context, snapshot)
                TimerAlertManager.cancelFocusNotification(context)
            }

            ACTION_DISMISS -> {
                snapshot = snapshot.copy(completedAcknowledged = true)
                FocusTimerStore.save(context, snapshot)
                TimerAlertManager.cancelFocusNotification(context)
            }
        }
    }

    companion object {
        const val ACTION_START_BREAK = "com.lumetime.app.ACTION_START_BREAK"
        const val ACTION_EXTEND_5M = "com.lumetime.app.ACTION_EXTEND_5M"
        const val ACTION_DISMISS = "com.lumetime.app.ACTION_DISMISS"
    }
}
