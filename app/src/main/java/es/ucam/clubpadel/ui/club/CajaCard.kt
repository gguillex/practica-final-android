package es.ucam.clubpadel.ui.club

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.LiveRegionMode
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.liveRegion
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import es.ucam.clubpadel.R
import es.ucam.clubpadel.ui.club.efectos.PalpitoCajaLlena
import es.ucam.clubpadel.ui.components.BarraProgreso
import es.ucam.clubpadel.ui.components.BotonLima
import es.ucam.clubpadel.ui.components.IconoMoneda
import es.ucam.clubpadel.ui.components.TarjetaClub
import es.ucam.clubpadel.ui.components.comoMonedas
import es.ucam.clubpadel.ui.components.tiempoRestante
import es.ucam.clubpadel.ui.theme.ClubPadelTheme
import es.ucam.clubpadel.ui.theme.OroBorde

/**
 * Tarjeta "Caja pendiente": lo acumulado desde la última recogida, cuándo se llena, la barra
 * hasta el tope (HU-04) y el botón Recoger (HU-05). El ViewModel la recalcula cada segundo.
 *
 * @param botonAlLado en tablet el botón va a la derecha de la cifra (boceto 08); en móvil, debajo.
 */
@Composable
fun CajaCard(
    uiState: ClubUiState,
    onRecogerClick: () -> Unit,
    modifier: Modifier = Modifier,
    botonAlLado: Boolean = false,
) {
    TarjetaClub(modifier = modifier, relleno = PaddingValues(horizontal = 16.dp, vertical = 14.dp)) {
        // FlowRow: con el texto grande, "Se llena en…" baja a otra línea en vez de partir palabras.
        FlowRow(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            itemVerticalAlignment = Alignment.CenterVertically,
        ) {
            Text(
                text = stringResource(R.string.caja_pendiente),
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
            Text(
                text = if (uiState.cajaLlena) {
                    stringResource(R.string.caja_llena_corto)
                } else {
                    stringResource(R.string.caja_se_llena_en, tiempoRestante(uiState.segundosHastaLlenar))
                },
                style = MaterialTheme.typography.titleSmall,
                color = if (uiState.cajaLlena) OroBorde else MaterialTheme.colorScheme.primary,
                // Cuando se llena, TalkBack lo anuncia sin que el jugador tenga que buscarlo.
                modifier = Modifier.semantics { liveRegion = LiveRegionMode.Polite },
            )
        }
        val botonRecoger: @Composable (Modifier) -> Unit = { modificador ->
            // Bloque 6: palpita mientras la caja está llena.
            PalpitoCajaLlena(llena = uiState.cajaLlena, modifier = modificador) {
                BotonLima(
                    texto = if (botonAlLado) {
                        stringResource(R.string.caja_recoger)
                    } else {
                        stringResource(R.string.caja_recoger_cantidad, uiState.pendiente.comoMonedas())
                    },
                    onClick = onRecogerClick,
                    enabled = uiState.sePuedeRecoger,
                    cargando = uiState.recogiendo,
                    conMoneda = !botonAlLado,
                )
            }
        }
        Row(
            modifier = Modifier.padding(top = 2.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            IconoMoneda(tamano = 28.dp)
            Text(
                text = uiState.pendiente.comoMonedas(),
                style = MaterialTheme.typography.displaySmall,
                maxLines = 1,
                modifier = Modifier.weight(1f),
            )
            if (botonAlLado) botonRecoger(Modifier)
        }
        val descripcionBarra = stringResource(
            R.string.caja_descripcion_barra,
            uiState.pendiente.comoMonedas(),
            uiState.topeCaja.comoMonedas(),
        )
        BarraProgreso(
            progreso = uiState.progresoCaja,
            altura = 10.dp,
            modifier = Modifier
                .padding(top = 8.dp)
                .semantics { contentDescription = descripcionBarra },
        )
        Text(
            text = stringResource(R.string.caja_porcentaje_tope, (uiState.progresoCaja * 100).toInt(), uiState.horasTope.comoMonedas()),
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            modifier = Modifier.padding(top = 6.dp),
        )
        if (!botonAlLado) {
            botonRecoger(
                Modifier
                    .padding(top = 12.dp)
                    .fillMaxWidth(),
            )
        }
    }
}

@Preview(showBackground = true, backgroundColor = 0xFFF3F6F9)
@Composable
private fun CajaCardPreview() {
    ClubPadelTheme(oscuro = false) {
        Column(modifier = Modifier.padding(20.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
            val estado = ClubUiState(
                cargando = false,
                pendiente = 140_400L,
                topeCaja = 187_200L,
                horasTope = 2L,
                segundosHastaLlenar = 1_800L,
            )
            CajaCard(uiState = estado, onRecogerClick = {})
            CajaCard(uiState = estado.copy(pendiente = 187_200L, segundosHastaLlenar = 0L), onRecogerClick = {}, botonAlLado = true)
        }
    }
}
