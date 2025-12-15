package edu.itvo.recetario.presentation.ui.theme

import android.app.Activity
import android.os.Build
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.SideEffect
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalView
import androidx.core.view.WindowCompat

// Configuración MODO OSCURO
private val DarkColorScheme = darkColorScheme(
    primary = NaranjaDark,
    onPrimary = FondoDark,
    secondary = VerdeSuave,
    background = FondoDark,
    surface = SurfaceDark,
    onBackground = TextDark,
    onSurface = TextDark
)

// Configuración MODO CLARO (El principal con Naranja y Crema)
private val LightColorScheme = lightColorScheme(
    primary = NaranjaChef,       // Color principal
    onPrimary = BlancoHueso,     // Texto sobre color principal
    secondary = VerdeFresco,     // Color de acento
    onSecondary = BlancoHueso,
    background = CremaVainilla,  // <--- AQUÍ ESTÁ EL FONDO CREMA
    onBackground = CafeEspresso, // Texto café
    surface = BlancoHueso,       // Tarjetas blancas
    onSurface = CafeEspresso     // Texto en tarjetas
)

@Composable
fun RecetarioTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    dynamicColor: Boolean = false, // Desactivamos colores dinámicos de Android
    content: @Composable () -> Unit
) {
    val colorScheme = when {
        dynamicColor && Build.VERSION.SDK_INT >= Build.VERSION_CODES.S -> {
            val context = LocalContext.current
            if (darkTheme) dynamicDarkColorScheme(context) else dynamicLightColorScheme(context)
        }
        darkTheme -> DarkColorScheme
        else -> LightColorScheme
    }

    val view = LocalView.current
    if (!view.isInEditMode) {
        SideEffect {
            val window = (view.context as Activity).window
            // Pone la barra de estado (batería/hora) del color Naranja
            window.statusBarColor = colorScheme.primary.toArgb()
            WindowCompat.getInsetsController(window, view).isAppearanceLightStatusBars = darkTheme
        }
    }

    MaterialTheme(
        colorScheme = colorScheme,
        typography = Typography(), // Tipografía por defecto
        content = content
    )
}