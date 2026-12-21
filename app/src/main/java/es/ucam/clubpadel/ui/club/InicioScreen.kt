package es.ucam.clubpadel.ui.club

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import es.ucam.clubpadel.R
import es.ucam.clubpadel.ui.components.ContenidoSegunEstado
import es.ucam.clubpadel.ui.components.EfectoErrorEnSnackbar
import es.ucam.clubpadel.ui.theme.ClubPadelTheme

/**
 * Inicio: recoge el estado del [ClubViewModel] compartido y se lo pasa a [InicioScreen].
 *
 * El ViewModel llega por parámetro desde el `NavHost`, que lo pide a la entrada del grafo del
 * juego: así Inicio, Club, Detalle y Perfil ven el mismo club sin leer Firestore varias veces.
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

    // Si recoger falla, se avisa con un Snackbar (HU-09).
    EfectoErrorEnSnackbar(
        error = uiState.errorOperacion,
        snackbarHostState = snackbarHostState,
        onErrorMostrado = viewModel::errorMostrado,
    )

    InicioScreen(
        uiState = uiState,
        snackbarHostState = snackbarHostState,
        onRecogerClick = viewModel::recogerCaja,
        onReintentarClick = viewModel::reintentar,
        onEntrarAlClub = onEntrarAlClub,
        onZonaClick = onZonaClick,
        modifier = modifier,
    )
}

/**
 * Inicio sin estado: pinta [uiState] y avisa de los eventos. Mientras carga muestra una
 * rueda y, si falla, el error con Reintentar (HU-09).
 */
@Composable
fun InicioScreen(
    uiState: ClubUiState,
    snackbarHostState: SnackbarHostState,
    onRecogerClick: () -> Unit,
    onReintentarClick: () -> Unit,
    onEntrarAlClub: () -> Unit,
    onZonaClick: (zonaId: String) -> Unit,
    modifier: Modifier = Modifier,
) {
    Box(modifier = modifier.fillMaxSize()) {
        ContenidoSegunEstado(
            cargando = uiState.cargando,
            error = uiState.error,
            onReintentar = onReintentarClick,
        ) {
            ContenidoInicio(uiState, onRecogerClick, onEntrarAlClub, onZonaClick)
        }
        SnackbarHost(snackbarHostState, modifier = Modifier.align(Alignment.BottomCenter))
    }
}

/**
 * Contenido de Inicio con el club cargado (HU-07, boceto 03): la cabecera marino, la caja que
 * se solapa con ella, la vista previa del club (HU-15) y la fila de zonas.
 *
 * @param cabeceraOscura `false` en tablet, donde la cabecera es clara (boceto 08).
 * @param zonaSeleccionada en tablet, la zona cuyo detalle se ve a la derecha (HU-18).
 */
@Composable
fun ContenidoInicio(
    uiState: ClubUiState,
    onRecogerClick: () -> Unit,
    onEntrarAlClub: () -> Unit,
    onZonaClick: (zonaId: String) -> Unit,
    modifier: Modifier = Modifier,
    cabeceraOscura: Boolean = true,
    zonaSeleccionada: String? = null,
) {
    Column(
        modifier = modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(bottom = 16.dp),
    ) {
        CabeceraInicio(
            nombreClub = uiState.nombreClub,
            jugadoresEnPista = uiState.jugadoresEnPista,
            dinero = uiState.dinero,
            ingresosPorSegundo = uiState.ingresosPorSegundo,
            oscura = cabeceraOscura,
        )
        CajaCard(
            uiState = uiState,
            onRecogerClick = onRecogerClick,
            botonAlLado = !cabeceraOscura,
            modifier = Modifier
                .padding(horizontal = 20.dp)
                .then(if (cabeceraOscura) Modifier.solaparArriba(36.dp) else Modifier.padding(top = 12.dp)),
        )
        VistaPreviaClub(
            zonas = uiState.zonas,
            visitantes = uiState.visitantes,
            onEntrarAlClub = onEntrarAlClub,
            zonaSeleccionada = zonaSeleccionada,
            modifier = Modifier.padding(start = 20.dp, end = 20.dp, top = 12.dp),
        )
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(start = 20.dp, end = 20.dp, top = 12.dp, bottom = 8.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.Bottom,
        ) {
            Text(
                text = stringResource(R.string.inicio_tus_zonas),
                style = MaterialTheme.typography.headlineSmall,
                modifier = Modifier.semantics { heading() },
            )
            Text(
                text = stringResource(R.string.inicio_desliza),
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }
        // La fila ocupa todo el ancho para que las tarjetas lleguen al borde al desplazarla.
        FilaDeZonas(zonas = uiState.zonas, onZonaClick = onZonaClick, zonaSeleccionada = zonaSeleccionada)
    }
}

/** Estado del boceto para las vistas previas: Club Los Pinos con la caja al 75 %. */
internal val estadoDeEjemplo = ClubUiState(
    cargando = false,
    nombreClub = "Club Los Pinos",
    dinero = 2_480L,
    zonas = zonasDeEjemplo,
    ingresosPorSegundo = 26L,
    pendiente = 140_400L,
    topeCaja = 187_200L,
    horasTope = 2L,
    segundosHastaLlenar = 1_800L,
    jugadoresEnPista = 12,
    visitantes = 14,
)

@Preview(showBackground = true, backgroundColor = 0xFFF3F6F9, widthDp = 390, heightDp = 844)
@Composable
private fun InicioScreenPreview() {
    ClubPadelTheme(oscuro = false) {
        InicioScreen(
            uiState = estadoDeEjemplo,
            snackbarHostState = remember { SnackbarHostState() },
            onRecogerClick = {},
            onReintentarClick = {},
            onEntrarAlClub = {},
            onZonaClick = {},
        )
    }
}
