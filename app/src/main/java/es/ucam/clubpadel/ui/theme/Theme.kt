package es.ucam.clubpadel.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable

// Esquemas mínimos para que el proyecto base arranque con los colores del juego.
// TT-10 define el resto de roles (contenedores, superficies, errores…).
private val EsquemaClaro = lightColorScheme(
    primary = Azul,
    secondary = Lima,
    tertiary = Oro,
    background = Crema,
)

private val EsquemaOscuro = darkColorScheme(
    primary = AzulPista,
    secondary = Lima,
    tertiary = Oro,
    background = Marino,
)

/**
 * Tema de Material 3 de la app. Envuelve toda la interfaz en `MainActivity`.
 *
 * No usa color dinámico (Material You) para que el juego conserve siempre su paleta.
 */
@Composable
fun ClubPadelTheme(
    oscuro: Boolean = isSystemInDarkTheme(),
    content: @Composable () -> Unit,
) {
    MaterialTheme(
        colorScheme = if (oscuro) EsquemaOscuro else EsquemaClaro,
        content = content,
    )
}
