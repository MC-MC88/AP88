package com.mc88.applock88.ui

import android.Manifest
import android.app.admin.DevicePolicyManager
import android.content.ComponentName
import android.content.Context
import android.content.Intent
import android.net.Uri
import android.os.Build
import android.provider.Settings
import android.widget.Toast
import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.appcompat.app.AppCompatActivity
import androidx.appcompat.app.AppCompatDelegate
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.os.LocaleListCompat
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import com.mc88.applock88.AdminReceiver
import com.mc88.applock88.Biometrics
import com.mc88.applock88.BuildConfig
import com.mc88.applock88.Guard
import com.mc88.applock88.LockService
import com.mc88.applock88.R
import com.mc88.applock88.RestartReceiver
import com.mc88.applock88.Session
import com.mc88.applock88.Status
import com.mc88.applock88.Store
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

data class AppEntry(val pkg: String, val label: String)

@Composable
fun rememberResumeTick(): Int {
    val activity = LocalContext.current.findActivity() as? AppCompatActivity
    var tick by remember { mutableIntStateOf(0) }
    DisposableEffect(activity) {
        val observer = LifecycleEventObserver { _, event -> if (event == Lifecycle.Event.ON_RESUME) tick += 1 }
        activity?.lifecycle?.addObserver(observer)
        onDispose { activity?.lifecycle?.removeObserver(observer) }
    }
    return tick
}

@Composable
fun Root(activity: AppCompatActivity, unlocked: Boolean, onOpen: () -> Unit) {
    val p = LocalPalette.current
    val store = Store.get(activity)
    var bioId by remember { mutableIntStateOf(0) }
    Box(Modifier.fillMaxSize().background(p.bg)) {
        if (!unlocked) {
            LaunchedEffect(Unit) {
                if (store.biometric && Biometrics.available(activity)) Biometrics.prompt(activity, onSuccess = onOpen, onEnd = {})
            }
            PinGate(
                title = stringResource(R.string.app_name),
                pkg = null,
                bioId = bioId,
                onBio = if (store.biometric && Biometrics.available(activity)) ({ Biometrics.prompt(activity, onSuccess = onOpen, onEnd = { bioId += 1 }) }) else null,
                onSuccess = onOpen,
                onClose = { activity.finish() }
            )
        } else {
            Main()
        }
    }
}

@Composable
private fun Main() {
    var screen by rememberSaveable { mutableStateOf("home") }
    BackHandler(enabled = screen != "home") { screen = if (screen == "helpers" || screen == "pin") "settings" else "home" }
    when (screen) {
        "apps" -> AppsScreen { screen = "home" }
        "settings" -> SettingsScreen({ screen = "home" }, { screen = it })
        "helpers" -> HelpersScreen { screen = "settings" }
        "pin" -> PinSetupScreen { screen = "settings" }
        else -> HomeScreen { screen = it }
    }
}

@Composable
private fun TopBar(title: String, onBack: () -> Unit) {
    val p = LocalPalette.current
    Row(Modifier.fillMaxWidth().padding(vertical = 12.dp), verticalAlignment = Alignment.CenterVertically) {
        Box(
            Modifier.size(44.dp).clip(RoundedCornerShape(14.dp)).background(p.surface).clickable(onClick = onBack),
            contentAlignment = Alignment.Center
        ) { Text("‹", fontSize = 28.sp, color = p.text) }
        Spacer(Modifier.width(14.dp))
        Text(title, fontSize = 26.sp, fontWeight = FontWeight.Bold, color = p.text)
    }
}

@Composable
private fun Screen(title: String?, onBack: (() -> Unit)?, content: @Composable ColumnScope.() -> Unit) {
    val p = LocalPalette.current
    Column(
        Modifier
            .fillMaxSize()
            .background(p.bg)
            .statusBarsPadding()
            .navigationBarsPadding()
            .padding(horizontal = 18.dp)
    ) {
        if (title != null && onBack != null) TopBar(title, onBack)
        content()
    }
}

@Composable
private fun Section(text: String) {
    val p = LocalPalette.current
    Text(text.uppercase(), fontSize = 12.sp, color = p.sub, fontWeight = FontWeight.SemiBold, modifier = Modifier.padding(top = 18.dp, bottom = 8.dp, start = 4.dp))
}

