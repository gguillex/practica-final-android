package es.ucam.clubpadel.ui.ranking

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import es.ucam.clubpadel.R
import es.ucam.clubpadel.data.model.PuestoRanking
import es.ucam.clubpadel.ui.components.BarraSuperior
import es.ucam.clubpadel.ui.components.ContenidoSegunEstado
import es.ucam.clubpadel.ui.components.IconoMoneda
import es.ucam.clubpadel.ui.components.comoMonedas
import es.ucam.clubpadel.ui.theme.ClubPadelTheme

/** Ranking global (HU-23): recoge el estado de su ViewModel. */
@Composable
fun RankingRoute(
    onVolver: () -> Unit,
    modifier: Modifier = Modifier,
    viewModel: RankingViewModel = hiltViewModel(),
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    RankingScreen(
        uiState = uiState,
        onReintentarClick = viewModel::reintentar,
        onVolverClick = onVolver,
        modifier = modifier,
    )
}

/**
 * Ranking sin estado: rueda de carga, error con Reintentar (también sin conexión y sin nada
 * guardado), un mensaje si aún no hay clubes o la lista de los primeros.
 */
@Composable
fun RankingScreen(
    uiState: RankingUiState,
    onReintentarClick: () -> Unit,
    onVolverClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Column(modifier = modifier.fillMaxSize(), horizontalAlignment = Alignment.CenterHorizontally) {
        BarraSuperior(titulo = stringResource(R.string.ranking_titulo), onVolverClick = onVolverClick)
        ContenidoSegunEstado(cargando = uiState.cargando, error = uiState.error, onReintentar = onReintentarClick) {
            if (uiState.vacio) RankingVacio() else ListaRanking(uiState)
        }
    }
}

@Composable
private fun RankingVacio(modifier: Modifier = Modifier) {
    Box(modifier = modifier.fillMaxSize().padding(24.dp), contentAlignment = Alignment.Center) {
        Text(
            text = stringResource(R.string.ranking_vacio),
            style = MaterialTheme.typography.bodyLarge,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            textAlign = TextAlign.Center,
        )
    }
}

@Composable
private fun ListaRanking(uiState: RankingUiState, modifier: Modifier = Modifier) {
    LazyColumn(
        modifier = modifier.fillMaxSize(),
        contentPadding = PaddingValues(start = 20.dp, end = 20.dp, bottom = 20.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        item(key = CLAVE_EXPLICACION) {
            Text(
                text = stringResource(if (uiState.faltaElPropio) R.string.ranking_falta_el_propio else R.string.ranking_explicacion),
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = ANCHO.padding(bottom = 4.dp),
            )
        }
        itemsIndexed(uiState.puestos, key = { _, puesto -> puesto.id }) { indice, puesto ->
            FilaPuesto(posicion = indice + 1, puesto = puesto, modifier = ANCHO)
        }
    }
}

/**
 * Un club del ranking. El propio se distingue por el fondo, el borde **y** el texto "Tu club":
 * nunca solo por el color. TalkBack lee la fila entera de una vez.
 */
@Composable
private fun FilaPuesto(posicion: Int, puesto: PuestoRanking, modifier: Modifier = Modifier) {
    val colores = MaterialTheme.colorScheme
    val descripcion = stringResource(
        if (puesto.esPropio) R.string.ranking_descripcion_propio else R.string.ranking_descripcion,
        posicion,
        puesto.nombreClub,
        puesto.totalGanado.comoMonedas(),
    )
    Surface(
        modifier = modifier
            .fillMaxWidth()
            .clearAndSetSemantics { contentDescription = descripcion },
        shape = RoundedCornerShape(16.dp),
        color = if (puesto.esPropio) colores.primaryContainer else colores.surfaceContainerLowest,
        contentColor = if (puesto.esPropio) colores.onPrimaryContainer else colores.onSurface,
        border = BorderStroke(if (puesto.esPropio) 2.dp else 1.dp, if (puesto.esPropio) colores.primary else colores.outlineVariant),
    ) {
        Row(
            modifier = Modifier
                .heightIn(min = 56.dp)
                .padding(horizontal = 12.dp, vertical = 8.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            NumeroPuesto(posicion)
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = puesto.nombreClub,
                    style = MaterialTheme.typography.titleMedium,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis,
                )
                if (puesto.esPropio) {
                    Text(text = stringResource(R.string.ranking_tu_club), style = MaterialTheme.typography.bodySmall)
                }
            }
            IconoMoneda()
            Text(text = puesto.totalGanado.comoMonedas(), style = MaterialTheme.typography.titleMedium)
        }
    }
}

/** El número del puesto en un círculo: oro para los tres primeros. El tamaño mínimo crece con el texto grande. */
@Composable
private fun NumeroPuesto(posicion: Int, modifier: Modifier = Modifier) {
    val colores = MaterialTheme.colorScheme
    val enPodio = posicion <= PUESTOS_DEL_PODIO
    Box(
        modifier = modifier
            .widthIn(min = 36.dp)
            .heightIn(min = 36.dp)
            .background(if (enPodio) colores.tertiaryContainer else colores.surfaceVariant, CircleShape)
            .padding(horizontal = 8.dp),
        contentAlignment = Alignment.Center,
    ) {
        Text(
            text = posicion.toString(),
            style = MaterialTheme.typography.titleMedium,
            color = if (enPodio) colores.onTertiaryContainer else colores.onSurfaceVariant,
        )
    }
}

// En tablet las filas no se estiran más de 600 dp, como en Estadísticas.
private val ANCHO = Modifier.widthIn(max = 600.dp).fillMaxWidth()
private const val CLAVE_EXPLICACION = "explicacion"
private const val PUESTOS_DEL_PODIO = 3

private val puestosDeEjemplo = listOf(
    PuestoRanking("a", "Pádel Norte", 1_204_500L),
    PuestoRanking("b", "Club Los Pinos", 862_140L, esPropio = true),
    PuestoRanking("c", "Smash Murcia", 640_000L),
    PuestoRanking("d", "La Red", 12_300L),
)

@Preview(showBackground = true, backgroundColor = 0xFFF3F6F9, widthDp = 390, heightDp = 500)
@Composable
private fun RankingScreenPreview() {
    ClubPadelTheme(oscuro = false) {
        RankingScreen(RankingUiState(cargando = false, puestos = puestosDeEjemplo), onReintentarClick = {}, onVolverClick = {})
    }
}

@Preview(showBackground = true, backgroundColor = 0xFF0F2A44, widthDp = 390, heightDp = 500)
@Composable
private fun RankingOscuroPreview() {
    ClubPadelTheme(oscuro = true) {
        RankingScreen(RankingUiState(cargando = false, puestos = puestosDeEjemplo), onReintentarClick = {}, onVolverClick = {})
    }
}

@Preview(showBackground = true, widthDp = 390, heightDp = 300)
@Composable
private fun RankingVacioPreview() {
    ClubPadelTheme(oscuro = false) {
        RankingScreen(RankingUiState(cargando = false), onReintentarClick = {}, onVolverClick = {})
    }
}
