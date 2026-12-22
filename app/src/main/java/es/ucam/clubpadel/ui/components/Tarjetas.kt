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
import androidx.compose.material3.LocalContentColor
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.contentColorFor
import androidx.compose.material3.Surface
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.clipRect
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
        shape = RoundedCornerShape(RADIO_TARJETA),
        color = MaterialTheme.colorScheme.surfaceContainerLowest,
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
    ) {
        Column(modifier = Modifier.padding(relleno), content = contenido)
    }
}

/** Qué parte de una tarjeta dibuja [TrozoDeTarjeta]. */
enum class TrozoTarjeta { ARRIBA, MEDIO, ABAJO, ENTERA }

/**
 * Un trozo de [TarjetaClub], para tarjetas cuyas filas son elementos distintos de una
 * `LazyColumn` ("Lo ganado cada día"): la cabecera es [TrozoTarjeta.ARRIBA], cada fila del medio
 * [TrozoTarjeta.MEDIO] y la última [TrozoTarjeta.ABAJO]. Puestos uno debajo de otro, sin
 * separación, se ven como una sola tarjeta.
 *
 * Cada trozo dibuja la tarjeta entera (fondo, borde y esquinas de 20 dp) más alta de lo que
 * mide, alargada por arriba y/o por abajo, y `clipRect` recorta lo que se sale. Así un trozo del
 * medio solo enseña los dos bordes laterales, y el de arriba, las esquinas de arriba.
 *
 * Como no es un `Surface`, el color del texto (`LocalContentColor`) se pone a mano con el mismo
 * que elegiría `Surface` para ese fondo (`contentColorFor`): si no, el texto saldría negro.
 */
@Composable
fun TrozoDeTarjeta(
    trozo: TrozoTarjeta,
    modifier: Modifier = Modifier,
    relleno: PaddingValues = PaddingValues(horizontal = 16.dp),
    contenido: @Composable ColumnScope.() -> Unit,
) {
    val fondo = MaterialTheme.colorScheme.surfaceContainerLowest
    val borde = MaterialTheme.colorScheme.outlineVariant
    CompositionLocalProvider(LocalContentColor provides contentColorFor(fondo)) {
        Column(
            modifier = modifier
                .fillMaxWidth()
                .drawBehind {
                    val radio = RADIO_TARJETA.toPx()
                    val grosor = 1.dp.toPx()
                    // Cuánto se alarga la tarjeta por fuera del trozo: lo justo para esconder las esquinas.
                    val fueraArriba = if (trozo == TrozoTarjeta.ARRIBA || trozo == TrozoTarjeta.ENTERA) 0f else radio
                    val fueraAbajo = if (trozo == TrozoTarjeta.ABAJO || trozo == TrozoTarjeta.ENTERA) 0f else radio
                    clipRect {
                        val origen = Offset(0f, -fueraArriba)
                        val tamano = Size(size.width, size.height + fueraArriba + fueraAbajo)
                        drawRoundRect(fondo, origen, tamano, CornerRadius(radio))
                        // El trazo va centrado en la línea: se mete medio grosor para que no se corte.
                        drawRoundRect(
                            color = borde,
                            topLeft = origen + Offset(grosor / 2, grosor / 2),
                            size = Size(tamano.width - grosor, tamano.height - grosor),
                            cornerRadius = CornerRadius(radio - grosor / 2),
                            style = Stroke(grosor),
                        )
                    }
                }
                .padding(relleno),
            content = contenido,
        )
    }
}

private val RADIO_TARJETA = 20.dp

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
