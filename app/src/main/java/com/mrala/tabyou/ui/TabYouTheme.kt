package com.mrala.tabyou.ui

import androidx.compose.runtime.compositionLocalOf
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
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

fun applyAmoledTrueBlack(colors: TabYouColors): TabYouColors {
    if (colors.isLight) return colors
    return colors.copy(
        bgFrame = Color(0xFF000000),
        bgSidebar = Color(0xFF050507),
        bgSurface = Color(0xFF0D0D10),
        bgSurfaceHover = Color(0xFF17171C),
        divider = Color(0xFF1E1E24)
    )
}

fun dynamicSchemeToTabYouColors(
    scheme: androidx.compose.material3.ColorScheme,
    isDark: Boolean
): TabYouColors = TabYouColors(
    bgFrame = scheme.background,
    bgSidebar = scheme.surfaceContainerLow,
    bgSurface = scheme.surfaceContainer,
    bgSurfaceHover = scheme.surfaceContainerHigh,
    accent = scheme.primary,
    divider = scheme.outlineVariant,
    textPrimary = scheme.onBackground,
    textSecondary = scheme.onSurfaceVariant,
    textMuted = scheme.outline,
    isLight = !isDark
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
            ThemePalette.CHROME_BLUE -> TabYouColors(
                bgFrame = Color(0xFFD3E3FD),
                bgSidebar = Color(0xFFEDF2FA),
                bgSurface = Color(0xFFFFFFFF),
                bgSurfaceHover = Color(0xFFE1E9F7),
                accent = Color(0xFF0B57D0),
                divider = Color(0xFFC4D4EC),
                textPrimary = Color(0xFF1F1F1F),
                textSecondary = Color(0xFF444746),
                textMuted = Color(0xFF747775),
                isLight = true
            )
            ThemePalette.CHROME_TEAL -> TabYouColors(
                bgFrame = Color(0xFFCCE8E7),
                bgSidebar = Color(0xFFEAF4F3),
                bgSurface = Color(0xFFFFFFFF),
                bgSurfaceHover = Color(0xFFDCEEEB),
                accent = Color(0xFF006A6A),
                divider = Color(0xFFBBD8D7),
                textPrimary = Color(0xFF191C1C),
                textSecondary = Color(0xFF3F4948),
                textMuted = Color(0xFF6F7978),
                isLight = true
            )
            ThemePalette.CHROME_SAGE -> TabYouColors(
                bgFrame = Color(0xFFD8E7CB),
                bgSidebar = Color(0xFFEFF5E8),
                bgSurface = Color(0xFFFFFFFF),
                bgSurfaceHover = Color(0xFFE2ECDA),
                accent = Color(0xFF386A20),
                divider = Color(0xFFC6D5B8),
                textPrimary = Color(0xFF1A1C18),
                textSecondary = Color(0xFF43483E),
                textMuted = Color(0xFF74796D),
                isLight = true
            )
            ThemePalette.CHROME_VIOLET -> TabYouColors(
                bgFrame = Color(0xFFEADDFF),
                bgSidebar = Color(0xFFF5EEFC),
                bgSurface = Color(0xFFFFFFFF),
                bgSurfaceHover = Color(0xFFEBE2F8),
                accent = Color(0xFF6750A4),
                divider = Color(0xFFD7CAE8),
                textPrimary = Color(0xFF1D1B20),
                textSecondary = Color(0xFF49454F),
                textMuted = Color(0xFF79747E),
                isLight = true
            )
            ThemePalette.CHROME_ROSE -> TabYouColors(
                bgFrame = Color(0xFFFFD9E2),
                bgSidebar = Color(0xFFFBF0F3),
                bgSurface = Color(0xFFFFFFFF),
                bgSurfaceHover = Color(0xFFF5E1E7),
                accent = Color(0xFF984061),
                divider = Color(0xFFE6CBD3),
                textPrimary = Color(0xFF201A1B),
                textSecondary = Color(0xFF514347),
                textMuted = Color(0xFF837377),
                isLight = true
            )
            ThemePalette.CHROME_AMBER -> TabYouColors(
                bgFrame = Color(0xFFFFDEA8),
                bgSidebar = Color(0xFFFBF3E6),
                bgSurface = Color(0xFFFFFFFF),
                bgSurfaceHover = Color(0xFFF4E7CE),
                accent = Color(0xFF825500),
                divider = Color(0xFFE4D3B3),
                textPrimary = Color(0xFF201B13),
                textSecondary = Color(0xFF4E4539),
                textMuted = Color(0xFF807567),
                isLight = true
            )
            ThemePalette.CHROME_CHARCOAL -> TabYouColors(
                bgFrame = Color(0xFFE1E3E1),
                bgSidebar = Color(0xFFF2F2F2),
                bgSurface = Color(0xFFFFFFFF),
                bgSurfaceHover = Color(0xFFE5E7E6),
                accent = Color(0xFF444746),
                divider = Color(0xFFC4C7C5),
                textPrimary = Color(0xFF1F1F1F),
                textSecondary = Color(0xFF444746),
                textMuted = Color(0xFF747775),
                isLight = true
            )
            ThemePalette.BRAVE_CLASSIC -> TabYouColors(
                bgFrame = Color(0xFFF2F3F5),
                bgSidebar = Color(0xFFF8F9FA),
                bgSurface = Color(0xFFFFFFFF),
                bgSurfaceHover = Color(0xFFEBEDF0),
                accent = Color(0xFFFB542B),
                divider = Color(0xFFDADCE0),
                textPrimary = Color(0xFF212529),
                textSecondary = Color(0xFF495057),
                textMuted = Color(0xFF868E96),
                isLight = true
            )
            ThemePalette.BRAVE_LION_ORANGE -> TabYouColors(
                bgFrame = Color(0xFFFFEAE3),
                bgSidebar = Color(0xFFFFF5F2),
                bgSurface = Color(0xFFFFFFFF),
                bgSurfaceHover = Color(0xFFFCE2D8),
                accent = Color(0xFFE84C22),
                divider = Color(0xFFF1C9BC),
                textPrimary = Color(0xFF231815),
                textSecondary = Color(0xFF5A4038),
                textMuted = Color(0xFF8D6F66),
                isLight = true
            )
            ThemePalette.BRAVE_NIGHT_PURPLE -> TabYouColors(
                bgFrame = Color(0xFFE6E8FA),
                bgSidebar = Color(0xFFF2F3FC),
                bgSurface = Color(0xFFFFFFFF),
                bgSurfaceHover = Color(0xFFE0E3F8),
                accent = Color(0xFF4C54D2),
                divider = Color(0xFFC9CEEC),
                textPrimary = Color(0xFF171A33),
                textSecondary = Color(0xFF434873),
                textMuted = Color(0xFF70759E),
                isLight = true
            )
            ThemePalette.BRAVE_MIDNIGHT -> TabYouColors(
                bgFrame = Color(0xFFE0EEFF),
                bgSidebar = Color(0xFFF0F6FF),
                bgSurface = Color(0xFFFFFFFF),
                bgSurfaceHover = Color(0xFFD8E9FF),
                accent = Color(0xFF0066CC),
                divider = Color(0xFFC0D8F5),
                textPrimary = Color(0xFF0F1C2E),
                textSecondary = Color(0xFF3A4E69),
                textMuted = Color(0xFF687E9C),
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
    ThemePalette.CHROME_BLUE -> TabYouColors(
        bgFrame = Color(0xFF1F242D),
        bgSidebar = Color(0xFF282E3A),
        bgSurface = Color(0xFF323947),
        bgSurfaceHover = Color(0xFF3D4556),
        accent = Color(0xFFA8C7FA),
        divider = Color(0xFF3C4352),
        textPrimary = Color(0xFFE3E3E3),
        textSecondary = Color(0xFFC4C7C5),
        textMuted = Color(0xFF8E918F),
        isLight = false
    )
    ThemePalette.CHROME_TEAL -> TabYouColors(
        bgFrame = Color(0xFF172424),
        bgSidebar = Color(0xFF1E2E2E),
        bgSurface = Color(0xFF273A3A),
        bgSurfaceHover = Color(0xFF314848),
        accent = Color(0xFF80D5D4),
        divider = Color(0xFF304444),
        textPrimary = Color(0xFFE0E3E2),
        textSecondary = Color(0xFFBEC9C8),
        textMuted = Color(0xFF899392),
        isLight = false
    )
    ThemePalette.CHROME_SAGE -> TabYouColors(
        bgFrame = Color(0xFF1B2318),
        bgSidebar = Color(0xFF222C1E),
        bgSurface = Color(0xFF2B3826),
        bgSurfaceHover = Color(0xFF364530),
        accent = Color(0xFF9FD482),
        divider = Color(0xFF35432F),
        textPrimary = Color(0xFFE3E3DC),
        textSecondary = Color(0xFFC3C8BB),
        textMuted = Color(0xFF8D9386),
        isLight = false
    )
    ThemePalette.CHROME_VIOLET -> TabYouColors(
        bgFrame = Color(0xFF1F1B28),
        bgSidebar = Color(0xFF272233),
        bgSurface = Color(0xFF322C41),
        bgSurfaceHover = Color(0xFF3E3650),
        accent = Color(0xFFD0BCFF),
        divider = Color(0xFF3D364D),
        textPrimary = Color(0xFFE6E0E9),
        textSecondary = Color(0xFFCAC4D0),
        textMuted = Color(0xFF938F99),
        isLight = false
    )
    ThemePalette.CHROME_ROSE -> TabYouColors(
        bgFrame = Color(0xFF261A1E),
        bgSidebar = Color(0xFF302126),
        bgSurface = Color(0xFF3C2A30),
        bgSurfaceHover = Color(0xFF4A343B),
        accent = Color(0xFFFFB1C8),
        divider = Color(0xFF48333A),
        textPrimary = Color(0xFFECE0E1),
        textSecondary = Color(0xFFD5C2C6),
        textMuted = Color(0xFF9E8C90),
        isLight = false
    )
    ThemePalette.CHROME_AMBER -> TabYouColors(
        bgFrame = Color(0xFF241E14),
        bgSidebar = Color(0xFF2E2619),
        bgSurface = Color(0xFF3A3020),
        bgSurfaceHover = Color(0xFF473B28),
        accent = Color(0xFFF6BD4E),
        divider = Color(0xFF453A28),
        textPrimary = Color(0xFFECE1D4),
        textSecondary = Color(0xFFD3C4B4),
        textMuted = Color(0xFF9C8E80),
        isLight = false
    )
    ThemePalette.CHROME_CHARCOAL -> TabYouColors(
        bgFrame = Color(0xFF202124),
        bgSidebar = Color(0xFF292A2D),
        bgSurface = Color(0xFF35363A),
        bgSurfaceHover = Color(0xFF414247),
        accent = Color(0xFF8AB4F8),
        divider = Color(0xFF3C4043),
        textPrimary = Color(0xFFE8EAED),
        textSecondary = Color(0xFF9AA0A6),
        textMuted = Color(0xFF70757A),
        isLight = false
    )
    ThemePalette.BRAVE_CLASSIC -> TabYouColors(
        bgFrame = Color(0xFF17171F),
        bgSidebar = Color(0xFF1E2029),
        bgSurface = Color(0xFF282A36),
        bgSurfaceHover = Color(0xFF323544),
        accent = Color(0xFFFB542B),
        divider = Color(0xFF343746),
        textPrimary = Color(0xFFF0F2FF),
        textSecondary = Color(0xFFA8ADBF),
        textMuted = Color(0xFF6B7085),
        isLight = false
    )
    ThemePalette.BRAVE_LION_ORANGE -> TabYouColors(
        bgFrame = Color(0xFF1E1513),
        bgSidebar = Color(0xFF281C19),
        bgSurface = Color(0xFF352521),
        bgSurfaceHover = Color(0xFF432F2A),
        accent = Color(0xFFFF7654),
        divider = Color(0xFF442F29),
        textPrimary = Color(0xFFFFF1ED),
        textSecondary = Color(0xFFD7B6AC),
        textMuted = Color(0xFF9C7A70),
        isLight = false
    )
    ThemePalette.BRAVE_NIGHT_PURPLE -> TabYouColors(
        bgFrame = Color(0xFF141526),
        bgSidebar = Color(0xFF1B1D33),
        bgSurface = Color(0xFF252845),
        bgSurfaceHover = Color(0xFF303457),
        accent = Color(0xFF737AE8),
        divider = Color(0xFF2F3354),
        textPrimary = Color(0xFFEEF0FF),
        textSecondary = Color(0xFFB3B7E0),
        textMuted = Color(0xFF777CA8),
        isLight = false
    )
    ThemePalette.BRAVE_MIDNIGHT -> TabYouColors(
        bgFrame = Color(0xFF0E1621),
        bgSidebar = Color(0xFF141F2E),
        bgSurface = Color(0xFF1C2B40),
        bgSurfaceHover = Color(0xFF243752),
        accent = Color(0xFF3399FF),
        divider = Color(0xFF25374F),
        textPrimary = Color(0xFFEAF4FF),
        textSecondary = Color(0xFFA3BEDB),
        textMuted = Color(0xFF6783A3),
        isLight = false
    )
    }
}

object TabYouTokens {
    val RadiusSm = 8.dp
    val RadiusMd = 12.dp
    val RadiusLg = 16.dp
    val RadiusSheet = 24.dp
    val BorderHairline = 1.dp
    val SpaceXs = 4.dp
    val SpaceSm = 8.dp
    val SpaceMd = 12.dp
    val SpaceLg = 16.dp
}

val LocalTabYouColors = compositionLocalOf { paletteToColors(ThemePalette.MIDNIGHT_COBALT) }
