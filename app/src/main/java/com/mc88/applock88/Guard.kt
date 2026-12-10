package com.mc88.applock88

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.content.IntentFilter
import android.view.inputmethod.InputMethodManager
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.core.content.ContextCompat

object Session {
    private val unlocked = HashMap<String, Long>()

    var recent by mutableStateOf<List<String>>(emptyList())
        private set

    @Synchronized
    fun enter(pkg: String, graceMs: Long, now: Long): Boolean {
        for (entry in unlocked.entries) {
            if (entry.key != pkg && entry.value == 0L) entry.setValue(now)
        }
        val left = unlocked[pkg] ?: return false
        if (left == 0L || now - left < graceMs) {
            unlocked[pkg] = 0L
            return true
        }
        unlocked.remove(pkg)
        return false
    }

    @Synchronized
    fun unlock(pkg: String) {
        unlocked[pkg] = 0L
    }

    @Synchronized
    fun clear() {
        unlocked.clear()
    }

    @Synchronized
    fun note(pkg: String) {
        recent = (listOf(pkg) + recent.filter { it != pkg }).take(30)
    }
}

object Guard {
    val builtin: List<String> = listOf(
        "android",
        "com.android.systemui",
        "com.google.android.gms",
        "com.google.android.gsf",
        "com.google.android.permissioncontroller",
        "com.android.permissioncontroller",
        "com.android.intentresolver"
    )

    private var keyboards = emptySet<String>()
    private var keyboardsAt = 0L
    private var screenWatching = false

    private fun keyboardPackages(context: Context): Set<String> {
        val now = System.currentTimeMillis()
        if (now - keyboardsAt > 60_000L) {
            val manager = context.getSystemService(InputMethodManager::class.java)
            keyboards = runCatching { manager.enabledInputMethodList.map { it.packageName }.toSet() }.getOrDefault(emptySet())
            keyboardsAt = now
        }
        return keyboards
    }

    fun isIgnored(context: Context, store: Store, pkg: String): Boolean =
        pkg == context.packageName || pkg in builtin || pkg in store.ignoredApps || pkg in keyboardPackages(context)

    fun onWindow(context: Context, pkg: String) {
        val app = context.applicationContext
        val store = Store.get(app)
        if (!store.protectionActive) return
        if (isIgnored(app, store, pkg)) return
        Session.note(pkg)
        val allowed = Session.enter(pkg, store.graceMs, System.currentTimeMillis())
        if (!allowed && pkg in store.lockedApps) LockActivity.launch(app, pkg)
    }

    fun watchScreen(context: Context) {
        if (screenWatching) return
        screenWatching = true
        val receiver = object : BroadcastReceiver() {
            override fun onReceive(context: Context, intent: Intent) {
                if (Store.get(context).relockOnScreenOff) Session.clear()
            }
        }
        ContextCompat.registerReceiver(
            context.applicationContext,
            receiver,
            IntentFilter(Intent.ACTION_SCREEN_OFF),
            ContextCompat.RECEIVER_NOT_EXPORTED
        )
    }
}
