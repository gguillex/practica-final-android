package es.ucam.clubpadel.ui.club.efectos

import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.Icon
import androidx.compose.runtime.Composable
import androidx.compose.runtime.State
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.unit.dp
import es.ucam.clubpadel.R
import es.ucam.clubpadel.ui.theme.Marino
import es.ucam.clubpadel.ui.theme.VerdeMejora

/*
 * Efectos que avisan de algo mientras dura (bloque 6): la caja está llena o una zona se puede
 * pagar. Usan `rememberInfiniteTransition`, una animación que se repite sin fin y que Compose
 * para sola cuando el composable sale de la pantalla.
 */

/**
 * El botón Recoger palpita (crece un 5 % y vuelve) mientras la caja está llena, para que el
 * jugador vea que está perdiendo ingresos. La escala va en `graphicsLayer`: el botón no cambia
 * de tamaño en el diseño ni mueve a sus vecinos, y se sigue pudiendo pulsar.
 *
 * `propagateMinConstraints` pasa al botón el ancho mínimo de la caja: si quien lo usa le da
 * todo el ancho (`weight`, `fillMaxWidth`), el botón también lo ocupa.
 */
@Composable
fun PalpitoCajaLlena(llena: Boolean, modifier: Modifier = Modifier, contenido: @Composable () -> Unit) {
    val escala = if (llena && rememberEfectosActivos()) animacionDeVaivenEntre(1f, ESCALA_PALPITO, DURACION_PALPITO_MS) else null
    Box(
        modifier = modifier.graphicsLayer {
            val valor = escala?.value ?: 1f
            scaleX = valor
            scaleY = valor
        },
        propagateMinConstraints = true,
    ) {
        contenido()
    }
}

/**
 * Flecha verde que sube y baja sobre una zona que ya se puede pagar. Es decorativa para
 * TalkBack: el panel de mejora ya dice si el botón Mejorar está activo.
 *
 * Con [Efectos.ACTIVOS] a `false` no se pinta. Con las animaciones del sistema apagadas se
 * pinta quieta: es información, así que solo se quita el movimiento.
 */
@Composable
fun FlechaMejorable(modifier: Modifier = Modifier) {
    if (!Efectos.ACTIVOS) return
    val vaiven = if (rememberEfectosActivos()) animacionDeVaivenEntre(0f, 1f, DURACION_FLECHA_MS) else null
    Box(
        modifier = modifier
            .graphicsLayer { translationY = -SUBIDA_FLECHA.toPx() * (vaiven?.value ?: 0f) }
            .size(TAMANO_FLECHA)
            .shadow(3.dp, CircleShape, ambientColor = Marino, spotColor = Marino)
            .background(VerdeMejora, CircleShape)
            .border(2.dp, Color.White, CircleShape),
        contentAlignment = Alignment.Center,
    ) {
        Icon(
            painter = painterResource(R.drawable.ic_ingresos),
            contentDescription = null,
            tint = Color.White,
            modifier = Modifier.size(TAMANO_ICONO),
        )
    }
}

/** Valor que va de [desde] a [hasta] y vuelve, sin parar. */
@Composable
private fun animacionDeVaivenEntre(desde: Float, hasta: Float, duracionMs: Int): State<Float> =
    rememberInfiniteTransition(label = "vaiven").animateFloat(
        initialValue = desde,
        targetValue = hasta,
        animationSpec = infiniteRepeatable(tween(duracionMs, easing = FastOutSlowInEasing), RepeatMode.Reverse),
        label = "valor",
    )

private const val ESCALA_PALPITO = 1.05f
private const val DURACION_PALPITO_MS = 650
private const val DURACION_FLECHA_MS = 550
/** Diámetro de la flecha: la escena lo usa para colocarla en la esquina de la zona. */
val TAMANO_FLECHA = 26.dp
private val TAMANO_ICONO = 16.dp
private val SUBIDA_FLECHA = 4.dp
