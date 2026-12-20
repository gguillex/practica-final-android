package es.ucam.clubpadel.ui.club

import androidx.annotation.StringRes
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import es.ucam.clubpadel.R
import es.ucam.clubpadel.ui.components.ContenidoSegunEstado
import es.ucam.clubpadel.ui.components.EfectoErrorEnSnackbar
import es.ucam.clubpadel.ui.components.comoMonedas
import es.ucam.clubpadel.ui.theme.ClubPadelTheme

/**
 * Detalle de una zona (HU-08): recibe el `zonaId` de la ruta y la busca en el estado del
 * [ClubViewModel] compartido, que ya tiene todas las zonas. No vuelve a leer Firestore.
 */
@Composable
fun DetalleRoute(
    viewModel: ClubViewModel,
    zonaId: String,
    onVolver: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val snackbarHostState = remember { SnackbarHostState() }

    // Si mejorar falla, se avisa con un Snackbar (HU-09).
    EfectoErrorEnSnackbar(
        error = uiState.errorOperacion,
        snackbarHostState = snackbarHostState,
        onErrorMostrado = viewModel::errorMostrado,
    )

    DetalleScreen(
        uiState = uiState,
        zonaId = zonaId,
        snackbarHostState = snackbarHostState,
        onMejorarClick = { viewModel.mejorarZona(zonaId) },
        onReintentarClick = viewModel::reintentar,
        onVolverClick = onVolver,
        modifier = modifier,
    )
}

/**
 * Detalle sin estado: busca la zona [zonaId] en [uiState] y la pinta. Mientras carga muestra
 * una rueda y, si falla, el error con Reintentar (HU-09).
 */
@Composable
fun DetalleScreen(
    uiState: ClubUiState,
    zonaId: String,
    snackbarHostState: SnackbarHostState,
    onMejorarClick: () -> Unit,
    onReintentarClick: () -> Unit,
    onVolverClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Box(modifier = modifier.fillMaxSize()) {
        Column(modifier = Modifier.fillMaxSize()) {
            BarraSuperior(
                titulo = stringResource(nombreDeZona(zonaId)),
                onVolverClick = onVolverClick,
            )
            ContenidoSegunEstado(
                cargando = uiState.cargando,
                error = uiState.error,
                onReintentar = onReintentarClick,
            ) {
                val zona = uiState.zona(zonaId)
                if (zona == null) {
                    // Un zonaId que no existe no se arregla reintentando: solo se explica.
                    Text(
                        text = stringResource(R.string.error_zona_no_encontrada),
                        color = MaterialTheme.colorScheme.error,
                        modifier = Modifier.padding(24.dp),
                    )
                } else {
                    ContenidoDetalle(
                        zona = zona,
                        dinero = uiState.dinero,
                        mejorando = uiState.zonaMejorando == zonaId,
                        onMejorarClick = onMejorarClick,
                    )
                }
            }
        }
        SnackbarHost(snackbarHostState, modifier = Modifier.align(Alignment.BottomCenter))
    }
}

/**
 * Fila con el botón de volver y el título. No es un `TopAppBar` de Material porque sigue
 * marcado como experimental y aquí basta con esto.
 */
@Composable
private fun BarraSuperior(
    titulo: String,
    onVolverClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Row(
        modifier = modifier
            .fillMaxWidth()
            .padding(horizontal = 4.dp, vertical = 8.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        IconButton(onClick = onVolverClick) {
            Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = stringResource(R.string.detalle_volver))
        }
        Text(text = titulo, style = MaterialTheme.typography.titleLarge)
    }
}

