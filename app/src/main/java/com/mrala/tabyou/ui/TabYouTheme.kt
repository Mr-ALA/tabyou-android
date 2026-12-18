package com.mrala.tabyou.ui

import androidx.compose.runtime.compositionLocalOf
import androidx.compose.ui.graphics.Color
import com.mrala.tabyou.ThemePalette

data class TabYouColors(
    val bgFrame: Color,
    val bgSidebar: Color,
    val bgSurface: Color,
    val bgSurfaceHover: Color,
    val accent: Color,
    val divider: Color,
    val textPrimary: Color,
    val textSecondary: Color,
    val textMuted: Color,
    val isLight: Boolean
)

fun paletteToColors(palette: ThemePalette, isDark: Boolean = true): TabYouColors {
    if (!isDark) {
        return when (palette) {
            ThemePalette.MIDNIGHT_COBALT -> TabYouColors(
                bgFrame = Color(0xFFE8EEF7),
                bgSidebar = Color(0xFFF3F6FB),
                bgSurface = Color(0xFFFFFFFF),
                bgSurfaceHover = Color(0xFFE1E8F5),
                accent = Color(0xFF2563EB),
                divider = Color(0xFFCBD5E1),
                textPrimary = Color(0xFF0F172A),
                textSecondary = Color(0xFF475569),
                textMuted = Color(0xFF64748B),
                isLight = true
            )
            ThemePalette.NORDIC_FROST -> TabYouColors(
                bgFrame = Color(0xFFE5ECF2),
                bgSidebar = Color(0xFFF0F4F8),
                bgSurface = Color(0xFFFFFFFF),
                bgSurfaceHover = Color(0xFFDCE6F0),
                accent = Color(0xFF0284C7),
                divider = Color(0xFFC8D6E5),
                textPrimary = Color(0xFF1E293B),
                textSecondary = Color(0xFF475569),
                textMuted = Color(0xFF64748B),
                isLight = true
            )
            ThemePalette.EMERALD_FOREST -> TabYouColors(
                bgFrame = Color(0xFFE4F3EC),
                bgSidebar = Color(0xFFF0F9F4),
                bgSurface = Color(0xFFFFFFFF),
                bgSurfaceHover = Color(0xFFD6EDE2),
                accent = Color(0xFF059669),
                divider = Color(0xFFBCE0CE),
                textPrimary = Color(0xFF064E3B),
                textSecondary = Color(0xFF047857),
                textMuted = Color(0xFF347D64),
                isLight = true
            )
            ThemePalette.AMETHYST_DUSK -> TabYouColors(
                bgFrame = Color(0xFFECE8F7),
                bgSidebar = Color(0xFFF5F2FC),
                bgSurface = Color(0xFFFFFFFF),
                bgSurfaceHover = Color(0xFFE3DCF5),
                accent = Color(0xFF7C3AED),
                divider = Color(0xFFD4C9EE),
                textPrimary = Color(0xFF1E1B4B),
                textSecondary = Color(0xFF4C1D95),
                textMuted = Color(0xFF6D28D9),
                isLight = true
            )
            ThemePalette.CRIMSON_CARBON -> TabYouColors(
                bgFrame = Color(0xFFF7E8EC),
                bgSidebar = Color(0xFFFCF2F4),
                bgSurface = Color(0xFFFFFFFF),
                bgSurfaceHover = Color(0xFFF2D8DF),
                accent = Color(0xFFE11D48),
                divider = Color(0xFFEAC7D0),
                textPrimary = Color(0xFF4C0519),
                textSecondary = Color(0xFF881337),
                textMuted = Color(0xFF9F1239),
                isLight = true
            )
            ThemePalette.DAYLIGHT_PAPER -> TabYouColors(
                bgFrame = Color(0xFFE8EEF5),
                bgSidebar = Color(0xFFF4F7FB),
                bgSurface = Color(0xFFFFFFFF),
                bgSurfaceHover = Color(0xFFE2E8F0),
                accent = Color(0xFF2563EB),
                divider = Color(0xFFCBD5E1),
                textPrimary = Color(0xFF0F172A),
                textSecondary = Color(0xFF475569),
                textMuted = Color(0xFF64748B),
                isLight = true
            )
        }
    }
    return when (palette) {
    ThemePalette.MIDNIGHT_COBALT -> TabYouColors(
        bgFrame = Color(0xFF0D0F15),
        bgSidebar = Color(0xFF12151E),
        bgSurface = Color(0xFF1C202E),
        bgSurfaceHover = Color(0xFF252B3D),
        accent = Color(0xFF4C8DFF),
        divider = Color(0xFF232838),
        textPrimary = Color(0xFFF1F5F9),
        textSecondary = Color(0xFF94A3B8),
        textMuted = Color(0xFF64748B),
        isLight = false
    )
    ThemePalette.NORDIC_FROST -> TabYouColors(
        bgFrame = Color(0xFF191D24),
        bgSidebar = Color(0xFF202630),
        bgSurface = Color(0xFF2A313E),
        bgSurfaceHover = Color(0xFF343D4D),
        accent = Color(0xFF88C0D0),
        divider = Color(0xFF343D4D),
        textPrimary = Color(0xFFECEFF4),
        textSecondary = Color(0xFFD8DEE9),
        textMuted = Color(0xFF81A1C1),
        isLight = false
    )
    ThemePalette.EMERALD_FOREST -> TabYouColors(
        bgFrame = Color(0xFF0B1411),
        bgSidebar = Color(0xFF101C18),
        bgSurface = Color(0xFF182A24),
        bgSurfaceHover = Color(0xFF213830),
        accent = Color(0xFF34D399),
        divider = Color(0xFF22362F),
        textPrimary = Color(0xFFECFDF5),
        textSecondary = Color(0xFFA7F3D0),
        textMuted = Color(0xFF6EE7B7),
        isLight = false
    )
    ThemePalette.AMETHYST_DUSK -> TabYouColors(
        bgFrame = Color(0xFF120F1C),
        bgSidebar = Color(0xFF181426),
        bgSurface = Color(0xFF231E36),
        bgSurfaceHover = Color(0xFF2E2847),
        accent = Color(0xFFA78BFA),
        divider = Color(0xFF2D2744),
        textPrimary = Color(0xFFF5F3FF),
        textSecondary = Color(0xFFC4B5FD),
        textMuted = Color(0xFF8B5CF6),
        isLight = false
    )
    ThemePalette.CRIMSON_CARBON -> TabYouColors(
        bgFrame = Color(0xFF130E10),
        bgSidebar = Color(0xFF1A1215),
        bgSurface = Color(0xFF261A1E),
        bgSurfaceHover = Color(0xFF332328),
        accent = Color(0xFFF43F5E),
        divider = Color(0xFF332227),
        textPrimary = Color(0xFFFFF1F2),
        textSecondary = Color(0xFFFDA4AF),
        textMuted = Color(0xFF9F1239),
        isLight = false
    )
    ThemePalette.DAYLIGHT_PAPER -> TabYouColors(
        bgFrame = Color(0xFF14161A),
        bgSidebar = Color(0xFF1B1E24),
        bgSurface = Color(0xFF252932),
        bgSurfaceHover = Color(0xFF313642),
        accent = Color(0xFF60A5FA),
        divider = Color(0xFF2F3440),
        textPrimary = Color(0xFFF1F5F9),
        textSecondary = Color(0xFF94A3B8),
        textMuted = Color(0xFF64748B),
        isLight = false
    )
    }
}

val LocalTabYouColors = compositionLocalOf { paletteToColors(ThemePalette.MIDNIGHT_COBALT) }
