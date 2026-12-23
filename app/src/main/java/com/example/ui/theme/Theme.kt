package com.example.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.unit.LayoutDirection
import com.example.model.AppLanguage

private val NocturneColorScheme = darkColorScheme(
    primary = EtherealAmethyst,
    onPrimary = NocturneVoid,
    primaryContainer = RoyalViolet,
    onPrimaryContainer = MistLavender,
    secondary = ElectricOrchid,
    onSecondary = NocturneVoid,
    secondaryContainer = DeepAmethyst,
    onSecondaryContainer = ElectricOrchid,
    tertiary = CatEyeGold,
    onTertiary = NocturneVoid,
    background = NocturneVoid,
    onBackground = MistLavender,
    surface = MidnightPlum,
    onSurface = MistLavender,
    surfaceVariant = DeepAmethyst,
    onSurfaceVariant = MutedLilac,
    outline = OutlineSubtle
)

@Composable
fun NocturneOracleTheme(
    language: AppLanguage,
    content: @Composable () -> Unit
) {
    val direction = if (language == AppLanguage.FA) LayoutDirection.Rtl else LayoutDirection.Ltr
    CompositionLocalProvider(LocalLayoutDirection provides direction) {
        MaterialTheme(
            colorScheme = NocturneColorScheme,
            typography = typographyFor(language),
            content = content
        )
    }
}
