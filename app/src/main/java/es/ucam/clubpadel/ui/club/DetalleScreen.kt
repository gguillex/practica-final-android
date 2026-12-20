package es.ucam.clubpadel.ui.club

import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import es.ucam.clubpadel.R
import es.ucam.clubpadel.ui.components.AccionProvisional
import es.ucam.clubpadel.ui.components.PantallaProvisional

/**
 * Detalle de una zona. Provisional hasta HU-08.
 *
 * @param zonaId identificador recibido por la ruta `Rutas.Detalle`. Se muestra en pantalla para
 * comprobar que el paso de parámetros funciona.
 */
@Composable
fun DetalleRoute(
    zonaId: String,
    onVolver: () -> Unit,
    modifier: Modifier = Modifier,
) {
    PantallaProvisional(
        titulo = stringResource(R.string.titulo_detalle, zonaId),
        descripcion = stringResource(R.string.provisional_descripcion, "HU-08"),
        modifier = modifier,
        acciones = listOf(
            AccionProvisional(R.string.provisional_volver, onVolver),
        ),
    )
}
