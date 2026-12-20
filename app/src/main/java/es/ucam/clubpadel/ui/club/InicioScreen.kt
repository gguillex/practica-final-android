package es.ucam.clubpadel.ui.club

import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import es.ucam.clubpadel.R
import es.ucam.clubpadel.ui.components.AccionProvisional
import es.ucam.clubpadel.ui.components.PantallaProvisional

/** Pantalla de Inicio. Provisional hasta HU-07. */
@Composable
fun InicioRoute(
    onEntrarAlClub: () -> Unit,
    onZonaClick: (zonaId: String) -> Unit,
    modifier: Modifier = Modifier,
) {
    PantallaProvisional(
        titulo = stringResource(R.string.titulo_inicio),
        descripcion = stringResource(R.string.provisional_descripcion, "HU-07"),
        modifier = modifier,
        acciones = listOf(
            AccionProvisional(R.string.provisional_entrar_al_club, onEntrarAlClub),
            // Zona de ejemplo para probar el paso de parámetros hasta que exista la lista de zonas.
            AccionProvisional(R.string.provisional_ver_pistas) { onZonaClick("pistas") },
        ),
    )
}
