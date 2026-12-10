package com.mc88.applock88

import android.os.Bundle
import android.view.WindowManager
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import com.mc88.applock88.ui.AppLockTheme
import com.mc88.applock88.ui.Root

class MainActivity : AppCompatActivity() {
    private var leftAt = 0L
    private var unlocked by mutableStateOf(false)

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        window.setFlags(WindowManager.LayoutParams.FLAG_SECURE, WindowManager.LayoutParams.FLAG_SECURE)
        enableEdgeToEdge()
        val store = Store.get(this)
        unlocked = !store.hasPin()
        setContent {
            AppLockTheme(store.themeIndex) {
                Root(this, unlocked) { unlocked = true }
            }
        }
    }

    override fun onStart() {
        super.onStart()
        val store = Store.get(this)
        if (store.hasPin() && leftAt != 0L && System.currentTimeMillis() - leftAt > 20_000L) unlocked = false
    }

    override fun onStop() {
        super.onStop()
        if (!isChangingConfigurations) leftAt = System.currentTimeMillis()
    }
}
