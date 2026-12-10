package com.mc88.applock88

import android.app.AlarmManager
import android.app.PendingIntent
import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.os.SystemClock

class RestartReceiver : BroadcastReceiver() {
    override fun onReceive(context: Context, intent: Intent) {
        start(context)
    }

    companion object {
        fun start(context: Context) {
            val store = Store.get(context)
            if (!store.protectionActive || Status.accessibility(context)) return
            runCatching { context.startForegroundService(Intent(context, LockService::class.java)) }
        }

        fun schedule(context: Context) {
            if (!Store.get(context).protectionActive) return
            val alarms = context.getSystemService(Context.ALARM_SERVICE) as AlarmManager
            val pending = PendingIntent.getBroadcast(
                context, 0, Intent(context, RestartReceiver::class.java),
                PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
            )
            alarms.set(AlarmManager.ELAPSED_REALTIME_WAKEUP, SystemClock.elapsedRealtime() + 4000, pending)
        }
    }
}
