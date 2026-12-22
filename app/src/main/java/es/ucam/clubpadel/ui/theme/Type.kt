package es.ucam.clubpadel.ui.theme

import androidx.compose.material3.Typography
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.Font
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.sp
import es.ucam.clubpadel.R

/**
 * Tipografía de los bocetos: Barlow para el texto y Barlow Condensed para títulos y cifras.
 *
 * Las fuentes van dentro de la app en `res/font` (licencia OFL, en `docs/licencias`), así que se
 * ven igual en todos los móviles y sin conexión. Una `FontFamily` agrupa los archivos de cada
 * peso: al pedir `FontWeight.SemiBold`, Compose elige `barlow_semibold.ttf`.
 */
val Barlow = FontFamily(
    Font(R.font.barlow_regular, FontWeight.Normal),
    Font(R.font.barlow_medium, FontWeight.Medium),
    Font(R.font.barlow_semibold, FontWeight.SemiBold),
)

val BarlowCondensed = FontFamily(
    Font(R.font.barlow_condensed_semibold, FontWeight.SemiBold),
    Font(R.font.barlow_condensed_bold, FontWeight.Bold),
)

private fun condensada(tamano: Int, alto: Int) = TextStyle(
    fontFamily = BarlowCondensed,
    fontWeight = FontWeight.Bold,
    fontSize = tamano.sp,
    lineHeight = alto.sp,
)

private fun barlow(tamano: Int, alto: Int, peso: FontWeight = FontWeight.Normal) = TextStyle(
    fontFamily = Barlow,
    fontWeight = peso,
    fontSize = tamano.sp,
    lineHeight = alto.sp,
)

/**
 * Cada rol de Material 3 con el tamaño que tiene en los bocetos:
 * - `display`/`headline` (Barlow Condensed): cifra de la caja (40), títulos de pantalla (30),
 *   nombre del club (28) y títulos de sección o cifras de monedas (24).
 * - `title` (Barlow SemiBold): títulos de tarjeta (17) y valores destacados (15).
 * - `body` (Barlow): texto normal de 15, 14 y 13.
 * - `label`: botones (16, SemiBold) y etiquetas pequeñas como las de la barra de navegación (12).
 */
internal val Tipografia = Typography(
    displayLarge = condensada(57, 64),
    displayMedium = condensada(45, 52),
    displaySmall = condensada(40, 44),
    headlineLarge = condensada(30, 34),
    headlineMedium = condensada(28, 31),
    headlineSmall = condensada(24, 27),
    titleLarge = barlow(17, 22, FontWeight.SemiBold),
    titleMedium = barlow(15, 20, FontWeight.SemiBold),
    titleSmall = barlow(14, 18, FontWeight.SemiBold),
    bodyLarge = barlow(15, 20),
    bodyMedium = barlow(14, 19),
    bodySmall = barlow(13, 17),
    labelLarge = barlow(16, 20, FontWeight.SemiBold),
    labelMedium = barlow(12, 16, FontWeight.Medium),
    labelSmall = barlow(11, 14, FontWeight.Medium),
)
