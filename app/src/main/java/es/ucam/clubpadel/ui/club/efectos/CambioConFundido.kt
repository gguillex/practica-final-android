package es.ucam.clubpadel.ui.club.efectos

import androidx.compose.animation.Crossfade
import androidx.compose.animation.core.tween
import androidx.compose.foundation.layout.Box
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier

/**
 * Cuando [estado] cambia, el contenido viejo se desvanece mientras aparece el nuevo
 * (`Crossfade`). Se usa al cambiar el aspecto de una zona (`cafeteria_1` → `cafeteria_2`) y
 * cuando un solar pasa a tener pista.
 *
 * `Crossfade` compone a la vez el contenido viejo y el nuevo durante [DURACION_FUNDIDO_MS] y
 * luego descarta el viejo. Sin efectos se pinta el nuevo directamente.
 */
@Composable
fun <T> CambioConFundido(estado: T, modifier: Modifier = Modifier, contenido: @Composable (T) -> Unit) {
    if (rememberEfectosActivos()) {
        Crossfade(
            targetState = estado,
            modifier = modifier,
            animationSpec = tween(DURACION_FUNDIDO_MS),
            label = "fundido",
            content = contenido,
        )
    } else {
        Box(modifier = modifier) { contenido(estado) }
    }
}

private const val DURACION_FUNDIDO_MS = 600