@Composable
private fun InfoRow(title: String, sub: String?, trailing: @Composable () -> Unit, onClick: (() -> Unit)? = null) {
    val p = LocalPalette.current
    Row(
        Modifier.fillMaxWidth().then(if (onClick != null) Modifier.clip(RoundedCornerShape(14.dp)).clickable(onClick = onClick) else Modifier).padding(vertical = 10.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Column(Modifier.weight(1f)) {
            Text(title, fontSize = 16.sp, color = p.text, fontWeight = FontWeight.Medium)
            if (sub != null) Text(sub, fontSize = 13.sp, color = p.sub)
        }
        Spacer(Modifier.width(10.dp))
        trailing()
    }
}

@Composable
private fun Toggle(checked: Boolean, onChange: (Boolean) -> Unit) {
    val p = LocalPalette.current
    Switch(
        checked, onChange,
        colors = SwitchDefaults.colors(checkedThumbColor = p.onPrimary, checkedTrackColor = p.primary, uncheckedThumbColor = p.sub, uncheckedTrackColor = p.bg, uncheckedBorderColor = p.sub)
    )
}

@Composable
private fun StatusAction(ok: Boolean, action: String, onClick: () -> Unit) {
    val p = LocalPalette.current
    if (ok) Text("✓", fontSize = 22.sp, color = p.primary, fontWeight = FontWeight.Bold)
    else Pill(action, true, onClick)
}

@Composable
private fun HomeScreen(go: (String) -> Unit) {
    val context = LocalContext.current
    val p = LocalPalette.current
    val store = Store.get(context)
    val tick = rememberResumeTick()
    val acc = remember(tick) { Status.accessibility(context) }
    val usage = remember(tick) { Status.usage(context) }
    val overlay = remember(tick) { Status.overlay(context) }
    val notif = remember(tick) { Status.notifications(context) }
    val battery = remember(tick) { Status.battery(context) }
    var admin by remember(tick) { mutableStateOf(Status.admin(context)) }
    val ready = acc || (usage && overlay)
    val notifLauncher = rememberLauncherForActivityResult(ActivityResultContracts.RequestPermission()) {}

    fun start() {
        if (!store.hasPin()) {
            go("pin")
            return
        }
        if (!ready) {
            Toast.makeText(context, R.string.need_engine, Toast.LENGTH_LONG).show()
            return
        }
        store.saveProtection(true)
        if (!acc) RestartReceiver.start(context)
    }

    fun stop() {
        store.saveProtection(false)
        context.stopService(Intent(context, LockService::class.java))
        Session.clear()
    }

    fun protectSystem() {
        val pm = context.packageManager
        val candidates = listOf(
            "com.android.settings", "com.google.android.packageinstaller", "com.android.packageinstaller",
            "com.samsung.android.packageinstaller", "com.android.vending"
        )
        val found = candidates.filter { runCatching { pm.getPackageInfo(it, 0) }.isSuccess }
        store.addLocked(found)
        Toast.makeText(context, context.getString(R.string.protect_done, found.size), Toast.LENGTH_SHORT).show()
    }

    Screen(null, null) {
        Column(Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(bottom = 24.dp)) {
            Row(Modifier.padding(top = 18.dp, bottom = 14.dp), verticalAlignment = Alignment.CenterVertically) {
                Logo(48.dp)
                Spacer(Modifier.width(12.dp))
                Column {
                    Text(stringResource(R.string.app_name), fontSize = 26.sp, fontWeight = FontWeight.Bold, color = p.text)
                    Text(stringResource(R.string.tagline), fontSize = 14.sp, color = p.sub)
                }
            }
            Panel {
                Column(horizontalAlignment = Alignment.CenterHorizontally, modifier = Modifier.fillMaxWidth()) {
                    Logo(96.dp)
                    Spacer(Modifier.height(10.dp))
                    Text(
                        stringResource(if (store.protectionActive) R.string.status_active else R.string.status_inactive),
                        fontSize = 22.sp, fontWeight = FontWeight.Bold, color = if (store.protectionActive) p.primary else p.text
                    )
                    Text(
                        stringResource(R.string.apps_locked, store.lockedApps.size),
                        fontSize = 14.sp, color = p.sub
                    )
                    Spacer(Modifier.height(16.dp))
                    if (store.protectionActive) BigButton(stringResource(R.string.stop), { stop() }, filled = false)
                    else BigButton(stringResource(R.string.start), { start() })
                }
            }
            if (!store.hasPin()) {
                Spacer(Modifier.height(12.dp))
                Panel { InfoRow(stringResource(R.string.set_pin_first), stringResource(R.string.pin_rules), { Pill(stringResource(R.string.set_pin), true, { go("pin") }) }) }
            }
            Section(stringResource(R.string.engine_title))
            Panel {
                Column {
                    InfoRow(stringResource(R.string.engine_acc), stringResource(R.string.engine_acc_sub), { StatusAction(acc, stringResource(R.string.enable)) { context.startActivity(Intent(Settings.ACTION_ACCESSIBILITY_SETTINGS)) } })
                    if (!acc) {
                        InfoRow(stringResource(R.string.engine_usage), stringResource(R.string.engine_usage_sub), { StatusAction(usage, stringResource(R.string.enable)) { context.startActivity(Intent(Settings.ACTION_USAGE_ACCESS_SETTINGS)) } })
                        InfoRow(stringResource(R.string.engine_overlay), stringResource(R.string.engine_overlay_sub), { StatusAction(overlay, stringResource(R.string.enable)) { context.startActivity(Intent(Settings.ACTION_MANAGE_OVERLAY_PERMISSION, Uri.parse("package:${context.packageName}"))) } })
                    }
                }
            }
            Section(stringResource(R.string.reliability))
            Panel {
                Column {
                    if (Build.VERSION.SDK_INT >= 33) {
                        InfoRow(stringResource(R.string.notif), stringResource(R.string.notif_sub), { StatusAction(notif, stringResource(R.string.enable)) { notifLauncher.launch(Manifest.permission.POST_NOTIFICATIONS) } })
                    }
                    InfoRow(stringResource(R.string.battery), stringResource(R.string.battery_sub), { StatusAction(battery, stringResource(R.string.enable)) {
                        context.startActivity(Intent(Settings.ACTION_REQUEST_IGNORE_BATTERY_OPTIMIZATIONS, Uri.parse("package:${context.packageName}")))
                    } })
                    InfoRow(stringResource(R.string.admin), stringResource(R.string.admin_sub), {
                        Toggle(admin) { on ->
                            val dpm = context.getSystemService(Context.DEVICE_POLICY_SERVICE) as DevicePolicyManager
                            val component = ComponentName(context, AdminReceiver::class.java)
                            if (on) {
                                context.startActivity(
                                    Intent(DevicePolicyManager.ACTION_ADD_DEVICE_ADMIN)
                                        .putExtra(DevicePolicyManager.EXTRA_DEVICE_ADMIN, component)
                                        .putExtra(DevicePolicyManager.EXTRA_ADD_EXPLANATION, context.getString(R.string.admin_explain))
                                )
                            } else {
                                dpm.removeActiveAdmin(component)
                                admin = false
                            }
                        }
                    })
                }
            }
            Section(stringResource(R.string.quick_title))
            Panel {
                Column {
                    InfoRow(stringResource(R.string.choose_apps), stringResource(R.string.apps_locked, store.lockedApps.size), { Text("›", fontSize = 24.sp, color = p.sub) }) { go("apps") }
                    InfoRow(stringResource(R.string.protect_system), stringResource(R.string.protect_system_sub), { Text("›", fontSize = 24.sp, color = p.sub) }) { protectSystem() }
                    InfoRow(stringResource(R.string.settings_title), null, { Text("›", fontSize = 24.sp, color = p.sub) }) { go("settings") }
                }
            }
            Spacer(Modifier.height(18.dp))
            Text(stringResource(R.string.privacy_line), fontSize = 12.sp, color = p.sub, modifier = Modifier.fillMaxWidth(), textAlign = androidx.compose.ui.text.style.TextAlign.Center)
        }
    }
}

@Composable
private fun AppsScreen(onBack: () -> Unit) {
    val context = LocalContext.current
    val p = LocalPalette.current
    val store = Store.get(context)
    var apps by remember { mutableStateOf<List<AppEntry>>(emptyList()) }
    var query by remember { mutableStateOf("") }
    var onlyLocked by remember { mutableStateOf(false) }

    LaunchedEffect(Unit) {
        apps = withContext(Dispatchers.IO) {
            val pm = context.packageManager
            val intent = Intent(Intent.ACTION_MAIN).addCategory(Intent.CATEGORY_LAUNCHER)
            pm.queryIntentActivities(intent, 0)
                .filter { it.activityInfo.packageName != context.packageName }
                .distinctBy { it.activityInfo.packageName }
                .map { AppEntry(it.activityInfo.packageName, it.loadLabel(pm).toString()) }
                .sortedBy { it.label.lowercase() }
        }
    }

    val shown = remember(apps, query, onlyLocked, store.lockedApps) {
        apps.filter { (!onlyLocked || it.pkg in store.lockedApps) && it.label.contains(query, ignoreCase = true) }
    }

    Screen(stringResource(R.string.choose_apps), onBack) {
        OutlinedTextField(
            value = query, onValueChange = { query = it }, singleLine = true,
            placeholder = { Text(stringResource(R.string.search_hint)) },
            shape = RoundedCornerShape(18.dp), modifier = Modifier.fillMaxWidth()
        )
        Row(Modifier.padding(vertical = 10.dp), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            Pill(stringResource(R.string.filter_all), !onlyLocked, { onlyLocked = false })
            Pill(stringResource(R.string.filter_locked, store.lockedApps.size), onlyLocked, { onlyLocked = true })
        }
        LazyColumn(Modifier.weight(1f)) {
            items(shown, key = { it.pkg }) { app ->
                Row(Modifier.fillMaxWidth().padding(vertical = 8.dp), verticalAlignment = Alignment.CenterVertically) {
                    AppIcon(app.pkg, 42.dp)
                    Spacer(Modifier.width(14.dp))
                    Text(app.label, fontSize = 16.sp, color = p.text, modifier = Modifier.weight(1f), maxLines = 1)
                    Toggle(app.pkg in store.lockedApps) { store.setLocked(app.pkg, it) }
                }
            }
        }
    }
}

@Composable
private fun SettingsScreen(onBack: () -> Unit, go: (String) -> Unit) {
    val context = LocalContext.current
    val p = LocalPalette.current
    val store = Store.get(context)
    val delays = listOf(0L to R.string.delay_now, 5_000L to R.string.delay_5s, 15_000L to R.string.delay_15s, 30_000L to R.string.delay_30s, 60_000L to R.string.delay_1m, 300_000L to R.string.delay_5m)
    val language = AppCompatDelegate.getApplicationLocales().toLanguageTags()

    Screen(stringResource(R.string.settings_title), onBack) {
        Column(Modifier.weight(1f).verticalScroll(rememberScrollState()).padding(bottom = 24.dp)) {
            Section(stringResource(R.string.theme))
            Panel {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Palettes.chunked(3).forEach { row ->
                        Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                            row.forEach { palette ->
                                val index = Palettes.indexOf(palette)
                                Column(
                                    Modifier.weight(1f).clip(RoundedCornerShape(16.dp)).background(palette.bg)
                                        .border(2.dp, if (store.themeIndex == index) p.primary else palette.sub.copy(alpha = 0.3f), RoundedCornerShape(16.dp))
                                        .clickable { store.saveTheme(index) }.padding(10.dp),
                                    horizontalAlignment = Alignment.CenterHorizontally
                                ) {
                                    Box(Modifier.fillMaxWidth().height(26.dp).clip(RoundedCornerShape(8.dp)).background(palette.surface)) {
                                        Box(Modifier.padding(6.dp).size(14.dp).clip(RoundedCornerShape(50)).background(palette.primary))
                                    }
                                    Spacer(Modifier.height(6.dp))
                                    Text(palette.name, fontSize = 11.sp, color = palette.text, maxLines = 1)
                                }
                            }
                        }
                    }
                }
            }
            Section(stringResource(R.string.language))
            Panel {
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    Pill(stringResource(R.string.lang_system), language.isEmpty(), { AppCompatDelegate.setApplicationLocales(LocaleListCompat.getEmptyLocaleList()) })
                    Pill("English", language.startsWith("en"), { AppCompatDelegate.setApplicationLocales(LocaleListCompat.forLanguageTags("en")) })
                    Pill("Français", language.startsWith("fr"), { AppCompatDelegate.setApplicationLocales(LocaleListCompat.forLanguageTags("fr")) })
                }
            }
            Section(stringResource(R.string.relock_delay))
            Panel {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text(stringResource(R.string.relock_delay_sub), fontSize = 13.sp, color = p.sub)
                    delays.chunked(3).forEach { row ->
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            row.forEach { (value, label) -> Pill(stringResource(label), store.graceMs == value, { store.saveGrace(value) }) }
                        }
                    }
                }
            }
            Section(stringResource(R.string.security))
            Panel {
                Column {
                    InfoRow(stringResource(R.string.relock_screen_off), stringResource(R.string.relock_screen_off_sub), { Toggle(store.relockOnScreenOff) { store.saveRelockOnScreenOff(it) } })
                    if (Biometrics.available(context)) {
                        InfoRow(stringResource(R.string.biometric), stringResource(R.string.biometric_sub), { Toggle(store.biometric) { store.saveBiometric(it) } })
                    }
                    InfoRow(stringResource(R.string.change_pin), null, { Text("›", fontSize = 24.sp, color = p.sub) }) { go("pin") }
                    InfoRow(stringResource(R.string.helpers_title), stringResource(R.string.helpers_sub), { Text("›", fontSize = 24.sp, color = p.sub) }) { go("helpers") }
                }
            }
            Spacer(Modifier.height(18.dp))
            Text(stringResource(R.string.version, BuildConfig.VERSION_NAME), fontSize = 12.sp, color = p.sub, modifier = Modifier.fillMaxWidth(), textAlign = androidx.compose.ui.text.style.TextAlign.Center)
            Text(stringResource(R.string.copyright), fontSize = 12.sp, color = p.sub, modifier = Modifier.fillMaxWidth(), textAlign = androidx.compose.ui.text.style.TextAlign.Center)
        }
    }
}

