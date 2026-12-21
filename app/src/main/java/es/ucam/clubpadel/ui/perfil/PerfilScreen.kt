package es.ucam.clubpadel.ui.perfil

import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import es.ucam.clubpadel.R
import es.ucam.clubpadel.ui.components.AccionProvisional
import es.ucam.clubpadel.ui.components.PantallaProvisional

/** Perfil y ajustes. Provisional hasta HU-10. */
@Composable
fun PerfilRoute(
    onSesionCerrada: () -> Unit,
    modifier: Modifier = Modifier,
) {
    PantallaProvisional(
        titulo = stringResource(R.string.titulo_perfil),
        descripcion = stringResource(R.string.provisional_descripcion, "HU-10"),
        modifier = modifier,
        acciones = listOf(
            AccionProvisional(R.string.provisional_cerrar_sesion, onSesionCerrada),
        ),
    )
}
