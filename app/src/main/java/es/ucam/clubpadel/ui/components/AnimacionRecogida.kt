package es.ucam.clubpadel.ui.components

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.LiveRegionMode
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.liveRegion
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import kotlinx.coroutines.delay
import es.ucam.clubpadel.R
import es.ucam.clubpadel.ui.club.efectos.rememberEfectosActivos
import es.ucam.clubpadel.ui.theme.Lima
import es.ucam.clubpadel.ui.theme.Marino

/**
 * Animación al recoger la caja (HU-20): una moneda con "+140.400" que sube y se desvanece.
 *
 * - [monedas] es el efecto puntual que guarda el ViewModel tras recoger. Cuando deja de ser
 *   `null`, `LaunchedEffect` lanza la animación y al terminar llama a [onTerminada] para que el
 *   ViewModel lo borre (así no se repite al volver a la pantalla).
 * - `Animatable` va de 0 a 1 en 1,1 s y se aplica con `graphicsLayer` (desplazamiento y
 *   transparencia): solo se redibuja esta capa, no se recompone la pantalla en cada fotograma.
 * - No bloquea la interfaz: no tiene `clickable`, así que los toques pasan a lo que hay debajo.
 * - TalkBack anuncia "Has recogido 140.400 monedas" (`liveRegion`).
 * - Sin efectos (bloque 6: constante `Efectos.ACTIVOS` o animaciones del sistema apagadas) la
 *   píldora se queda quieta el mismo tiempo, sin subir ni desvanecerse: la cantidad se sigue
 *   viendo y TalkBack la sigue anunciando.
 */
@Composable
fun AnimacionRecogida(
    monedas: Long?,
    onTerminada: () -> Unit,
    modifier: Modifier = Modifier,
) {
    if (monedas == null) return
    val efectos = rememberEfectosActivos()
    val progreso = remember(monedas) { Animatable(0f) }
    LaunchedEffect(monedas) {
        if (efectos) {
            progreso.animateTo(1f, animationSpec = tween(DURACION_MS, easing = FastOutSlowInEasing))
        } else {
            // Con la escala de animaciones a 0, Compose acabaría la animación al instante.
            delay(DURACION_MS.toLong())
        }
        onTerminada()
    }
    val subida = with(LocalDensity.current) { 90.dp.toPx() }
    val anuncio = stringResource(R.string.recogida_anuncio, monedas.comoMonedas())
    Row(
        modifier = modifier
            .graphicsLayer {
                if (!efectos) return@graphicsLayer
                translationY = -subida * progreso.value
                // Se ve entera la primera mitad y luego se desvanece.
                alpha = (2f - 2f * progreso.value).coerceIn(0f, 1f)
                val escala = 0.8f + 0.4f * progreso.value
                scaleX = escala
                scaleY = escala
            }
            .background(Marino, RoundedCornerShape(20.dp))
            .padding(horizontal = 14.dp, vertical = 6.dp)
            .semantics {
                contentDescription = anuncio
                liveRegion = LiveRegionMode.Polite
            },
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(6.dp),
    ) {
        IconoMoneda(tamano = 24.dp)
        Text(
            text = stringResource(R.string.recogida_cantidad, monedas.comoMonedas()),
            style = MaterialTheme.typography.headlineSmall,
            color = Lima,
        )
    }
}

private const val DURACION_MS = 1_100
