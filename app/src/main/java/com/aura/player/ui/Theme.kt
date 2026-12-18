package com.aura.player.ui

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Color
import com.aura.player.data.ThemeId

/** Палитры ровно из CSS-переменных шаблона (3 темы). */
data class AuraPalette(
    val bg: Color,
    val bgSidebar: Color,
    val bgElevated: Color,
    val bgHover: Color,
    val bgActive: Color,
    val line: Color,
    val lineStrong: Color,
    val text: Color,
    val text2: Color,
    val text3: Color,
    val accent: Color,
    val accent2: Color,
    val accent3: Color,
    val accentSoft: Color,
    val onAccent: Color = Color(0xFF0B0810)
)

val VelvetPalette = AuraPalette(
    bg = Color(0xFF0D0B12), bgSidebar = Color(0xFF0A080E), bgElevated = Color(0xFF171320),
    bgHover = Color(0x0CFFFFFF), bgActive = Color(0x13FFFFFF),
    line = Color(0x11FFFFFF), lineStrong = Color(0x1FFFFFFF),
    text = Color(0xFFF2EFF7), text2 = Color(0xFF9C93AE), text3 = Color(0xFF635B74),
    accent = Color(0xFFFF6B4A), accent2 = Color(0xFFA78BFA), accent3 = Color(0xFF2DD4BF),
    accentSoft = Color(0x24FF6B4A)
)

val MintPalette = AuraPalette(
    bg = Color(0xFF080E12), bgSidebar = Color(0xFF060B0E), bgElevated = Color(0xFF101B22),
    bgHover = Color(0x0CFFFFFF), bgActive = Color(0x13FFFFFF),
    line = Color(0x11FFFFFF), lineStrong = Color(0x1FFFFFFF),
    text = Color(0xFFF2EFF7), text2 = Color(0xFF9C93AE), text3 = Color(0xFF635B74),
    accent = Color(0xFF2DD4BF), accent2 = Color(0xFF38BDF8), accent3 = Color(0xFFF472B6),
    accentSoft = Color(0x242DD4BF)
)

val AmberPalette = AuraPalette(
    bg = Color(0xFF0E0A08), bgSidebar = Color(0xFF0A0706), bgElevated = Color(0xFF1A130F),
    bgHover = Color(0x0CFFFFFF), bgActive = Color(0x13FFFFFF),
    line = Color(0x11FFFFFF), lineStrong = Color(0x1FFFFFFF),
    text = Color(0xFFF2EFF7), text2 = Color(0xFF9C93AE), text3 = Color(0xFF635B74),
    accent = Color(0xFFF59E0B), accent2 = Color(0xFFFB7185), accent3 = Color(0xFF34D399),
    accentSoft = Color(0x24F59E0B)
)

val LocalPalette = staticCompositionLocalOf { VelvetPalette }

@Composable
fun AuraTheme(theme: ThemeId, content: @Composable () -> Unit) {
    val p = when (theme) {
        ThemeId.VELVET -> VelvetPalette
        ThemeId.MINT -> MintPalette
        ThemeId.AMBER -> AmberPalette
    }
    CompositionLocalProvider(LocalPalette provides p) {
        MaterialTheme(
            colorScheme = darkColorScheme(
                background = p.bg,
                surface = p.bgElevated,
                onBackground = p.text,
                onSurface = p.text,
                primary = p.accent,
                onPrimary = p.onAccent,
                secondary = p.accent2,
                tertiary = p.accent3,
                surfaceVariant = p.bgElevated,
                onSurfaceVariant = p.text2,
                outline = p.line,
                outlineVariant = p.lineStrong
            ),
            content = content
        )
    }
}
