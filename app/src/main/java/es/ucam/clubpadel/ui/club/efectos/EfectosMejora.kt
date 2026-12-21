package es.ucam.clubpadel.ui.club.efectos

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shadow
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.unit.dp
import es.ucam.clubpadel.R
import es.ucam.clubpadel.ui.theme.Marino
import es.ucam.clubpadel.ui.theme.Oro

/*
 * Efectos al mejorar una zona (bloque 6): la imagen rebota, un destello blanco se desvanece y
 * sube un "Nv N" dorado. Los tres se disparan con el mismo contador, [rememberSubidasDeNivel].
 */

/**
 * Cuántas veces ha subido de nivel la zona mientras esta pantalla está abierta. Empieza en 0
 * y suma 1 cada vez que [nivel] es mayor que el anterior.
 *
 * Así los efectos reaccionan a lo que llega de Firestore (el nivel nuevo) y no al botón: si la
 * mejora falla, el nivel no sube y no hay efecto. Al abrir la pantalla vale 0, así que no se
 * anima nada que ya estuviera mejorado.
 */
@Composable
fun rememberSubidasDeNivel(nivel: Int): Int {
    var anterior by remember { mutableIntStateOf(nivel) }
    var subidas by remember { mutableIntStateOf(0) }
    LaunchedEffect(nivel) {
        if (nivel > anterior) subidas++
        anterior = nivel
    }
    return subidas
}

/**
 * La zona rebota al subir de nivel: escala de 1 a 1,12 y vuelta a 1 con un muelle (`spring`)
 * que se pasa un poco y se recoloca. La escala se aplica con `graphicsLayer`, que solo
 * redibuja esta capa: no cambia el tamaño en el diseño ni empuja a las zonas vecinas.
 */
@Composable
fun ReboteMejora(subidas: Int, modifier: Modifier = Modifier, contenido: @Composable () -> Unit) {
    val activos = rememberEfectosActivos()
    val escala = remember { Animatable(1f) }
    LaunchedEffect(subidas) {
        if (subidas == 0 || !activos) return@LaunchedEffect
        escala.animateTo(ESCALA_REBOTE, spring(stiffness = Spring.StiffnessMedium))
        escala.animateTo(1f, spring(dampingRatio = Spring.DampingRatioMediumBouncy, stiffness = Spring.StiffnessLow))
    }
    Box(
        modifier = modifier.graphicsLayer {
            scaleX = escala.value
            scaleY = escala.value
        },
    ) {
        contenido()
    }
}

/**
 * Destello blanco sobre la zona que se desvanece en medio segundo. Es un degradado radial
 * (blanco en el centro, transparente en el borde) dibujado en `drawBehind`: la transparencia
 * se lee al dibujar, así que no se recompone nada en cada fotograma.
 */
@Composable
fun DestelloMejora(subidas: Int, modifier: Modifier = Modifier) {
    val activos = rememberEfectosActivos()
    val opacidad = remember { Animatable(0f) }
    LaunchedEffect(subidas) {
        if (subidas == 0 || !activos) return@LaunchedEffect
        opacidad.snapTo(OPACIDAD_DESTELLO)
        opacidad.animateTo(0f, tween(DURACION_DESTELLO_MS))
    }
    Box(
        modifier = modifier
            .fillMaxSize()
            .drawBehind {
                if (opacidad.value > 0f) {
                    val brillo = Brush.radialGradient(
                        colors = listOf(Color.White, Color.White.copy(alpha = 0.7f), Color.Transparent),
                        center = center,
                        radius = size.maxDimension * 0.6f,
                    )
                    drawRect(brillo, alpha = opacidad.value)
                }
            },
    )
}

/**
 * "Nv 4" dorado que sube desde el centro de la zona y se desvanece. Es decorativo para
 * TalkBack (la etiqueta de la zona ya dice el nivel), por eso `clearAndSetSemantics`.
 */
@Composable
fun NivelFlotante(subidas: Int, nivel: Int, modifier: Modifier = Modifier) {
    val activos = rememberEfectosActivos()
    if (subidas == 0 || !activos) return
    val progreso = remember { Animatable(0f) }
    LaunchedEffect(subidas) {
        progreso.snapTo(0f)
        progreso.animateTo(1f, tween(DURACION_NIVEL_MS, easing = FastOutSlowInEasing))
    }
    val subida = with(LocalDensity.current) { SUBIDA_NIVEL.toPx() }
    Text(
        text = stringResource(R.string.escena_nivel_corto, nivel),
        color = Oro,
        style = MaterialTheme.typography.headlineMedium.copy(
            shadow = Shadow(color = Marino, offset = Offset(0f, 3f), blurRadius = 6f),
        ),
        modifier = modifier
            .clearAndSetSemantics { }
            .graphicsLayer {
                translationY = -subida * progreso.value
                // Entero el primer 40 % y luego se desvanece.
                alpha = ((1f - progreso.value) / 0.6f).coerceIn(0f, 1f)
                val escala = 0.7f + 0.5f * progreso.value.coerceAtMost(0.4f) / 0.4f
                scaleX = escala
                scaleY = escala
            },
    )
}

private const val ESCALA_REBOTE = 1.12f
private const val OPACIDAD_DESTELLO = 0.85f
private const val DURACION_DESTELLO_MS = 550
private const val DURACION_NIVEL_MS = 1_200
private val SUBIDA_NIVEL = 56.dp
