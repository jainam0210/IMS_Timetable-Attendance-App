package com.example.imsprototype.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable

private val AtelierColorScheme = lightColorScheme(
    primary            = AtelierPrimary,
    onPrimary          = AtelierOnPrimary,
    primaryContainer   = AtelierTealContainer,
    onPrimaryContainer = AtelierPrimary,

    secondary          = AtelierTeal,
    onSecondary        = AtelierOnPrimary,
    secondaryContainer = AtelierTealLight,
    onSecondaryContainer = AtelierPrimaryDark,

    tertiary           = AtelierAmber,
    onTertiary         = AtelierOnPrimary,
    tertiaryContainer  = AtelierAmberLight,
    onTertiaryContainer = AtelierOnBackground,

    background         = AtelierBackground,
    onBackground       = AtelierOnBackground,

    surface            = AtelierSurface,
    onSurface          = AtelierOnSurface,
    surfaceVariant     = AtelierSurfaceVariant,
    onSurfaceVariant   = AtelierOnSurfaceVar,

    error              = AtelierRed,
    onError            = AtelierOnPrimary,
    errorContainer     = AtelierRedLight,
    onErrorContainer   = AtelierRed,

    outline            = AtelierOutline,
    outlineVariant     = AtelierSurfaceTint,

    inverseSurface     = AtelierPrimary,
    inverseOnSurface   = AtelierOnPrimary,
    inversePrimary     = AtelierTealLight
)

/** Applies the Academic Atelier light colour scheme and serif/sans-serif typography to [content]. */
@Composable
fun AcademicAtelierTheme(content: @Composable () -> Unit) {
    MaterialTheme(
        colorScheme = AtelierColorScheme,
        typography  = AtelierTypography,
        content     = content
    )
}
