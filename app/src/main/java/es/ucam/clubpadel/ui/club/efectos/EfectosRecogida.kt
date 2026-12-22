package es.ucam.clubpadel.ui.club.efectos

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.runtime.snapshotFlow
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.isSpecified
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.ui.layout.positionInRoot
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.unit.dp
import es.ucam.clubpadel.ui.components.comoMonedas
import es.ucam.clubpadel.ui.theme.Oro
import es.ucam.clubpadel.ui.theme.OroBorde
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.flow.filterNotNull

/*
 * Efectos al recoger la caja (bloque 6): monedas que vuelan del botón Recoger al contador y
 * cuenta animada del dinero. El "+140.400" que sube es `AnimacionRecogida` (HU-20).
 */

/**
 * Monedas que salen del botón Recoger ([desde]) y vuelan hasta el contador de monedas ([hasta]).
 * Las dos posiciones vienen en coordenadas de la ventana (`positionInRoot`); el `Canvas` resta
 * su propia posición para dibujar en las suyas.
 *
 * - Un solo `Animatable` de 0 a 1 mueve todas las monedas. Cada una sale un poco más tarde
 *   ([ESCALONADO_MS]) y recorre una curva de Bézier (una parábola) hacia un lado u otro.
 * - [disparo] es lo cobrado (`monedasRecogidas`). Se escucha con `snapshotFlow` y no con
 *   `LaunchedEffect(disparo)`: el ViewModel lo borra (vuelve a `null`) antes de que las monedas
 *   lleguen, y un `LaunchedEffect` con esa clave se cancelaría a medio vuelo.
 * - Se dibuja en la fase de dibujo de un `Canvas` sin `clickable`: no recompone y no tapa toques.
 */
@Composable
fun MonedasVolando(disparo: Long?, desde: Offset, hasta: Offset, modifier: Modifier = Modifier) {
    val activos = rememberEfectosActivos()
    val progreso = remember { Animatable(1f) }
    var origenCanvas by remember { mutableStateOf(Offset.Zero) }
    // disparo es un parámetro, no un estado: rememberUpdatedState lo convierte en estado para
    // que snapshotFlow vea cada valor nuevo (si no, se quedaría con el de la primera composición).
    val disparoActual by rememberUpdatedState(disparo)
    LaunchedEffect(activos) {
        if (!activos) return@LaunchedEffect
        snapshotFlow { disparoActual }.filterNotNull().collectLatest {
            progreso.snapTo(0f)
            progreso.animateTo(1f, tween(DURACION_TOTAL_MS, easing = LinearEasing))
        }
    }
    Canvas(
        modifier = modifier
            .onGloballyPositioned { origenCanvas = it.positionInRoot() }
            .clearAndSetSemantics { },
    ) {
        val p = progreso.value
        if (p >= 1f || !desde.isSpecified || !hasta.isSpecified) return@Canvas
        val inicio = desde - origenCanvas
        val fin = hasta - origenCanvas
        val separacion = SEPARACION.toPx()
        val curva = CURVA.toPx()
        repeat(MONEDAS) { i ->
            // Momento de esta moneda, de 0 (sale) a 1 (llega).
            val ms = p * DURACION_TOTAL_MS - i * ESCALONADO_MS
            val t = FastOutSlowInEasing.transform((ms / VUELO_MS).coerceIn(0f, 1f))
            if (ms <= 0f || t >= 1f) return@repeat
            val salida = inicio + Offset((i - (MONEDAS - 1) / 2f) * separacion, 0f)
            // Punto de control de la curva: a medio camino, desplazado arriba y a un lado.
            val lado = if (i % 2 == 0) -1f else 1f
            val control = (salida + fin) / 2f + Offset(lado * curva, -curva)
            val posicion = bezier(salida, control, fin, t)
            dibujarMoneda(posicion, radio = MONEDA_RADIO.toPx() * (1f - 0.35f * t))
        }
    }
}

/** Punto de una curva de Bézier cuadrática en el instante [t] (0 a 1). */
private fun bezier(a: Offset, control: Offset, b: Offset, t: Float): Offset {
    val u = 1f - t
    return a * (u * u) + control * (2 * u * t) + b * (t * t)
}

/** La moneda de los bocetos (como `IconoMoneda`): círculo oro, borde y aro interior. */
private fun DrawScope.dibujarMoneda(centro: Offset, radio: Float) {
    drawCircle(Oro, radio, centro)
    drawCircle(OroBorde, radio, centro, style = Stroke(radio * 0.17f))
    drawCircle(OroBorde, radio * 0.55f, centro, style = Stroke(radio * 0.17f))
}

/**
 * El dinero del contador, que sube contando cuando aumenta (al recoger) en vez de saltar.
 * Al bajar (al pagar una mejora) cambia directamente.
 *
 * Se anima de 0 a 1 un `Animatable` y en cada paso se calcula el número intermedio con `Long`
 * (un `Float` perdería precisión con cifras grandes). Espera [RETRASO_CUENTA_MS] para empezar
 * cuando llegan las primeras monedas.
 *
 * @param animar `false` mientras carga el club: el primer valor que llega no se cuenta desde 0.
 */
@Composable
fun CifraAnimada(valor: Long, animar: Boolean, style: TextStyle, modifier: Modifier = Modifier) {
    val activos = rememberEfectosActivos()
    // Con `remember(animar)` el número se reinicia al valor real cuando termina de cargar.
    var mostrado by remember(animar) { mutableLongStateOf(valor) }
    LaunchedEffect(valor, animar) {
        val desde = mostrado
        if (!activos || !animar || valor <= desde) {
            mostrado = valor
            return@LaunchedEffect
        }
        delay(RETRASO_CUENTA_MS)
        val progreso = Animatable(0f)
        progreso.animateTo(1f, tween(DURACION_CUENTA_MS, easing = FastOutSlowInEasing)) {
            mostrado = desde + ((valor - desde) * value.toDouble()).toLong()
        }
        mostrado = valor
    }
    Text(text = mostrado.comoMonedas(), style = style, maxLines = 1, modifier = modifier)
}

private const val MONEDAS = 8
private const val VUELO_MS = 560f
private const val ESCALONADO_MS = 50f
private const val DURACION_TOTAL_MS = 950
private const val RETRASO_CUENTA_MS = 400L
private const val DURACION_CUENTA_MS = 700
private val SEPARACION = 12.dp
private val CURVA = 46.dp
private val MONEDA_RADIO = 10.dp
