package es.ucam.clubpadel.ui.club

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Face
import androidx.compose.material.icons.filled.Person
import androidx.compose.material3.Card
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import es.ucam.clubpadel.R
import es.ucam.clubpadel.ui.components.comoMonedas
import es.ucam.clubpadel.ui.theme.ClubPadelTheme

/** Cabecera de Inicio: nombre del club, dinero e ingresos por segundo (HU-07). */
@Composable
fun ResumenClub(
    nombreClub: String,
    dinero: Long,
    ingresosPorSegundo: Long,
    modifier: Modifier = Modifier,
) {
    Column(modifier = modifier.fillMaxWidth(), verticalArrangement = Arrangement.spacedBy(4.dp)) {
        Text(
            text = nombreClub,
            style = MaterialTheme.typography.headlineMedium,
            color = MaterialTheme.colorScheme.primary,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
        )
        Text(
            text = stringResource(R.string.inicio_dinero, dinero.comoMonedas()),
            style = MaterialTheme.typography.displaySmall,
        )
        Text(
            text = stringResource(R.string.inicio_ingresos, ingresosPorSegundo.comoMonedas()),
            style = MaterialTheme.typography.titleMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
    }
}

/** Jugadores en pista y visitantes: números de ambientación que salen de los niveles. */
@Composable
fun DatosDelClub(
    jugadoresEnPista: Int,
    visitantes: Int,
    modifier: Modifier = Modifier,
) {
    Row(modifier = modifier, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
        DatoChip(icono = Icons.Filled.Person, texto = stringResource(R.string.inicio_jugadores, jugadoresEnPista))
        DatoChip(icono = Icons.Filled.Face, texto = stringResource(R.string.inicio_visitantes, visitantes))
    }
}

/** Una etiqueta informativa con icono. No se puede pulsar, así que no es un `Chip` de Material. */
@Composable
private fun DatoChip(
    icono: ImageVector,
    texto: String,
    modifier: Modifier = Modifier,
) {
    Surface(
        modifier = modifier,
        shape = MaterialTheme.shapes.small,
        color = MaterialTheme.colorScheme.surfaceVariant,
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            Icon(icono, contentDescription = null, modifier = Modifier.size(18.dp))
            Text(text = texto, style = MaterialTheme.typography.labelLarge)
        }
    }
}

/**
 * Las 5 zonas en una fila con scroll horizontal (`LazyRow`, requisito del enunciado).
 * `key = { it.id }` ayuda a Compose a saber qué tarjeta es cuál si la lista cambia.
 */
@Composable
fun FilaDeZonas(
    zonas: List<ZonaUi>,
    onZonaClick: (zonaId: String) -> Unit,
    modifier: Modifier = Modifier,
) {
    LazyRow(
        modifier = modifier.fillMaxWidth(),
        contentPadding = PaddingValues(horizontal = 16.dp),
        horizontalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        items(zonas, key = { it.id }) { zona ->
            ZonaCard(zona = zona, onClick = { onZonaClick(zona.id) })
        }
    }
}

/** Tarjeta de una zona: icono, nombre, nivel e ingresos. Al tocarla se abre su detalle. */
@Composable
fun ZonaCard(
    zona: ZonaUi,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val nombre = stringResource(nombreDeZona(zona.id))
    val descripcion = stringResource(R.string.zona_descripcion_accesible, nombre, zona.nivel)
    Card(
        onClick = onClick,
        // TalkBack lee "Pistas, nivel 3" en lugar de los textos sueltos.
        modifier = modifier
            .width(136.dp)
            .semantics { contentDescription = descripcion },
    ) {
        Column(
            modifier = Modifier.padding(12.dp),
            verticalArrangement = Arrangement.spacedBy(4.dp),
        ) {
            Icon(
                painter = painterResource(iconoDeZona(zona.id)),
                contentDescription = null,
                tint = MaterialTheme.colorScheme.primary,
                modifier = Modifier.size(32.dp),
            )
            Text(text = nombre, style = MaterialTheme.typography.titleMedium, maxLines = 1)
            Text(
                text = stringResource(R.string.zona_nivel, zona.nivel),
                style = MaterialTheme.typography.bodyMedium,
            )
            Text(
                text = stringResource(R.string.zona_ingresos, zona.ingresosPorSegundo.comoMonedas()),
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }
    }
}

@Preview(showBackground = true)
@Composable
private fun ComponentesInicioPreview() {
    ClubPadelTheme {
        Column(verticalArrangement = Arrangement.spacedBy(16.dp), modifier = Modifier.padding(vertical = 16.dp)) {
            ResumenClub(
                nombreClub = "Club Ana",
                dinero = 12_345L,
                ingresosPorSegundo = 11L,
                modifier = Modifier.padding(horizontal = 16.dp),
            )
            DatosDelClub(jugadoresEnPista = 4, visitantes = 6, modifier = Modifier.padding(horizontal = 16.dp))
            FilaDeZonas(zonas = zonasDeEjemplo, onZonaClick = {})
        }
    }
}

/** Zonas para las vistas previas. */
internal val zonasDeEjemplo = listOf(
    ZonaUi("pistas", 3, 15L, 20L, 304L, true),
    ZonaUi("cafeteria", 1, 2L, 4L, 92L, true),
    ZonaUi("tienda", 1, 1L, 2L, 57L, true),
    ZonaUi("academia", 1, 3L, 6L, 172L, false),
    ZonaUi("recepcion", 2, 0L, 0L, 132L, false),
)
