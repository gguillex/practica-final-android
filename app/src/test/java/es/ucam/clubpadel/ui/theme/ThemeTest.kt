package es.ucam.clubpadel.ui.theme

import androidx.compose.material3.ColorScheme
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.luminance
import org.junit.Assert.assertTrue
import org.junit.Test

/**
 * Criterio de aceptación de TT-10: colores en el tema, modo claro y oscuro.
 *
 * Comprueba que en los dos esquemas cada texto se lee sobre su fondo: contraste de al
 * menos 4,5 : 1, el mínimo de las pautas de accesibilidad WCAG para texto normal.
 */
class ThemeTest {

    private fun contraste(a: Color, b: Color): Double {
        val claro = maxOf(a.luminance(), b.luminance())
        val oscuro = minOf(a.luminance(), b.luminance())
        return (claro + 0.05) / (oscuro + 0.05)
    }

    /** Pares (nombre, texto, fondo) que tienen que leerse bien. */
    private fun pares(esquema: ColorScheme) = listOf(
        Triple("primary", esquema.onPrimary, esquema.primary),
        Triple("primaryContainer", esquema.onPrimaryContainer, esquema.primaryContainer),
        Triple("secondary", esquema.onSecondary, esquema.secondary),
        Triple("secondaryContainer", esquema.onSecondaryContainer, esquema.secondaryContainer),
        Triple("tertiary", esquema.onTertiary, esquema.tertiary),
        Triple("tertiaryContainer", esquema.onTertiaryContainer, esquema.tertiaryContainer),
        Triple("background", esquema.onBackground, esquema.background),
        Triple("surface", esquema.onSurface, esquema.surface),
        Triple("surfaceVariant", esquema.onSurfaceVariant, esquema.surfaceVariant),
        Triple("surfaceContainer", esquema.onSurface, esquema.surfaceContainer),
        Triple("surfaceContainerHighest", esquema.onSurface, esquema.surfaceContainerHighest),
        Triple("error", esquema.onError, esquema.error),
        Triple("errorContainer", esquema.onErrorContainer, esquema.errorContainer),
        Triple("primary sobre surface", esquema.primary, esquema.surface),
    )

    private fun comprobarContraste(esquema: ColorScheme, modo: String) {
        pares(esquema).forEach { (nombre, texto, fondo) ->
            val ratio = contraste(texto, fondo)
            assertTrue("$modo, $nombre: contraste $ratio < 4,5", ratio >= 4.5)
        }
    }

    @Test
    fun `en modo claro todos los textos contrastan con su fondo`() {
        comprobarContraste(EsquemaClaro, "Claro")
    }

    @Test
    fun `en modo oscuro todos los textos contrastan con su fondo`() {
        comprobarContraste(EsquemaOscuro, "Oscuro")
    }

    @Test
    fun `el modo oscuro tiene un fondo oscuro y el claro uno claro`() {
        assertTrue(EsquemaOscuro.background.luminance() < 0.1f)
        assertTrue(EsquemaClaro.background.luminance() > 0.7f)
    }
}
