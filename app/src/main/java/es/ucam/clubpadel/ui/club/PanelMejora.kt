package es.ucam.clubpadel.ui.club

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Close
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.IconButtonDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import es.ucam.clubpadel.R
import es.ucam.clubpadel.data.model.ReglasJuego
import es.ucam.clubpadel.ui.components.BotonLima
import es.ucam.clubpadel.ui.components.comoMonedas
import es.ucam.clubpadel.ui.theme.AsaPanel
import es.ucam.clubpadel.ui.theme.Lima
import es.ucam.clubpadel.ui.theme.Marino
import kotlinx.coroutines.launch

/**
 * Panel de mejora (HU-16): se abre al tocar una zona de la escena. Enseña lo que cambia al
 * mejorar y el botón "Mejorar por 304", que llama a la **misma** `ClubViewModel.mejorarZona()`
 * que el Detalle: la regla del saldo y la transacción están en un solo sitio.
 *
 * `ModalBottomSheet` sigue marcado como experimental en Material 3 (puede cambiar de API en
 * una versión futura): por eso el `@OptIn`. Es el componente estándar para este tipo de panel.
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PanelMejora(
    zona: ZonaUi,
    mejorando: Boolean,
    onMejorarClick: () -> Unit,
    onVerDetalleClick: () -> Unit,
    onCerrar: () -> Unit,
) {
    // skipPartiallyExpanded: el panel es pequeño, se abre entero de una vez.
    val estadoPanel = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    val alcance = rememberCoroutineScope()
    // Cerrar con animación: primero se esconde el panel y, al terminar, se avisa a la pantalla.
    val cerrarAnimado: () -> Unit = {
        alcance.launch { estadoPanel.hide() }.invokeOnCompletion { onCerrar() }
    }
    ModalBottomSheet(
        onDismissRequest = onCerrar,
        sheetState = estadoPanel,
        shape = RoundedCornerShape(topStart = 28.dp, topEnd = 28.dp),
        containerColor = MaterialTheme.colorScheme.surfaceContainerLowest,
        // Velo suave: el boceto deja ver la escena detrás del panel; un poco de oscuro indica que es modal.
        scrimColor = Marino.copy(alpha = 0.15f),
        dragHandle = {
            Box(
                modifier = Modifier
                    .padding(top = 10.dp)
                    .size(width = 40.dp, height = 4.dp)
                    .background(AsaPanel, RoundedCornerShape(2.dp)),
            )
        },
    ) {
        ContenidoPanel(
            zona = zona,
            mejorando = mejorando,
            onMejorarClick = onMejorarClick,
            onVerDetalleClick = {
                cerrarAnimado()
                onVerDetalleClick()
            },
            onCerrarClick = cerrarAnimado,
        )
    }
}

@Composable
private fun ContenidoPanel(
    zona: ZonaUi,
    mejorando: Boolean,
    onMejorarClick: () -> Unit,
    onVerDetalleClick: () -> Unit,
    onCerrarClick: () -> Unit,
) {
    Column(modifier = Modifier.padding(start = 20.dp, end = 20.dp, top = 12.dp, bottom = 12.dp)) {
        CabeceraPanel(zona = zona, onCerrarClick = onCerrarClick)
        TablaCambios(zona = zona, modifier = Modifier.padding(top = 10.dp))
        BotonLima(
            texto = stringResource(R.string.panel_mejorar_por, zona.costeMejora.comoMonedas()),
            onClick = onMejorarClick,
            enabled = zona.sePuedeMejorar,
            cargando = mejorando,
            conMoneda = true,
            alto = 52.dp,
            modifier = Modifier
                .padding(top = 10.dp)
                .fillMaxWidth(),
        )
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Text(
                text = if (zona.sePuedeMejorar) {
                    stringResource(R.string.panel_te_quedaran, zona.dineroTrasMejorar.comoMonedas())
                } else {
                    stringResource(R.string.panel_te_faltan, zona.faltanParaMejorar.comoMonedas())
                },
                style = MaterialTheme.typography.bodyMedium,
                color = if (zona.sePuedeMejorar) MaterialTheme.colorScheme.onSurfaceVariant else MaterialTheme.colorScheme.error,
                modifier = Modifier.weight(1f),
            )
            // TextButton da los 48 dp de zona táctil aunque el texto sea pequeño.
            TextButton(onClick = onVerDetalleClick) {
                Text(
                    text = stringResource(R.string.panel_ver_detalle),
                    style = MaterialTheme.typography.titleSmall.copy(textDecoration = TextDecoration.Underline),
                )
            }
        }
    }
}

/** Círculo marino con el icono lima, "Pistas", "Nivel 3 → nivel 4" y el botón de cerrar. */
@Composable
private fun CabeceraPanel(zona: ZonaUi, onCerrarClick: () -> Unit) {
    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(12.dp)) {
        Box(
            modifier = Modifier
                .size(48.dp)
                .background(Marino, CircleShape),
            contentAlignment = Alignment.Center,
        ) {
            Icon(painterResource(iconoDeZona(zona.id)), contentDescription = null, tint = Lima, modifier = Modifier.size(26.dp))
        }
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = stringResource(nombreDeZona(zona.id)),
                style = MaterialTheme.typography.headlineMedium.copy(fontSize = 26.sp),
                modifier = Modifier.semantics { heading() },
            )
            Text(
                text = stringResource(R.string.panel_subtitulo, zona.nivel, zona.nivel + 1),
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }
        IconButton(
            onClick = onCerrarClick,
            colors = IconButtonDefaults.iconButtonColors(containerColor = MaterialTheme.colorScheme.background),
            modifier = Modifier.size(48.dp),
        ) {
            Icon(Icons.Filled.Close, contentDescription = stringResource(R.string.panel_cerrar))
        }
    }
}