@Composable
private fun HelpersScreen(onBack: () -> Unit) {
    val context = LocalContext.current
    val p = LocalPalette.current
    val store = Store.get(context)
    val pm = context.packageManager
    val entries = remember(Session.recent, store.ignoredApps) { (Session.recent + store.ignoredApps).distinct() }

    Screen(stringResource(R.string.helpers_title), onBack) {
        Column(Modifier.weight(1f).verticalScroll(rememberScrollState()).padding(bottom = 24.dp)) {
            Text(stringResource(R.string.helpers_explain), fontSize = 14.sp, color = p.sub, modifier = Modifier.padding(bottom = 12.dp))
            Panel {
                Column {
                    if (entries.isEmpty()) Text(stringResource(R.string.helpers_empty), fontSize = 14.sp, color = p.sub)
                    entries.forEach { pkg ->
                        val label = remember(pkg) { runCatching { pm.getApplicationLabel(pm.getApplicationInfo(pkg, 0)).toString() }.getOrDefault(pkg) }
                        InfoRow(label, pkg, { Toggle(pkg in store.ignoredApps) { store.setIgnored(pkg, it) } })
                    }
                }
            }
            Section(stringResource(R.string.helpers_builtin))
            Panel { Text(Guard.builtin.joinToString("\n"), fontSize = 12.sp, color = p.sub) }
        }
    }
}

