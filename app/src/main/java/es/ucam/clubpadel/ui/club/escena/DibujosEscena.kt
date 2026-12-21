package es.ucam.clubpadel.ui.club.escena

import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import es.ucam.clubpadel.ui.theme.SolarBorde
import es.ucam.clubpadel.ui.theme.SolarRelleno

/*
 * Lo único de la escena que se dibuja con Canvas: los solares libres de las pistas, sacados del
 * SVG del boceto (Club.dc.html). El fondo y las zonas son imágenes (ver ImagenesClub).
 *
 * Las coordenadas están en "unidades del boceto": un solar mide 50 de ancho. `u` son los
 * píxeles que vale una unidad, así el mismo dibujo sirve a cualquier tamaño.
 */

/** Un solar libre: borde discontinuo y un candado. La píldora "Nv 4" se pone encima en Compose. */
fun DrawScope.dibujarSolar() {
    val u = size.width / 50f
    val alto = size.height / u
    drawRoundRect(SolarRelleno, Offset.Zero, size, CornerRadius(6f * u))
    drawRoundRect(
        SolarBorde,
        Offset.Zero,
        size,
        CornerRadius(6f * u),
        style = Stroke(width = 1.6f * u, pathEffect = PathEffect.dashPathEffect(floatArrayOf(5f * u, 4f * u))),
    )
    // Candado centrado: cuerpo de 14 × 11 y arco encima.
    val arriba = alto / 2 - 2f
    drawRoundRect(SolarBorde, Offset(18f * u, arriba * u), Size(14f * u, 11f * u), CornerRadius(2f * u))
    val arco = Path().apply {
        moveTo(21f * u, arriba * u)
        lineTo(21f * u, (arriba - 3f) * u)
        arcTo(Rect(21f * u, (arriba - 7f) * u, 29f * u, (arriba + 1f) * u), 180f, 180f, false)
        lineTo(29f * u, arriba * u)
    }
    drawPath(arco, SolarBorde, style = Stroke(2f * u))
}
