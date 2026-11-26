package com.example.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Color
import com.example.domain.AppThemeMode

@Immutable
data class GlassPalette(
  val isDark: Boolean,
  val bgTop: Color,
  val bgBottom: Color,
  val glowPrimary: Color,
  val glowSecondary: Color,
  val glassCard: Color,
  val glassCardElevated: Color,
  val glassBorder: Color,
  val keyNumberBg: Color,
  val keyOperatorBg: Color,
  val keyFunctionBg: Color,
  val keyEqualsStart: Color,
  val keyEqualsEnd: Color,
  val textPrimary: Color,
  val textSecondary: Color,
  val accentPrimary: Color,
  val accentSecondary: Color,
)

private val DarkNeonGlass =
  GlassPalette(
    isDark = true,
    bgTop = ObsidianNight,
    bgBottom = Color(0xFF0C1024),
    glowPrimary = NeonCyan,
    glowSecondary = NeonPurple,
    glassCard = GlassDarkSurface,
    glassCardElevated = GlassDarkElevated,
    glassBorder = GlassBorderDark,
    keyNumberBg = Color(0xCC171E36),
    keyOperatorBg = Color(0xCC221942),
    keyFunctionBg = Color(0xCC10283D),
    keyEqualsStart = ElectricBlue,
    keyEqualsEnd = NeonPurple,
    textPrimary = Color(0xFFF8FAFC),
    textSecondary = Color(0xFF94A3B8),
    accentPrimary = NeonCyan,
    accentSecondary = NeonPurple,
  )

private val LightGlass =
  GlassPalette(
    isDark = false,
    bgTop = FrostWhiteBg,
    bgBottom = Color(0xFFE0E7FF),
    glowPrimary = SkyAccent,
    glowSecondary = IndigoAccent,
    glassCard = GlassLightSurface,
    glassCardElevated = GlassLightElevated,
    glassBorder = GlassBorderLight,
    keyNumberBg = Color(0xE6FFFFFF),
    keyOperatorBg = Color(0xFFE0E7FF),
    keyFunctionBg = Color(0xFFE0F2FE),
    keyEqualsStart = SkyAccent,
    keyEqualsEnd = IndigoAccent,
    textPrimary = DeepSlateText,
    textSecondary = MutedSlateText,
    accentPrimary = SkyAccent,
    accentSecondary = IndigoAccent,
  )

private val CyberAmethystGlass =
  GlassPalette(
    isDark = true,
    bgTop = AmethystBg,
    bgBottom = Color(0xFF1A092E),
    glowPrimary = AmethystPink,
    glowSecondary = AmethystCyan,
    glassCard = AmethystSurface,
    glassCardElevated = Color(0xE6281545),
    glassBorder = Color(0x40F472B6),
    keyNumberBg = Color(0xCC1F1238),
    keyOperatorBg = Color(0xCC3A124A),
    keyFunctionBg = Color(0xCC132B47),
    keyEqualsStart = AmethystPink,
    keyEqualsEnd = VioletGlow,
    textPrimary = Color(0xFFFAF5FF),
    textSecondary = Color(0xFFC4B5FD),
    accentPrimary = AmethystPink,
    accentSecondary = AmethystCyan,
  )

private val AuroraMidnightGlass =
  GlassPalette(
    isDark = true,
    bgTop = AuroraBg,
    bgBottom = Color(0xFF071D28),
    glowPrimary = AuroraEmerald,
    glowSecondary = AuroraTeal,
    glassCard = AuroraSurface,
    glassCardElevated = Color(0xE6102E3D),
    glassBorder = Color(0x4034D399),
    keyNumberBg = Color(0xCC0D2633),
    keyOperatorBg = Color(0xCC0E3A3C),
    keyFunctionBg = Color(0xCC0E2E4A),
    keyEqualsStart = AuroraEmerald,
    keyEqualsEnd = AuroraTeal,
    textPrimary = Color(0xFFECFDF5),
    textSecondary = Color(0xFF99F6E4),
    accentPrimary = AuroraEmerald,
    accentSecondary = AuroraTeal,
  )

val LocalGlassPalette = staticCompositionLocalOf { DarkNeonGlass }

@Composable
fun AnjuCalcTheme(
  themeMode: AppThemeMode = AppThemeMode.DARK_NEON,
  content: @Composable () -> Unit,
) {
  val glassPalette =
    when (themeMode) {
      AppThemeMode.DARK_NEON -> DarkNeonGlass
      AppThemeMode.LIGHT_GLASS -> LightGlass
      AppThemeMode.CYBER_AMETHYST -> CyberAmethystGlass
      AppThemeMode.AURORA_MIDNIGHT -> AuroraMidnightGlass
    }

  val colorScheme =
    if (glassPalette.isDark) {
      darkColorScheme(
        primary = glassPalette.accentPrimary,
        onPrimary = ObsidianNight,
        secondary = glassPalette.accentSecondary,
        onSecondary = Color.White,
        tertiary = MintSuccess,
        background = glassPalette.bgTop,
        onBackground = glassPalette.textPrimary,
        surface = glassPalette.glassCard,
        onSurface = glassPalette.textPrimary,
        surfaceVariant = glassPalette.glassCardElevated,
        onSurfaceVariant = glassPalette.textSecondary,
        outline = glassPalette.glassBorder,
        error = CoralError,
      )
    } else {
      lightColorScheme(
        primary = glassPalette.accentPrimary,
        onPrimary = Color.White,
        secondary = glassPalette.accentSecondary,
        onSecondary = Color.White,
        tertiary = MintSuccess,
        background = glassPalette.bgTop,
        onBackground = glassPalette.textPrimary,
        surface = glassPalette.glassCard,
        onSurface = glassPalette.textPrimary,
        surfaceVariant = glassPalette.glassCardElevated,
        onSurfaceVariant = glassPalette.textSecondary,
        outline = glassPalette.glassBorder,
        error = CoralError,
      )
    }

  CompositionLocalProvider(LocalGlassPalette provides glassPalette) {
    MaterialTheme(colorScheme = colorScheme, typography = Typography, content = content)
  }
}
