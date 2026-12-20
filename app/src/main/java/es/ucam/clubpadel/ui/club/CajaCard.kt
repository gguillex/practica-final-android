package es.ucam.clubpadel.ui.club

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import es.ucam.clubpadel.R
import es.ucam.clubpadel.ui.components.comoMonedas
import es.ucam.clubpadel.ui.theme.ClubPadelTheme

/**
 * Tarjeta de la caja (HU-04): lo que se ha acumulado desde la última recogida, el tope
 * y una barra que se llena. El número lo recalcula el ViewModel una vez por segundo.
 */
@Composable
fun CajaCard(
    pendiente: Long,
    topeCaja: Long,
    progreso: Float,
    cajaLlena: Boolean,
    modifier: Modifier = Modifier,
) {
    Card(
        modifier = modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(
            containerColor = if (cajaLlena) {
                MaterialTheme.colorScheme.tertiaryContainer
            } else {
                MaterialTheme.colorScheme.secondaryContainer
            },
        ),
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            Text(
                text = stringResource(R.string.caja_titulo),
                style = MaterialTheme.typography.titleMedium,
            )
            Text(
                text = stringResource(R.string.caja_cantidad, pendiente.comoMonedas()),
                style = MaterialTheme.typography.headlineMedium,
            )
            val descripcionBarra = stringResource(
                R.string.caja_descripcion_barra,
                pendiente.comoMonedas(),
                topeCaja.comoMonedas(),
            )
            LinearProgressIndicator(
                progress = { progreso },
                modifier = Modifier
                    .fillMaxWidth()
                    .semantics { contentDescription = descripcionBarra },
            )
            Text(
                text = if (cajaLlena) {
                    stringResource(R.string.caja_llena)
                } else {
                    stringResource(R.string.caja_tope, topeCaja.comoMonedas())
                },
                style = MaterialTheme.typography.bodyMedium,
            )
        }
    }
}

@Preview(showBackground = true)
@Composable
private fun CajaCardPreview() {
    ClubPadelTheme {
        CajaCard(pendiente = 39_600L, topeCaja = 79_200L, progreso = 0.5f, cajaLlena = false)
    }
}

@Preview(showBackground = true)
@Composable
private fun CajaCardLlenaPreview() {
    ClubPadelTheme(oscuro = true) {
        CajaCard(pendiente = 79_200L, topeCaja = 79_200L, progreso = 1f, cajaLlena = true)
    }
}
