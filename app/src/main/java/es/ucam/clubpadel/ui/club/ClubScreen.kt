package es.ucam.clubpadel.ui.club

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.WindowInsetsSides
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.only
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowLeft
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.layout.boundsInRoot
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.pluralStringResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import es.ucam.clubpadel.R
import es.ucam.clubpadel.ui.club.efectos.CifraAnimada
import es.ucam.clubpadel.ui.club.efectos.MonedasVolando
import es.ucam.clubpadel.ui.club.efectos.PalpitoCajaLlena
import es.ucam.clubpadel.ui.club.efectos.VibracionCorta
import es.ucam.clubpadel.ui.club.escena.EscenaClub
import es.ucam.clubpadel.ui.club.escena.MundoClub
import es.ucam.clubpadel.ui.components.AnimacionRecogida
import es.ucam.clubpadel.ui.components.BotonLima
import es.ucam.clubpadel.ui.components.ContenidoSegunEstado
import es.ucam.clubpadel.ui.components.EfectoErrorEnSnackbar
import es.ucam.clubpadel.ui.components.IconoMoneda
import es.ucam.clubpadel.ui.components.PildoraMarino
import es.ucam.clubpadel.ui.components.comoMonedas
import es.ucam.clubpadel.ui.components.conMiles
import es.ucam.clubpadel.ui.theme.ClubPadelTheme
import es.ucam.clubpadel.ui.theme.Hierba
import es.ucam.clubpadel.ui.theme.Lima

/**
 * Club a pantalla completa (HU-15): la escena y la interfaz flotante. Usa el mismo
 * [ClubViewModel] compartido que Inicio, así que la caja y el dinero son los mismos.
 *
 * La zona seleccionada es estado de la interfaz (qué panel está abierto), no del juego: vive
 * aquí con `rememberSaveable`, que lo conserva al girar el móvil.
 */
@Composable
fun ClubRoute(
    viewModel: ClubViewModel,
    onVolverAInicio: () -> Unit,
    onVerDetalle: (zonaId: String) -> Unit,
    modifier: Modifier = Modifier,
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val snackbarHostState = remember { SnackbarHostState() }
    var zonaSeleccionada by rememberSaveable { mutableStateOf<String?>(null) }

    EfectoErrorEnSnackbar(
        error = uiState.errorOperacion,
        snackbarHostState = snackbarHostState,
        onErrorMostrado = viewModel::errorMostrado,
    )

    ClubScreen(
        uiState = uiState,
        zonaSeleccionada = zonaSeleccionada,
        snackbarHostState = snackbarHostState,
        onZonaClick = { zonaSeleccionada = it },
        onCerrarPanel = { zonaSeleccionada = null },
        onRecogerClick = viewModel::recogerCaja,
        onMejorarClick = viewModel::mejorarZona,
        onVolverAInicio = onVolverAInicio,
        onVerDetalle = onVerDetalle,
        onReintentarClick = viewModel::reintentar,
        onAnimacionTerminada = viewModel::animacionMostrada,
        modifier = modifier,
    )
}

/** Club sin estado. La escena se queda dentro de la zona segura (sin barras del sistema encima). */
@Composable
fun ClubScreen(
    uiState: ClubUiState,
    zonaSeleccionada: String?,
    snackbarHostState: SnackbarHostState,
    onZonaClick: (zonaId: String) -> Unit,
    onCerrarPanel: () -> Unit,
    onRecogerClick: () -> Unit,
    onMejorarClick: (zonaId: String) -> Unit,
    onVolverAInicio: () -> Unit,
    onVerDetalle: (zonaId: String) -> Unit,
    onReintentarClick: () -> Unit,
    modifier: Modifier = Modifier,
    onAnimacionTerminada: () -> Unit = {},
) {
    // Bloque 6: dónde están el botón Recoger y el contador, para que las monedas vuelen de uno a otro.
    var posicionRecoger by remember { mutableStateOf(Offset.Unspecified) }
    var posicionContador by remember { mutableStateOf(Offset.Unspecified) }
    Box(modifier = modifier.fillMaxSize().background(Hierba)) {
        ContenidoSegunEstado(cargando = uiState.cargando, error = uiState.error, onReintentar = onReintentarClick) {
            EscenaClub(
                zonas = uiState.zonas,
                // Basta con que se vean las zonas: los árboles de abajo se pueden cortar.
                hastaY = MundoClub.FIN_ZONAS,
                zonaSeleccionada = zonaSeleccionada,
                onZonaClick = onZonaClick,
                modifier = Modifier
                    .fillMaxSize()
                    .windowInsetsPadding(WindowInsets.safeDrawing),
            )
        }
        InterfazFlotante(
            uiState = uiState,
            onVolverAInicio = onVolverAInicio,
            onRecogerClick = onRecogerClick,
            onPosicionRecoger = { posicionRecoger = it },
            onPosicionContador = { posicionContador = it },
            modifier = Modifier
                .align(Alignment.TopCenter)
                .windowInsetsPadding(WindowInsets.safeDrawing.only(WindowInsetsSides.Top + WindowInsetsSides.Horizontal))
                .padding(horizontal = 16.dp, vertical = 14.dp)
                .widthIn(max = 560.dp),
        )
        // Bloque 6: al recoger, las monedas vuelan del botón al contador y el móvil vibra.
        MonedasVolando(
            disparo = uiState.monedasRecogidas,
            desde = posicionRecoger,
            hasta = posicionContador,
            modifier = Modifier.fillMaxSize(),
        )
        VibracionCorta(disparo = uiState.monedasRecogidas)
        // HU-20: la moneda sube desde el botón Recoger.
        AnimacionRecogida(
            monedas = uiState.monedasRecogidas,
            onTerminada = onAnimacionTerminada,
            modifier = Modifier
                .align(Alignment.TopCenter)
                .windowInsetsPadding(WindowInsets.safeDrawing.only(WindowInsetsSides.Top))
                .padding(top = 130.dp),
        )
        // HU-16: al tocar una zona se abre su panel de mejora.
        val zona = zonaSeleccionada?.let { uiState.zona(it) }
        if (zona != null) {
            PanelMejora(
                zona = zona,
                mejorando = uiState.zonaMejorando == zona.id,
                onMejorarClick = { onMejorarClick(zona.id) },
                onVerDetalleClick = { onVerDetalle(zona.id) },
                onCerrar = onCerrarPanel,
            )
        }
        SnackbarHost(
            snackbarHostState,
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .navigationBarsPadding(),
        )
    }
}

