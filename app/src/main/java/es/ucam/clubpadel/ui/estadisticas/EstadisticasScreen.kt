package es.ucam.clubpadel.ui.estadisticas

import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import es.ucam.clubpadel.R
import es.ucam.clubpadel.ui.components.PantallaProvisional

/** Estadísticas de los últimos 7 días. Provisional hasta HU-12. */
@Composable
fun EstadisticasRoute(modifier: Modifier = Modifier) {
    PantallaProvisional(
        titulo = stringResource(R.string.titulo_estadisticas),
        descripcion = stringResource(R.string.provisional_descripcion, "HU-12"),
        modifier = modifier,
    )
}
