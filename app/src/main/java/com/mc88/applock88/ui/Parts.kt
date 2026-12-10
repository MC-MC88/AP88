package com.mc88.applock88.ui

import android.view.HapticFeedbackConstants
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.produceState
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.withTransform
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.graphics.drawable.toBitmap
import com.mc88.applock88.R
import com.mc88.applock88.Store
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.delay
import kotlinx.coroutines.withContext
import kotlin.math.roundToInt

@Composable
fun Logo(size: Dp, modifier: Modifier = Modifier) {
    val p = LocalPalette.current
    Canvas(modifier.size(size)) {
        val unit = this.size.minDimension / 512f
        withTransform({ scale(unit, unit, Offset.Zero) }) {
            val shield = Path().apply {
                moveTo(256f, 92f)
                lineTo(388f, 140f)
                lineTo(388f, 256f)
                cubicTo(388f, 340f, 332f, 400f, 256f, 430f)
                cubicTo(180f, 400f, 124f, 340f, 124f, 256f)
                lineTo(124f, 140f)
                close()
            }
            drawPath(shield, p.primary)
            drawRoundRect(p.bg, Offset(206f, 238f), Size(100f, 84f), CornerRadius(16f, 16f))
            drawArc(p.bg, 180f, 180f, false, Offset(226f, 184f), Size(60f, 60f), style = Stroke(16f, cap = StrokeCap.Butt))
            drawLine(p.bg, Offset(226f, 214f), Offset(226f, 242f), 16f)
            drawLine(p.bg, Offset(286f, 214f), Offset(286f, 242f), 16f)
            drawCircle(p.primary, 11f, Offset(256f, 272f))
            drawRoundRect(p.primary, Offset(252f, 278f), Size(8f, 24f), CornerRadius(4f, 4f))
        }
    }
}

@Composable
fun Panel(modifier: Modifier = Modifier, content: @Composable () -> Unit) {
    val p = LocalPalette.current
    Box(
        modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(24.dp))
            .background(p.surface)
            .padding(18.dp)
    ) { content() }
}

@Composable
fun BigButton(text: String, onClick: () -> Unit, modifier: Modifier = Modifier, filled: Boolean = true, enabled: Boolean = true) {
    val p = LocalPalette.current
    Button(
        onClick = onClick,
        enabled = enabled,
        shape = RoundedCornerShape(18.dp),
        colors = ButtonDefaults.buttonColors(
            containerColor = if (filled) p.primary else p.surface,
            contentColor = if (filled) p.onPrimary else p.text,
            disabledContainerColor = p.surface,
            disabledContentColor = p.sub
        ),
        modifier = modifier.fillMaxWidth().height(54.dp)
    ) {
        Text(text, fontSize = 16.sp, fontWeight = FontWeight.SemiBold)
    }
}

@Composable
fun Pill(text: String, selected: Boolean, onClick: () -> Unit, modifier: Modifier = Modifier) {
    val p = LocalPalette.current
    Box(
        modifier
            .clip(RoundedCornerShape(50))
            .background(if (selected) p.primary else p.bg)
            .clickable(onClick = onClick)
            .padding(horizontal = 14.dp, vertical = 9.dp),
        contentAlignment = Alignment.Center
    ) {
        Text(text, fontSize = 14.sp, color = if (selected) p.onPrimary else p.text, fontWeight = FontWeight.Medium)
    }
}

@Composable
fun AppIcon(pkg: String, size: Dp) {
    val context = LocalContext.current
    val px = with(androidx.compose.ui.platform.LocalDensity.current) { size.roundToPx() }
    val icon by produceState<ImageBitmap?>(null, pkg) {
        value = withContext(Dispatchers.IO) {
            runCatching { context.packageManager.getApplicationIcon(pkg).toBitmap(px, px).asImageBitmap() }.getOrNull()
        }
    }
    val shown = icon
    if (shown != null) Image(shown, null, Modifier.size(size)) else Spacer(Modifier.size(size))
}

@Composable
private fun PadKey(label: String, enabled: Boolean, onClick: () -> Unit) {
    val p = LocalPalette.current
    val view = LocalView.current
    Box(
        Modifier
            .size(76.dp)
            .clip(CircleShape)
            .background(p.surface)
            .clickable(enabled = enabled) {
                view.performHapticFeedback(HapticFeedbackConstants.VIRTUAL_KEY)
                onClick()
            },
        contentAlignment = Alignment.Center
    ) {
        Text(label, fontSize = 26.sp, color = p.text, fontWeight = FontWeight.Medium)
    }
}

