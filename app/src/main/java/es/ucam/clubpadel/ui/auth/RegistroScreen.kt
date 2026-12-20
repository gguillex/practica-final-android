package es.ucam.clubpadel.ui.auth

import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import es.ucam.clubpadel.R
import es.ucam.clubpadel.ui.components.AccionProvisional
import es.ucam.clubpadel.ui.components.PantallaProvisional

/** Pantalla de registro. Provisional hasta HU-01. */
@Composable
fun RegistroRoute(
    onRegistroCompletado: () -> Unit,
    onVolverALogin: () -> Unit,
    modifier: Modifier = Modifier,
) {
    PantallaProvisional(
        titulo = stringResource(R.string.titulo_registro),
        descripcion = stringResource(R.string.provisional_descripcion, "HU-01"),
        modifier = modifier,
        acciones = listOf(
            AccionProvisional(R.string.provisional_crear_club, onRegistroCompletado),
            AccionProvisional(R.string.provisional_volver_a_login, onVolverALogin),
        ),
    )
}