/**
 * Las dos filas de píldoras de arriba: volver, monedas e ingresos; y Recoger con los visitantes.
 * Cada píldora lleva una descripción completa para TalkBack ("2.480 monedas").
 */
@Composable
private fun InterfazFlotante(
    uiState: ClubUiState,
    onVolverAInicio: () -> Unit,
    onRecogerClick: () -> Unit,
    onPosicionRecoger: (Offset) -> Unit,
    onPosicionContador: (Offset) -> Unit,
    modifier: Modifier = Modifier,
) {
    Column(modifier = modifier.fillMaxWidth(), verticalArrangement = Arrangement.spacedBy(8.dp)) {
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            val volver = stringResource(R.string.club_volver_descripcion)
            PildoraMarino(
                onClick = onVolverAInicio,
                relleno = PaddingValues(start = 8.dp, end = 14.dp),
                modifier = Modifier.semantics { contentDescription = volver },
            ) {
                Icon(Icons.AutoMirrored.Filled.KeyboardArrowLeft, contentDescription = null)
                Text(stringResource(R.string.club_volver_inicio), style = MaterialTheme.typography.titleMedium)
            }
            val monedas = stringResource(R.string.caja_cantidad, uiState.dinero.comoMonedas())
            PildoraMarino(modifier = Modifier.clearAndSetSemantics { contentDescription = monedas }) {
                IconoMoneda(Modifier.onGloballyPositioned { onPosicionContador(it.boundsInRoot().center) })
                // Sube contando al recoger (bloque 6). Mientras carga no anima: el primer valor no cuenta desde 0.
                CifraAnimada(valor = uiState.dinero, animar = !uiState.cargando, style = MaterialTheme.typography.headlineSmall)
            }
            val ingresos = stringResource(R.string.ingresos_descripcion, uiState.ingresosPorSegundo.comoMonedas())
            PildoraMarino(modifier = Modifier.weight(1f).clearAndSetSemantics { contentDescription = ingresos }) {
                Icon(painterResource(R.drawable.ic_ingresos), contentDescription = null, tint = Lima, modifier = Modifier.size(18.dp))
                Text(
                    stringResource(R.string.ingresos_por_segundo, uiState.ingresosPorSegundo.comoMonedas()),
                    style = MaterialTheme.typography.headlineSmall,
                    maxLines = 1,
                )
            }
        }
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalAlignment = Alignment.CenterVertically) {
            // Bloque 6: palpita mientras la caja está llena.
            PalpitoCajaLlena(
                llena = uiState.cajaLlena,
                modifier = Modifier
                    .weight(1f)
                    .onGloballyPositioned { onPosicionRecoger(it.boundsInRoot().center) },
            ) {
                BotonLima(
                    texto = stringResource(R.string.caja_recoger_cantidad, uiState.pendiente.comoMonedas()),
                    onClick = onRecogerClick,
                    enabled = uiState.sePuedeRecoger,
                    cargando = uiState.recogiendo,
                    conMoneda = true,
                    alto = 44.dp,
                    forma = RoundedCornerShape(22.dp),
                    sombra = true,
                )
            }
            ChipVisitantes(visitantes = uiState.visitantes)
        }
    }
}

/** "14 visitantes" en una píldora marino. Lo usan el Club y la vista previa de Inicio. */
@Composable
fun ChipVisitantes(visitantes: Int, modifier: Modifier = Modifier, alto: androidx.compose.ui.unit.Dp = 44.dp) {
    PildoraMarino(modifier = modifier, alto = alto, relleno = PaddingValues(horizontal = 12.dp)) {
        Icon(painterResource(R.drawable.ic_visitantes), contentDescription = null, modifier = Modifier.size(18.dp))
        Text(
            pluralStringResource(R.plurals.visitantes, visitantes, visitantes.conMiles()),
            style = MaterialTheme.typography.titleSmall,
            maxLines = 1,
        )
    }
}

@Preview(widthDp = 390, heightDp = 844)
@Composable
private fun ClubScreenPreview() {
    ClubPadelTheme {
        ClubScreen(
            uiState = ClubUiState(
                cargando = false,
                dinero = 2_480L,
                zonas = zonasDeEjemplo,
                ingresosPorSegundo = 26L,
                pendiente = 140_400L,
                topeCaja = 187_200L,
                visitantes = 14,
            ),
            zonaSeleccionada = null,
            snackbarHostState = remember { SnackbarHostState() },
            onZonaClick = {},
            onCerrarPanel = {},
            onRecogerClick = {},
            onMejorarClick = {},
            onVolverAInicio = {},
            onVerDetalle = {},
            onReintentarClick = {},
        )
    }
}
