package es.ucam.clubpadel.ui.components

import androidx.annotation.StringRes
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import es.ucam.clubpadel.R
import es.ucam.clubpadel.ui.theme.ClubPadelTheme

/** Un botón de una pantalla provisional: su texto y lo que hace al pulsarlo. */
data class AccionProvisional(
    @param:StringRes val texto: Int,
    val alPulsar: () -> Unit,
)

/**
 * Pantalla de relleno mientras no exista la de verdad (TT-07).
 *
 * Muestra el nombre de la pantalla, la historia que la implementará y botones para
 * navegar a las siguientes. Cada historia sustituye su pantalla provisional por la real
 * y, cuando no quede ninguna, se borra este archivo.
 */
@Composable
fun PantallaProvisional(
    titulo: String,
    descripcion: String,
    modifier: Modifier = Modifier,
    acciones: List<AccionProvisional> = emptyList(),
) {
    Column(
        modifier = modifier
            .fillMaxSize()
            .padding(24.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp, Alignment.CenterVertically),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        Text(
            text = titulo,
            style = MaterialTheme.typography.headlineMedium,
        )
        Text(
            text = descripcion,
            style = MaterialTheme.typography.bodyMedium,
            textAlign = TextAlign.Center,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
        acciones.forEach { accion ->
            OutlinedButton(
                onClick = accion.alPulsar,
                modifier = Modifier.fillMaxWidth(),
            ) {
                Text(text = stringResource(accion.texto))
            }
        }
    }
}

@Preview(showBackground = true)
@Composable
private fun PantallaProvisionalPreview() {
    ClubPadelTheme {
        PantallaProvisional(
            titulo = stringResource(R.string.titulo_inicio),
            descripcion = stringResource(R.string.provisional_descripcion, "HU-07"),
            acciones = listOf(AccionProvisional(R.string.provisional_volver_a_inicio) {}),
        )
    }
}