@Composable
private fun ContenidoDetalle(
    zona: ZonaUi,
    dinero: Long,
    mejorando: Boolean,
    onMejorarClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Column(
        modifier = modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 16.dp, vertical = 8.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        Icon(
            painter = painterResource(iconoDeZona(zona.id)),
            contentDescription = null,
            tint = MaterialTheme.colorScheme.primary,
            modifier = Modifier.size(64.dp),
        )
        Text(
            text = stringResource(R.string.zona_nivel, zona.nivel),
            style = MaterialTheme.typography.headlineMedium,
        )
        Text(
            text = stringResource(descripcionDeZona(zona.id)),
            style = MaterialTheme.typography.bodyLarge,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            textAlign = TextAlign.Center,
        )
        Card(modifier = Modifier.widthIn(max = 480.dp).fillMaxWidth()) {
            Column(
                modifier = Modifier.padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                if (zona.horasDeCaja > 0) {
                    FilaDato(R.string.detalle_tope_ahora, stringResource(R.string.detalle_horas, zona.horasDeCaja))
                    FilaDato(
                        R.string.detalle_tope_mejorada,
                        stringResource(R.string.detalle_horas, zona.horasDeCajaSiguienteNivel),
                    )
                } else {
                    FilaDato(
                        R.string.detalle_ingresos_ahora,
                        stringResource(R.string.zona_ingresos, zona.ingresosPorSegundo.comoMonedas()),
                    )
                    FilaDato(
                        R.string.detalle_ingresos_mejorada,
                        stringResource(R.string.zona_ingresos, zona.ingresosSiguienteNivel.comoMonedas()),
                    )
                }
                HorizontalDivider()
                FilaDato(R.string.detalle_coste, stringResource(R.string.caja_cantidad, zona.costeMejora.comoMonedas()))
                FilaDato(R.string.detalle_tu_dinero, stringResource(R.string.caja_cantidad, dinero.comoMonedas()))
            }
        }
        BotonMejorar(zona = zona, mejorando = mejorando, onClick = onMejorarClick)
        Text(
            text = if (zona.sePuedeMejorar) {
                stringResource(R.string.detalle_aviso_caja)
            } else {
                stringResource(R.string.detalle_faltan, zona.faltanParaMejorar.comoMonedas())
            },
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
    }
}

@Composable
private fun FilaDato(
    @StringRes etiqueta: Int,
    valor: String,
    modifier: Modifier = Modifier,
) {
    Row(modifier = modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
        Text(text = stringResource(etiqueta), style = MaterialTheme.typography.bodyLarge)
        Text(text = valor, style = MaterialTheme.typography.titleMedium)
    }
}

/** Botón Mejorar (HU-06): desactivado sin saldo o mientras se mejora. */
@Composable
private fun BotonMejorar(
    zona: ZonaUi,
    mejorando: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Button(
        onClick = onClick,
        enabled = zona.sePuedeMejorar && !mejorando,
        modifier = modifier
            .widthIn(max = 480.dp)
            .fillMaxWidth()
            .heightIn(min = 48.dp),
    ) {
        if (mejorando) {
            val descripcion = stringResource(R.string.cargando)
            CircularProgressIndicator(
                modifier = Modifier
                    .size(24.dp)
                    .semantics { contentDescription = descripcion },
                strokeWidth = 2.dp,
            )
        } else {
            Text(stringResource(R.string.detalle_mejorar, zona.nivel + 1))
        }
    }
}

@Preview(showBackground = true)
@Composable
private fun DetalleScreenPreview() {
    ClubPadelTheme {
        DetalleScreen(
            uiState = ClubUiState(cargando = false, dinero = 500L, zonas = zonasDeEjemplo),
            zonaId = "pistas",
            snackbarHostState = remember { SnackbarHostState() },
            onMejorarClick = {},
            onReintentarClick = {},
            onVolverClick = {},
        )
    }
}

@Preview(showBackground = true)
@Composable
private fun DetalleScreenSinSaldoPreview() {
    ClubPadelTheme(oscuro = true) {
        DetalleScreen(
            uiState = ClubUiState(
                cargando = false,
                dinero = 50L,
                zonas = zonasDeEjemplo.map { it.copy(sePuedeMejorar = false, faltanParaMejorar = 82L) },
            ),
            zonaId = "academia",
            snackbarHostState = remember { SnackbarHostState() },
            onMejorarClick = {},
            onReintentarClick = {},
            onVolverClick = {},
        )
    }
}
