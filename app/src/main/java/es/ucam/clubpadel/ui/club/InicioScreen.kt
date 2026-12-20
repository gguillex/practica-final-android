package es.ucam.clubpadel.ui.club

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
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
    val snackbarHostState = remember { SnackbarHostState() }

    // Si recoger falla, se avisa con un Snackbar. Cuando se cierra, el ViewModel olvida el error;
    // hacerlo antes cambiaría la clave del efecto y cortaría el Snackbar.
    val mensajeError = uiState.errorOperacion?.let { stringResource(it) }
    LaunchedEffect(mensajeError) {
        if (mensajeError != null) {
            snackbarHostState.showSnackbar(mensajeError)
            viewModel.errorMostrado()
        }
    }

    InicioScreen(
        uiState = uiState,
        snackbarHostState = snackbarHostState,
        onRecogerClick = viewModel::recogerCaja,
        onEntrarAlClub = onEntrarAlClub,
        onZonaClick = onZonaClick,
        modifier = modifier,
    )
}

/** Inicio sin estado: pinta [uiState] y avisa de los eventos. */
@Composable
fun InicioScreen(
    uiState: ClubUiState,
    snackbarHostState: SnackbarHostState,
    onRecogerClick: () -> Unit,
    onEntrarAlClub: () -> Unit,
    onZonaClick: (zonaId: String) -> Unit,
    modifier: Modifier = Modifier,
) {
    Box(modifier = modifier.fillMaxSize()) {
        when {
            uiState.cargando -> CircularProgressIndicator(Modifier.align(Alignment.Center))
            uiState.error != null -> Text(
                text = stringResource(uiState.error),
                color = MaterialTheme.colorScheme.error,
                modifier = Modifier.align(Alignment.Center).padding(24.dp),
            )
            else -> ContenidoInicio(uiState, onRecogerClick, onEntrarAlClub, onZonaClick)
        }
        SnackbarHost(snackbarHostState, modifier = Modifier.align(Alignment.BottomCenter))
    }
}

/**
 * Contenido de Inicio con el club cargado (HU-07): dinero, caja, jugadores y visitantes,
 * la fila de zonas y el botón para entrar en la escena del club.
 */
@Composable
private fun ContenidoInicio(
    uiState: ClubUiState,
    onRecogerClick: () -> Unit,
    onEntrarAlClub: () -> Unit,
    onZonaClick: (zonaId: String) -> Unit,
    modifier: Modifier = Modifier,
) {
    Column(
        modifier = modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(vertical = 16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp),
    ) {
        val margen = Modifier.padding(horizontal = 16.dp)
        ResumenClub(
            nombreClub = uiState.nombreClub,
            dinero = uiState.dinero,
            ingresosPorSegundo = uiState.ingresosPorSegundo,
            modifier = margen,
        )
        CajaCard(
            pendiente = uiState.pendiente,
            topeCaja = uiState.topeCaja,
            progreso = uiState.progresoCaja,
            cajaLlena = uiState.cajaLlena,
            sePuedeRecoger = uiState.sePuedeRecoger,
            recogiendo = uiState.recogiendo,
            onRecogerClick = onRecogerClick,
            modifier = margen,
        )
        DatosDelClub(
            jugadoresEnPista = uiState.jugadoresEnPista,
            visitantes = uiState.visitantes,
            modifier = margen,
        )
        Text(
            text = stringResource(R.string.inicio_tus_zonas),
            style = MaterialTheme.typography.titleLarge,
            modifier = margen,
        )
        // La fila ocupa todo el ancho para que las tarjetas lleguen al borde al desplazarla.
        FilaDeZonas(zonas = uiState.zonas, onZonaClick = onZonaClick)
        OutlinedButton(
            onClick = onEntrarAlClub,
            modifier = margen
                .fillMaxWidth()
                .heightIn(min = 48.dp),
        ) {
            Text(stringResource(R.string.inicio_entrar_al_club))
        }
    }
}

@Preview(showBackground = true)
@Composable
private fun InicioScreenPreview() {
    ClubPadelTheme {
        InicioScreen(
            uiState = ClubUiState(
                cargando = false,
                nombreClub = "Club Ana",
                dinero = 12_345L,
                zonas = zonasDeEjemplo,
                ingresosPorSegundo = 21L,
                pendiente = 39_600L,
                topeCaja = 79_200L,
                jugadoresEnPista = 12,
                visitantes = 16,
            ),
            snackbarHostState = remember { SnackbarHostState() },
            onRecogerClick = {},
            onEntrarAlClub = {},
            onZonaClick = {},
        )
    }
}
