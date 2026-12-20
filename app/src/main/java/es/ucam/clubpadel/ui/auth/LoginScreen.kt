package es.ucam.clubpadel.ui.auth

import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import es.ucam.clubpadel.R
import es.ucam.clubpadel.ui.components.AccionProvisional
import es.ucam.clubpadel.ui.components.PantallaProvisional

/** Pantalla de login. Provisional hasta HU-02. */
@Composable
fun LoginRoute(
    onSesionIniciada: () -> Unit,
    onIrARegistro: () -> Unit,
    modifier: Modifier = Modifier,
) {
    PantallaProvisional(
        titulo = stringResource(R.string.titulo_login),
        descripcion = stringResource(R.string.provisional_descripcion, "HU-02"),
        modifier = modifier,
        acciones = listOf(
            AccionProvisional(R.string.provisional_iniciar_sesion, onSesionIniciada),
            AccionProvisional(R.string.provisional_ir_a_registro, onIrARegistro),
        ),
    )
}
