package es.ucam.clubpadel.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.ColorScheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color

/**
 * Esquema de colores del modo claro, con los colores de los bocetos: fondo gris azulado,
 * tarjetas blancas con borde, texto marino, azul como color principal y lima y oro como acentos.
 *
 * Se rellenan también los roles `surfaceContainer…`: si no, Material 3 usa sus grises
 * violáceos por defecto en la barra de navegación, las tarjetas y los diálogos.
 */
internal val EsquemaClaro: ColorScheme = lightColorScheme(
    primary = Azul,
    onPrimary = Color.White,
    primaryContainer = AzulClaroContenedor,
    onPrimaryContainer = AzulNoche,
    inversePrimary = AzulSuave,
    secondary = LimaOscuro,
    onSecondary = Color.White,
    secondaryContainer = Lima,
    onSecondaryContainer = LimaNoche,
    tertiary = OroOscuro,
    onTertiary = Color.White,
    tertiaryContainer = Oro,
    onTertiaryContainer = OroNoche,
    background = FondoBoceto,
    onBackground = Marino,
    surface = FondoBoceto,
    onSurface = Marino,
    surfaceVariant = AzulHielo,
    onSurfaceVariant = GrisTexto,
    surfaceTint = Azul,
    inverseSurface = Marino,
    inverseOnSurface = Crema,
    outline = BordeClaro,
    outlineVariant = BordeTarjeta,
    surfaceBright = SuperficieBlanca,
    surfaceDim = SuperficieClaraMaxima,
    surfaceContainerLowest = SuperficieBlanca,
    surfaceContainerLow = SuperficieClaraBaja,
    surfaceContainer = SuperficieBlanca,
    surfaceContainerHigh = SuperficieClaraAlta,
    surfaceContainerHighest = SuperficieClaraMaxima,
    error = RojoError,
    onError = Color.White,
    errorContainer = RojoErrorContenedor,
    onErrorContainer = RojoErrorNoche,
)

/**
 * Esquema de colores del modo oscuro: fondo azul marino y los acentos en su versión clara,
 * para que el texto siga leyéndose bien.
 */
internal val EsquemaOscuro: ColorScheme = darkColorScheme(
    primary = AzulSuave,
    onPrimary = AzulProfundo,
    primaryContainer = Azul,
    onPrimaryContainer = AzulClaroContenedor,
    inversePrimary = Azul,
    secondary = Lima,
    onSecondary = LimaProfundo,
    secondaryContainer = LimaContenedorOscuro,
    onSecondaryContainer = LimaBrillante,
    tertiary = Oro,
    onTertiary = OroProfundo,
    tertiaryContainer = OroContenedorOscuro,
    onTertiaryContainer = OroSuave,
    background = Marino,
    onBackground = Crema,
    surface = Marino,
    onSurface = Crema,
    surfaceVariant = SuperficieOscuraAlta,
    onSurfaceVariant = TextoSecundarioOscuro,
    surfaceTint = AzulSuave,
    inverseSurface = Crema,
    inverseOnSurface = Marino,
    outline = BordeOscuro,
    outlineVariant = BordeSuaveOscuro,
    surfaceBright = SuperficieOscuraMaxima,
    surfaceDim = SuperficieOscuraMinima,
    surfaceContainerLowest = SuperficieOscuraMinima,
    surfaceContainerLow = SuperficieOscuraBaja,
    surfaceContainer = SuperficieOscura,
    surfaceContainerHigh = SuperficieOscuraAlta,
    surfaceContainerHighest = SuperficieOscuraMaxima,
    error = RojoErrorSuave,
    onError = RojoErrorProfundo,
    errorContainer = RojoErrorContenedorOscuro,
    onErrorContainer = RojoErrorContenedor,
)

/**
 * Tema de Material 3 de la app. Envuelve toda la interfaz en `MainActivity`.
 *
 * Sigue el modo claro u oscuro del sistema. No usa color dinámico (Material You) para que
 * el juego conserve siempre su paleta.
 */
@Composable
fun ClubPadelTheme(
    oscuro: Boolean = isSystemInDarkTheme(),
    content: @Composable () -> Unit,
) {
    MaterialTheme(
        colorScheme = if (oscuro) EsquemaOscuro else EsquemaClaro,
        typography = Tipografia,
        content = content,
    )
}
