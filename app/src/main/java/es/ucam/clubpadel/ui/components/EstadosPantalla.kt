package es.ucam.clubpadel.ui.components

import androidx.annotation.StringRes
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.LiveRegionMode
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.liveRegion
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import es.ucam.clubpadel.R
import es.ucam.clubpadel.ui.theme.ClubPadelTheme

/*
 * Estados comunes de las pantallas (HU-09): cargando, error y contenido.
 * Todas las pantallas del juego los usan, así que se ven y se comportan igual.
 */

/**
 * Elige qué enseñar según el estado:
 * - [cargando] → [IndicadorCarga];
 * - [error] distinto de `null` → [MensajeError] con el botón Reintentar;
 * - si no, el [contenido].
 */
@Composable
fun ContenidoSegunEstado(
    cargando: Boolean,
    @StringRes error: Int?,
    onReintentar: () -> Unit,
    modifier: Modifier = Modifier,
    contenido: @Composable () -> Unit,
) {
    when {
        cargando -> IndicadorCarga(modifier)
        error != null -> MensajeError(mensaje = error, onReintentar = onReintentar, modifier = modifier)
        else -> contenido()
    }
}

/** Rueda de carga centrada. TalkBack lee "Cargando". */
@Composable
fun IndicadorCarga(modifier: Modifier = Modifier) {
    val descripcion = stringResource(R.string.cargando)
    Box(modifier = modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
        CircularProgressIndicator(modifier = Modifier.semantics { contentDescription = descripcion })
    }
}

/**
 * Mensaje de error a pantalla completa con un botón para volver a intentarlo.
 * `liveRegion` hace que TalkBack lo lea en cuanto aparece.
 */
@Composable
fun MensajeError(
    @StringRes mensaje: Int,
    onReintentar: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Column(
        modifier = modifier
            .fillMaxSize()
            .padding(24.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp, Alignment.CenterVertically),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        Icon(
            Icons.Filled.Warning,
            contentDescription = null,
            tint = MaterialTheme.colorScheme.error,
            modifier = Modifier.size(48.dp),
        )
        Text(
            text = stringResource(mensaje),
            style = MaterialTheme.typography.bodyLarge,
            textAlign = TextAlign.Center,
            modifier = Modifier.semantics { liveRegion = LiveRegionMode.Polite },
        )
        OutlinedButton(onClick = onReintentar, modifier = Modifier.heightIn(min = 48.dp)) {
            Icon(Icons.Filled.Refresh, contentDescription = null, modifier = Modifier.size(ButtonDefaults.IconSize))
            Text(
                text = stringResource(R.string.reintentar),
                modifier = Modifier.padding(start = ButtonDefaults.IconSpacing),
            )
        }
    }
}

/**
 * Enseña en un `Snackbar` el error de una operación (recoger, mejorar) y después avisa con
 * [onErrorMostrado] para que el ViewModel lo olvide.
 *
 * Se avisa al terminar y no antes: si el ViewModel borrara el error al empezar, cambiaría
 * la clave del `LaunchedEffect` y el `Snackbar` se cortaría.
 */
@Composable
fun EfectoErrorEnSnackbar(
    @StringRes error: Int?,
    snackbarHostState: SnackbarHostState,
    onErrorMostrado: () -> Unit,
) {
    val mensaje = error?.let { stringResource(it) }
    LaunchedEffect(mensaje) {
        if (mensaje != null) {
            snackbarHostState.showSnackbar(mensaje)
            onErrorMostrado()
        }
    }
}

@Preview(showBackground = true)
@Composable
private fun MensajeErrorPreview() {
    ClubPadelTheme {
        MensajeError(mensaje = R.string.error_sin_conexion, onReintentar = {})
    }
}

@Preview(showBackground = true)
@Composable
private fun IndicadorCargaPreview() {
    ClubPadelTheme(oscuro = true) {
        IndicadorCarga()
    }
}
