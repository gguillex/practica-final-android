package es.ucam.clubpadel.ui.perfil

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ExitToApp
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import es.ucam.clubpadel.R
import es.ucam.clubpadel.ui.auth.AuthViewModel
import es.ucam.clubpadel.ui.theme.ClubPadelTheme

/**
 * Perfil (HU-03): de momento solo el botón de cerrar sesión. HU-10 añade el nombre del club.
 *
 * Cierra sesión con [AuthViewModel] y, cuando el estado dice `sesionCerrada`, vuelve a Login
 * con [onSesionCerrada], que saca de la pila todo el grafo del juego.
 */
@Composable
fun PerfilRoute(
    onSesionCerrada: () -> Unit,
    modifier: Modifier = Modifier,
    authViewModel: AuthViewModel = hiltViewModel(),
) {
    val authUiState by authViewModel.uiState.collectAsStateWithLifecycle()

    LaunchedEffect(authUiState.sesionCerrada) {
        if (authUiState.sesionCerrada) {
            authViewModel.navegacionRealizada()
            onSesionCerrada()
        }
    }

    PerfilScreen(
        onCerrarSesionClick = authViewModel::cerrarSesion,
        modifier = modifier,
    )
}

/** Perfil sin estado: muestra los datos que recibe y avisa de los eventos. */
@Composable
fun PerfilScreen(
    onCerrarSesionClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Column(
        modifier = modifier
            .fillMaxSize()
            .padding(24.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        Text(
            text = stringResource(R.string.titulo_perfil),
            style = MaterialTheme.typography.headlineMedium,
            modifier = Modifier.fillMaxWidth(),
        )
        BotonCerrarSesion(onClick = onCerrarSesionClick)
    }
}

@Composable
private fun BotonCerrarSesion(
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    OutlinedButton(
        onClick = onClick,
        modifier = modifier
            .widthIn(max = 480.dp)
            .fillMaxWidth()
            .heightIn(min = 48.dp),
        colors = ButtonDefaults.outlinedButtonColors(contentColor = MaterialTheme.colorScheme.error),
    ) {
        // El texto del botón ya dice lo que hace: el icono es decorativo.
        Icon(
            Icons.AutoMirrored.Filled.ExitToApp,
            contentDescription = null,
            modifier = Modifier.size(ButtonDefaults.IconSize),
        )
        Text(
            text = stringResource(R.string.perfil_cerrar_sesion),
            modifier = Modifier.padding(start = ButtonDefaults.IconSpacing),
        )
    }
}

@Preview(showBackground = true)
@Composable
private fun PerfilScreenPreview() {
    ClubPadelTheme {
        PerfilScreen(onCerrarSesionClick = {})
    }
}
