package com.patternforge.app.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import com.patternforge.app.model.AccentPalette

@Composable
fun PatternForgeTheme(
    darkMode: Boolean,
    accent: AccentPalette,
    content: @Composable () -> Unit
) {
    val (primary, secondary) = when (accent) {
        AccentPalette.CYBER_CYAN -> Color(0xFF38BDF8) to Color(0xFF818CF8)
        AccentPalette.QUANTUM_VIOLET -> Color(0xFFA855F7) to Color(0xFFEC4899)
        AccentPalette.EMERALD_MATRIX -> Color(0xFF10B981) to Color(0xFF06B6D4)
        AccentPalette.SOLAR_AMBER -> Color(0xFFF59E0B) to Color(0xFFEF4444)
    }

    val colors = if (darkMode) {
        darkColorScheme(
            primary = primary,
            secondary = secondary,
            background = Color(0xFF070B14),
            surface = Color(0xFF111827),
            surfaceVariant = Color(0xFF1E293B),
            onBackground = Color(0xFFF8FAFC),
            onSurface = Color(0xFFF8FAFC),
            onSurfaceVariant = Color(0xFF94A3B8)
        )
    } else {
        lightColorScheme(
            primary = primary,
            secondary = secondary,
            background = Color(0xFFF8FAFC),
            surface = Color(0xFFFFFFFF),
            surfaceVariant = Color(0xFFE2E8F0),
            onBackground = Color(0xFF0F172A),
            onSurface = Color(0xFF0F172A),
            onSurfaceVariant = Color(0xFF475569)
        )
    }

    MaterialTheme(
        colorScheme = colors,
        content = content
    )
}