@Composable
private fun PinSetupScreen(onBack: () -> Unit) {
    val context = LocalContext.current
    val store = Store.get(context)
    var stage by remember { mutableIntStateOf(if (store.hasPin()) 0 else 1) }
    var first by remember { mutableStateOf("") }
    var pin by remember { mutableStateOf("") }
    var message by remember { mutableStateOf("") }
    val p = LocalPalette.current
    val wrong = stringResource(R.string.wrong_pin)
    val mismatch = stringResource(R.string.pin_mismatch)
    val saved = stringResource(R.string.pin_saved)

    fun next() {
        if (pin.length < 4) return
        when (stage) {
            0 -> if (store.checkPin(pin)) { stage = 1; message = "" } else message = wrong
            1 -> { first = pin; stage = 2; message = "" }
            else -> if (pin == first) {
                store.setPin(pin)
                Toast.makeText(context, saved, Toast.LENGTH_SHORT).show()
                onBack()
            } else {
                message = mismatch
                stage = 1
            }
        }
        pin = ""
    }

    Screen(stringResource(R.string.change_pin), onBack) {
        Column(Modifier.fillMaxSize(), horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.SpaceBetween) {
            Column(horizontalAlignment = Alignment.CenterHorizontally, modifier = Modifier.padding(top = 12.dp)) {
                Text(
                    stringResource(when (stage) { 0 -> R.string.current_pin; 1 -> R.string.new_pin; else -> R.string.confirm_pin }),
                    fontSize = 20.sp, fontWeight = FontWeight.Bold, color = p.text
                )
                Text(if (message.isEmpty()) stringResource(R.string.pin_rules) else message, fontSize = 14.sp, color = if (message.isEmpty()) p.sub else p.primary)
                Spacer(Modifier.height(18.dp))
                PinDots(pin.length)
            }
            PinPad(pin, { pin = it }, true, null)
            BigButton(stringResource(R.string.continue_label), { next() }, enabled = pin.length >= 4, modifier = Modifier.padding(bottom = 8.dp))
        }
    }
}
