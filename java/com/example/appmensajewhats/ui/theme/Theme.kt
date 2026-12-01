package com.example.appmensajewhats.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color

@Composable
fun miTema(
    darkTheme: Boolean = isSystemInDarkTheme(),
    content: @Composable () -> Unit
) {
    val misColores = if (darkTheme) {
        darkColorScheme(
            primary = colorPrimarioOscuro,
            secondary = colorSecundarioOscuro,
            background = fondoOscuro,
            primaryContainer = contenedorPrimarioOscuro,
            onPrimary = Color(0xFF102015),
            onSecondary = Color.White,
            onBackground = Color(0xFFF7FCF7),
            onPrimaryContainer = Color(0xFFF7FCF7),
            // Roles que faltaban para que todo siga la paleta verde
            secondaryContainer = contenedorPrimarioOscuro,
            onSecondaryContainer = Color(0xFFF7FCF7),
            surface = fondoOscuro,
            onSurface = Color(0xFFF7FCF7),
            surfaceVariant = contenedorPrimarioOscuro,
            onSurfaceVariant = Color(0xFFD7F9D7)
        )
    } else {
        lightColorScheme(
            primary = claroPrimary,
            onPrimary = claroOnPrimary,
            primaryContainer = claroPrimaryContainer,
            onPrimaryContainer = claroOnPrimaryContainer,
            secondary = claroSecondary,
            onSecondary = claroOnSecondary,
            secondaryContainer = claroSecondaryContainer,
            onSecondaryContainer = claroOnSecondaryContainer,
            tertiary = claroTertiary,
            onTertiary = claroOnTertiary,
            tertiaryContainer = claroTertiaryContainer,
            onTertiaryContainer = claroOnTertiaryContainer,
            error = claroError,
            onError = claroOnError,
            errorContainer = claroErrorContainer,
            onErrorContainer = claroOnErrorContainer,
            background = claroBackground,
            onBackground = claroOnBackground,
            surface = claroSurface,
            onSurface = claroOnSurface,
            surfaceVariant = claroSurfaceVariant,
            onSurfaceVariant = claroOnSurfaceVariant,
            outline = claroOutline,
            outlineVariant = claroOutlineVariant,
            scrim = claroScrim,
            inverseSurface = claroInverseSurface,
            inverseOnSurface = claroInverseOnSurface,
            inversePrimary = claroInversePrimary,
            surfaceDim = claroSurfaceDim,
            surfaceBright = claroSurfaceBright,
            surfaceContainerLowest = claroSurfaceContainerLowest,
            surfaceContainerLow = claroSurfaceContainerLow,
            surfaceContainer = claroSurfaceContainer,
            surfaceContainerHigh = claroSurfaceContainerHigh,
            surfaceContainerHighest = claroSurfaceContainerHighest
        )
    }

    MaterialTheme(
        colorScheme = misColores,
        content = content
    )
}