package es.ucam.clubpadel.ui.components

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.size
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import es.ucam.clubpadel.ui.theme.Oro
import es.ucam.clubpadel.ui.theme.OroBorde

/**
 * La moneda de los bocetos: círculo oro con borde y un aro interior. Se dibuja con `Canvas`
 * escalando el SVG de 24 × 24 del boceto, así sirve a cualquier tamaño. Es decorativa: el
 * número de monedas siempre va en texto al lado.
 */
@Composable
fun IconoMoneda(modifier: Modifier = Modifier, tamano: Dp = 20.dp) {
    Canvas(modifier = modifier.size(tamano)) {
        val unidad = size.minDimension / 24f
        drawCircle(color = Oro, radius = 9f * unidad)
        drawCircle(color = OroBorde, radius = 9f * unidad, style = Stroke(width = 1.5f * unidad))
        drawCircle(color = OroBorde, radius = 5f * unidad, style = Stroke(width = 1.5f * unidad))
    }
}
