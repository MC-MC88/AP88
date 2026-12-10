package com.mc88.applock88

import android.content.Context
import android.content.Intent
import android.os.Build
import android.os.Bundle
import android.view.WindowManager
import androidx.activity.OnBackPressedCallback
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import com.mc88.applock88.ui.AppLockTheme
import com.mc88.applock88.ui.PinGate

class LockActivity : AppCompatActivity() {
    private var target by mutableStateOf("")
    private var promptId by mutableStateOf(0)
    private var biometricOpen = false
    private var finishing = false

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        window.setFlags(WindowManager.LayoutParams.FLAG_SECURE, WindowManager.LayoutParams.FLAG_SECURE)
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O_MR1) {
            setShowWhenLocked(true)
            setTurnScreenOn(true)
        }
        enableEdgeToEdge()
        target = intent.getStringExtra("locked_package").orEmpty()
        showingFor = target
        onBackPressedDispatcher.addCallback(this, object : OnBackPressedCallback(true) {
            override fun handleOnBackPressed() {
                goHome()
            }
        })
        val store = Store.get(this)
        setContent {
            AppLockTheme(store.themeIndex) {
                PinGate(
                    title = null,
                    pkg = target,
                    bioId = promptId,
                    onBio = if (store.biometric && Biometrics.available(this)) ({ askBiometric() }) else null,
                    onSuccess = { unlock() },
                    onClose = { goHome() }
                )
            }
        }
        askBiometricIfAllowed()
    }

    override fun onNewIntent(intent: Intent) {
        super.onNewIntent(intent)
        setIntent(intent)
        target = intent.getStringExtra("locked_package").orEmpty()
        showingFor = target
        promptId += 1
        askBiometricIfAllowed()
    }

    private fun askBiometricIfAllowed() {
        val store = Store.get(this)
        if (store.biometric && Biometrics.available(this) && store.lockoutUntil < System.currentTimeMillis()) askBiometric()
    }

    private fun askBiometric() {
        if (biometricOpen) return
        biometricOpen = true
        Biometrics.prompt(this, onSuccess = { unlock() }, onEnd = { biometricOpen = false })
    }

    private fun unlock() {
        Store.get(this).registerSuccess()
        Session.unlock(target)
        finishing = true
        finishAndRemoveTask()
    }

    private fun goHome() {
        finishing = true
        startActivity(Intent(Intent.ACTION_MAIN).addCategory(Intent.CATEGORY_HOME).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK))
        finishAndRemoveTask()
    }

    override fun onStop() {
        super.onStop()
        if (!finishing && !biometricOpen && !isChangingConfigurations) finishAndRemoveTask()
    }

    override fun onDestroy() {
        if (showingFor == target) showingFor = null
        super.onDestroy()
    }

    companion object {
        @Volatile
        var showingFor: String? = null

        fun launch(context: Context, pkg: String) {
            if (showingFor == pkg) return
            context.startActivity(
                Intent(context, LockActivity::class.java)
                    .addFlags(Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP or Intent.FLAG_ACTIVITY_NO_ANIMATION)
                    .putExtra("locked_package", pkg)
            )
        }
    }
}
