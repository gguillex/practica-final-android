package es.ucam.clubpadel.ui.club

import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import es.ucam.clubpadel.R
import es.ucam.clubpadel.ui.components.AccionProvisional
import es.ucam.clubpadel.ui.components.PantallaProvisional

/** Escena del club a pantalla completa. Provisional hasta HU-15. */
@Composable
fun ClubRoute(
    onVolverAInicio: () -> Unit,
    modifier: Modifier = Modifier,
) {
    PantallaProvisional(
        titulo = stringResource(R.string.titulo_club),
        descripcion = stringResource(R.string.provisional_descripcion, "HU-15"),
        modifier = modifier,
        acciones = listOf(
            AccionProvisional(R.string.provisional_volver_a_inicio, onVolverAInicio),
        ),
    )
}
