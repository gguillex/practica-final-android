package es.ucam.clubpadel.ui.perfil

import androidx.annotation.StringRes
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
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
import androidx.compose.material3.Card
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
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import es.ucam.clubpadel.R
import es.ucam.clubpadel.ui.auth.AuthViewModel
import es.ucam.clubpadel.ui.club.ClubViewModel
import es.ucam.clubpadel.ui.components.ContenidoSegunEstado
import es.ucam.clubpadel.ui.components.comoMonedas
import es.ucam.clubpadel.ui.theme.ClubPadelTheme

/**
 * Perfil (HU-10): el nombre del club y el botón de cerrar sesión (HU-03).
 *
 * Usa dos ViewModels, cada uno para lo suyo: el [ClubViewModel] compartido del grafo del juego
 * para los datos del club (no vuelve a leer Firestore) y un [AuthViewModel] para la sesión.
 * El interruptor de notificaciones llegará con HU-14.
 */
@Composable
fun PerfilRoute(
    clubViewModel: ClubViewModel,
    onSesionCerrada: () -> Unit,
    modifier: Modifier = Modifier,
    authViewModel: AuthViewModel = hiltViewModel(),
) {
    val clubUiState by clubViewModel.uiState.collectAsStateWithLifecycle()
    val authUiState by authViewModel.uiState.collectAsStateWithLifecycle()

    LaunchedEffect(authUiState.sesionCerrada) {
        if (authUiState.sesionCerrada) {
            authViewModel.navegacionRealizada()
            onSesionCerrada()
        }
    }

    PerfilScreen(
        cargando = clubUiState.cargando,
        error = clubUiState.error,
        nombreClub = clubUiState.nombreClub,
        dinero = clubUiState.dinero,
        onReintentarClick = clubViewModel::reintentar,
        onCerrarSesionClick = authViewModel::cerrarSesion,
        modifier = modifier,
    )
}

/**
 * Perfil sin estado. El botón de cerrar sesión está fuera del estado de carga: si el club no
 * se puede cargar, el jugador tiene que poder salir igualmente.
 */
@Composable
fun PerfilScreen(
    cargando: Boolean,
    @StringRes error: Int?,
    nombreClub: String,
    dinero: Long,
    onReintentarClick: () -> Unit,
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
        Box(modifier = Modifier.weight(1f), contentAlignment = Alignment.TopCenter) {
            ContenidoSegunEstado(cargando = cargando, error = error, onReintentar = onReintentarClick) {
                TarjetaClub(nombreClub = nombreClub, dinero = dinero)
            }
        }
        BotonCerrarSesion(onClick = onCerrarSesionClick)
    }
}

@Composable
private fun TarjetaClub(
    nombreClub: String,
    dinero: Long,
    modifier: Modifier = Modifier,
) {
    Card(
        modifier = modifier
            .widthIn(max = 480.dp)
            .fillMaxWidth(),
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(4.dp),
        ) {
            Text(
                text = stringResource(R.string.perfil_tu_club),
                style = MaterialTheme.typography.labelLarge,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
            Text(
                text = nombreClub,
                style = MaterialTheme.typography.headlineSmall,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis,
            )
            Text(
                text = stringResource(R.string.caja_cantidad, dinero.comoMonedas()),
                style = MaterialTheme.typography.bodyLarge,
            )
        }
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
        PerfilScreen(
            cargando = false,
            error = null,
            nombreClub = "Club Ana",
            dinero = 12_345L,
            onReintentarClick = {},
            onCerrarSesionClick = {},
        )
    }
}

@Preview(showBackground = true)
@Composable
private fun PerfilScreenErrorPreview() {
    ClubPadelTheme(oscuro = true) {
        PerfilScreen(
            cargando = false,
            error = R.string.error_club_no_encontrado,
            nombreClub = "",
            dinero = 0L,
            onReintentarClick = {},
            onCerrarSesionClick = {},
        )
    }
}
