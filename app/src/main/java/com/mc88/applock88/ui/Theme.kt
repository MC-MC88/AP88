package com.mc88.applock88.ui

import android.app.Activity
import android.content.Context
import android.content.ContextWrapper
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.SideEffect
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.luminance
import androidx.compose.ui.platform.LocalView
import androidx.core.view.WindowCompat

class Palette(
    val name: String,
    val dark: Boolean,
    val bg: Color,
    val surface: Color,
    val primary: Color,
    val text: Color,
    val sub: Color
) {
    val onPrimary: Color get() = if (primary.luminance() > 0.5f) Color.Black else Color.White
}

val Palettes = listOf(
    Palette("Dark Blue", true, Color(0xFF0B132B), Color(0xFF1C2541), Color(0xFF5BC0BE), Color(0xFFFFFFFF), Color(0xFF8D99AE)),
    Palette("Cyber Punk", true, Color(0xFF1A1A1A), Color(0xFF2D2D2D), Color(0xFFFF5722), Color(0xFFFFFFFF), Color(0xFFB0B0B0)),
    Palette("Rose Pink", false, Color(0xFFFFF0F5), Color(0xFFFFDDE6), Color(0xFFE91E63), Color(0xFF333333), Color(0xFF888888)),
    Palette("Pastel Purple", false, Color(0xFFE0F7FA), Color(0xFFB2EBF2), Color(0xFF9C27B0), Color(0xFF333333), Color(0xFF6F6F6F)),
    Palette("Clean Light", false, Color(0xFFFFFFFF), Color(0xFFF1F3F5), Color(0xFF2196F3), Color(0xFF000000), Color(0xFF757575)),
    Palette("AMOLED Black", true, Color(0xFF000000), Color(0xFF121212), Color(0xFFFFFFFF), Color(0xFFFFFFFF), Color(0xFFAAAAAA))
)

val LocalPalette = staticCompositionLocalOf { Palettes[0] }

fun Context.findActivity(): Activity? {
    var current = this
    while (current is ContextWrapper) {
        if (current is Activity) return current
        current = current.baseContext
    }
    return null
}

@Composable
fun AppLockTheme(index: Int, content: @Composable () -> Unit) {
    val palette = Palettes[index.coerceIn(0, Palettes.size - 1)]
    val view = LocalView.current
    SideEffect {
        val window = view.context.findActivity()?.window
        if (window != null) {
            val controller = WindowCompat.getInsetsController(window, view)
            controller.isAppearanceLightStatusBars = !palette.dark
            controller.isAppearanceLightNavigationBars = !palette.dark
        }
    }
    val scheme = if (palette.dark) {
        darkColorScheme(
            primary = palette.primary, onPrimary = palette.onPrimary,
            background = palette.bg, onBackground = palette.text,
            surface = palette.surface, onSurface = palette.text,
            surfaceVariant = palette.surface, onSurfaceVariant = palette.sub,
            outline = palette.sub
        )
    } else {
        lightColorScheme(
            primary = palette.primary, onPrimary = palette.onPrimary,
            background = palette.bg, onBackground = palette.text,
            surface = palette.surface, onSurface = palette.text,
            surfaceVariant = palette.surface, onSurfaceVariant = palette.sub,
            outline = palette.sub
        )
    }
    androidx.compose.runtime.CompositionLocalProvider(LocalPalette provides palette) {
        MaterialTheme(colorScheme = scheme, content = content)
    }
}
