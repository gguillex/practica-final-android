package es.ucam.clubpadel.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp

/**
 * Tarjeta de los bocetos: fondo blanco, borde fino gris azulado y esquinas de 20 dp.
 *
 * No es la `Card` de Material porque su color por defecto (`surfaceContainerHighest`) es gris
 * y no lleva borde: así todas las tarjetas de la app se ven igual sin repetir los colores.
 */
@Composable
fun TarjetaClub(
    modifier: Modifier = Modifier,
    relleno: PaddingValues = PaddingValues(16.dp),
    contenido: @Composable ColumnScope.() -> Unit,
) {
    Surface(
        modifier = modifier.fillMaxWidth(),
        shape = RoundedCornerShape(20.dp),
        color = MaterialTheme.colorScheme.surfaceContainerLowest,
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
    ) {
        Column(modifier = Modifier.padding(relleno), content = contenido)
    }
}

/**
 * Barra de progreso redondeada de los bocetos (caja, reparto por zona, aportación de una zona).
 *
 * Se dibuja con dos `Box` en lugar de `LinearProgressIndicator`, que en Material 3 añade un
 * hueco y un punto al final que no salen en los bocetos. Es decorativa: quien la usa pone
 * el valor en texto al lado o en la descripción para TalkBack.
 *
 * @param progreso de 0 a 1.
 */
@Composable
fun BarraProgreso(
    progreso: Float,
    modifier: Modifier = Modifier,
    altura: Dp = 8.dp,
) {
    val forma = RoundedCornerShape(altura / 2)
    Box(
        modifier = modifier
            .fillMaxWidth()
            .height(altura)
            .clip(forma)
            .background(MaterialTheme.colorScheme.primary.copy(alpha = 0.1f)),
    ) {
        Box(
            modifier = Modifier
                .fillMaxHeight()
                .fillMaxWidth(progreso.coerceIn(0f, 1f))
                .clip(forma)
                .background(MaterialTheme.colorScheme.primary),
        )
    }
}
