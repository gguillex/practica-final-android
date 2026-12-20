package es.ucam.clubpadel.ui.club

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import es.ucam.clubpadel.R
import es.ucam.clubpadel.ui.theme.ClubPadelTheme

/**
 * Inicio: recoge el estado del [ClubViewModel] compartido y se lo pasa a [InicioScreen].
 *
 * El ViewModel llega por parámetro desde el `NavHost`, que lo pide a la entrada del grafo del
 * juego: así Inicio, Detalle y Perfil ven el mismo club sin leer Firestore tres veces.
 */
@Composable
fun InicioRoute(
    viewModel: ClubViewModel,
    onEntrarAlClub: () -> Unit,
    onZonaClick: (zonaId: String) -> Unit,
    modifier: Modifier = Modifier,
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    InicioScreen(
        uiState = uiState,
        onEntrarAlClub = onEntrarAlClub,
        onZonaClick = onZonaClick,
        modifier = modifier,
    )
}

/** Inicio sin estado: pinta [uiState] y avisa de los eventos. */
@Composable
fun InicioScreen(
    uiState: ClubUiState,
    onEntrarAlClub: () -> Unit,
    onZonaClick: (zonaId: String) -> Unit,
    modifier: Modifier = Modifier,
) {
    when {
        uiState.cargando -> Box(modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
            CircularProgressIndicator()
        }
        uiState.error != null -> Box(modifier.fillMaxSize().padding(24.dp), contentAlignment = Alignment.Center) {
            Text(stringResource(uiState.error), color = MaterialTheme.colorScheme.error)
        }
        else -> Column(
            modifier = modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp),
        ) {
            Text(
                text = stringResource(R.string.titulo_inicio),
                style = MaterialTheme.typography.headlineMedium,
            )
            CajaCard(
                pendiente = uiState.pendiente,
                topeCaja = uiState.topeCaja,
                progreso = uiState.progresoCaja,
                cajaLlena = uiState.cajaLlena,
            )
            OutlinedButton(onClick = onEntrarAlClub, modifier = Modifier.fillMaxWidth()) {
                Text(stringResource(R.string.provisional_entrar_al_club))
            }
            // Zona de ejemplo hasta que HU-07 ponga la lista de zonas.
            OutlinedButton(onClick = { onZonaClick("pistas") }, modifier = Modifier.fillMaxWidth()) {
                Text(stringResource(R.string.provisional_ver_pistas))
            }
        }
    }
}

@Preview(showBackground = true)
@Composable
private fun InicioScreenPreview() {
    ClubPadelTheme {
        InicioScreen(
            uiState = ClubUiState(cargando = false, pendiente = 39_600L, topeCaja = 79_200L),
            onEntrarAlClub = {},
            onZonaClick = {},
        )
    }
}
