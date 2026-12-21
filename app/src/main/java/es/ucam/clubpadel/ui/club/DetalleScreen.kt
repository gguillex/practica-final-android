package es.ucam.clubpadel.ui.club

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowLeft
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
 * Detalle sin estado (boceto 05): la flecha de volver con el nombre de la zona y, debajo,
 * [DetalleZona]. Mientras carga muestra una rueda y, si falla, el error con Reintentar (HU-09).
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
        Column(modifier = Modifier.fillMaxSize(), horizontalAlignment = Alignment.CenterHorizontally) {
            BarraSuperior(titulo = stringResource(nombreDeZona(zonaId)), onVolverClick = onVolverClick)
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
                    DetalleZona(
                        zona = zona,
                        dinero = uiState.dinero,
                        mejorando = uiState.zonaMejorando == zonaId,
                        onMejorarClick = onMejorarClick,
                        modifier = Modifier
                            .widthIn(max = 600.dp)
                            .fillMaxSize()
                            .padding(horizontal = 20.dp),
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
            .padding(start = 8.dp, end = 20.dp, top = 8.dp, bottom = 8.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        IconButton(onClick = onVolverClick) {
            Icon(Icons.AutoMirrored.Filled.KeyboardArrowLeft, contentDescription = stringResource(R.string.detalle_volver))
        }
        Text(text = titulo, style = MaterialTheme.typography.headlineLarge, modifier = Modifier.semantics { heading() })
    }
}

@Preview(showBackground = true, backgroundColor = 0xFFF3F6F9, widthDp = 390, heightDp = 844)
@Composable
private fun DetalleScreenPreview() {
    ClubPadelTheme(oscuro = false) {
        DetalleScreen(
            uiState = estadoDeEjemplo,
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
            uiState = estadoDeEjemplo.copy(
                dinero = 50L,
                zonas = zonasDeEjemplo.map { it.copy(sePuedeMejorar = false, faltanParaMejorar = 148L) },
            ),
            zonaId = "academia",
            snackbarHostState = remember { SnackbarHostState() },
            onMejorarClick = {},
            onReintentarClick = {},
            onVolverClick = {},
        )
    }
}