@Composable
fun PinDots(length: Int) {
    val p = LocalPalette.current
    Row(Modifier.height(28.dp), horizontalArrangement = Arrangement.spacedBy(12.dp), verticalAlignment = Alignment.CenterVertically) {
        repeat(length) { Box(Modifier.size(14.dp).clip(CircleShape).background(p.primary)) }
    }
}

@Composable
fun PinPad(pin: String, onChange: (String) -> Unit, enabled: Boolean, onBio: (() -> Unit)?) {
    Column(horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(14.dp)) {
        listOf(listOf("1", "2", "3"), listOf("4", "5", "6"), listOf("7", "8", "9")).forEach { row ->
            Row(horizontalArrangement = Arrangement.spacedBy(18.dp)) {
                row.forEach { d -> PadKey(d, enabled) { if (pin.length < 8) onChange(pin + d) } }
            }
        }
        Row(horizontalArrangement = Arrangement.spacedBy(18.dp)) {
            if (onBio != null) PadKey("☝", enabled) { onBio() } else Spacer(Modifier.size(76.dp))
            PadKey("0", enabled) { if (pin.length < 8) onChange(pin + "0") }
            PadKey("⌫", enabled) { if (pin.isNotEmpty()) onChange(pin.dropLast(1)) }
        }
    }
}

@Composable
fun PinGate(
    title: String?,
    pkg: String?,
    bioId: Int,
    onBio: (() -> Unit)?,
    onSuccess: () -> Unit,
    onClose: () -> Unit
) {
    val p = LocalPalette.current
    val context = LocalContext.current
    val store = Store.get(context)
    var pin by remember(bioId, pkg) { mutableStateOf("") }
    var wrong by remember { mutableIntStateOf(0) }
    var now by remember { mutableLongStateOf(System.currentTimeMillis()) }
    val shake = remember { Animatable(0f) }
    val remaining = ((store.lockoutUntil - now) / 1000L).coerceAtLeast(0L).toInt()
    val label = remember(pkg) {
        if (pkg.isNullOrEmpty()) "" else runCatching {
            val info = context.packageManager.getApplicationInfo(pkg, 0)
            context.packageManager.getApplicationLabel(info).toString()
        }.getOrDefault(pkg)
    }

    LaunchedEffect(Unit) {
        while (true) {
            now = System.currentTimeMillis()
            delay(500)
        }
    }
    LaunchedEffect(wrong) {
        if (wrong > 0) {
            repeat(3) {
                shake.animateTo(18f, tween(45))
                shake.animateTo(-18f, tween(45))
            }
            shake.animateTo(0f, tween(45))
        }
    }

    fun submit() {
        if (remaining > 0 || pin.length < 4) return
        if (store.checkPin(pin)) {
            store.registerSuccess()
            onSuccess()
        } else {
            store.registerFailure()
            pin = ""
            wrong += 1
        }
    }

    Column(
        Modifier
            .fillMaxSize()
            .background(p.bg)
            .statusBarsPadding()
            .navigationBarsPadding()
            .padding(horizontal = 24.dp, vertical = 16.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.SpaceBetween
    ) {
        Column(horizontalAlignment = Alignment.CenterHorizontally, modifier = Modifier.padding(top = 24.dp)) {
            if (!pkg.isNullOrEmpty()) AppIcon(pkg, 64.dp) else Logo(72.dp)
            Spacer(Modifier.height(14.dp))
            Text(
                title ?: if (label.isNotEmpty()) stringResource(R.string.locked_title, label) else stringResource(R.string.enter_pin),
                color = p.text, fontSize = 22.sp, fontWeight = FontWeight.Bold, textAlign = TextAlign.Center
            )
            Spacer(Modifier.height(6.dp))
            Text(
                if (remaining > 0) stringResource(R.string.too_many, remaining)
                else if (wrong > 0) stringResource(R.string.wrong_pin) else stringResource(R.string.enter_pin),
                color = if (remaining > 0 || wrong > 0) p.primary else p.sub, fontSize = 14.sp
            )
            Spacer(Modifier.height(18.dp))
            Box(Modifier.offset { IntOffset(shake.value.roundToInt(), 0) }) { PinDots(pin.length) }
        }
        PinPad(pin, { pin = it }, remaining == 0, onBio)
        Column(Modifier.padding(bottom = 8.dp)) {
            BigButton(stringResource(R.string.ok), { submit() }, enabled = pin.length >= 4 && remaining == 0)
            Spacer(Modifier.height(10.dp))
            BigButton(stringResource(R.string.close_app), onClose, filled = false)
        }
    }
}