/**
 * Tabla gris de lo que cambia al mejorar, con el valor nuevo en azul: ingresos y, según la zona,
 * las pistas construidas (pistas) o las horas de caja (recepción, que no genera ingresos).
 */
@Composable
private fun TablaCambios(zona: ZonaUi, modifier: Modifier = Modifier) {
    val filas = buildList {
        if (zona.id != ReglasJuego.RECEPCION) {
            add(
                stringResource(R.string.panel_ingresos) to cambio(
                    stringResource(R.string.ingresos_con_signo, zona.ingresosPorSegundo.comoMonedas()),
                    stringResource(R.string.ingresos_con_signo, zona.ingresosSiguienteNivel.comoMonedas()),
                ),
            )
        }
        if (zona.id == ReglasJuego.PISTAS) {
            add(
                stringResource(R.string.panel_pistas_construidas) to cambio(
                    stringResource(R.string.panel_pistas_valor, zona.pistasConstruidas, ReglasJuego.PISTAS_MAXIMAS),
                    stringResource(R.string.panel_pistas_valor, zona.pistasSiguienteNivel, ReglasJuego.PISTAS_MAXIMAS),
                ),
            )
        }
        if (zona.id == ReglasJuego.RECEPCION) {
            add(
                stringResource(R.string.panel_tope_caja) to cambio(
                    stringResource(R.string.tiempo_horas, zona.horasDeCaja.comoMonedas()),
                    stringResource(R.string.tiempo_horas, zona.horasDeCajaSiguienteNivel.comoMonedas()),
                ),
            )
        }
    }
    Surface(
        modifier = modifier.fillMaxWidth(),
        shape = RoundedCornerShape(16.dp),
        color = MaterialTheme.colorScheme.background,
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
    ) {
        Column {
            filas.forEachIndexed { indice, (etiqueta, valor) ->
                if (indice > 0) HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .heightIn(min = 38.dp)
                        .padding(horizontal = 14.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Text(
                        text = etiqueta,
                        style = MaterialTheme.typography.bodyLarge,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.weight(1f),
                    )
                    Text(text = valor, style = MaterialTheme.typography.titleMedium)
                }
            }
        }
    }
}

/** "+15 /s → +20 /s" con el valor nuevo en el color principal (azul). */
@Composable
private fun cambio(ahora: String, despues: String): AnnotatedString {
    val azul = MaterialTheme.colorScheme.primary
    return buildAnnotatedString {
        append(ahora)
        append(" → ")
        withStyle(SpanStyle(color = azul)) { append(despues) }
    }
}
