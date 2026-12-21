package es.ucam.clubpadel.ui.club

import androidx.annotation.StringRes
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import es.ucam.clubpadel.R
import es.ucam.clubpadel.data.model.ReglasJuego
import es.ucam.clubpadel.ui.components.BarraProgreso
import es.ucam.clubpadel.ui.components.BotonLima
import es.ucam.clubpadel.ui.components.IconoMoneda
import es.ucam.clubpadel.ui.components.TarjetaClub
import es.ucam.clubpadel.ui.components.comoMonedas
import es.ucam.clubpadel.ui.theme.ClubPadelTheme
import es.ucam.clubpadel.ui.theme.Lima
import es.ucam.clubpadel.ui.theme.Marino
import es.ucam.clubpadel.ui.theme.TextoCabeceraSuave

/**
 * El detalle de una zona (HU-08, boceto 05): cabecera marino con el nivel, los datos de la
 * mejora, lo que aporta a los ingresos y el botón "Mejorar por 304" abajo.
 *
 * Lo usan la pantalla Detalle en el móvil y el panel derecho de Inicio en tablet (HU-18), así
 * que las dos versiones se ven y se comportan igual.
 *
 * @param conNombre pone el nombre en la cabecera ("Pistas · Nivel 3"). En el móvil no hace
 * falta porque el nombre ya es el título de la pantalla.
 */
@Composable
fun DetalleZona(
    zona: ZonaUi,
    dinero: Long,
    mejorando: Boolean,
    onMejorarClick: () -> Unit,
    modifier: Modifier = Modifier,
    conNombre: Boolean = false,
) {
    Column(modifier = modifier) {
        Column(
            modifier = Modifier
                .weight(1f)
                .verticalScroll(rememberScrollState()),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            CabeceraDetalle(zona = zona, conNombre = conNombre)
            TarjetaDatosMejora(zona = zona, dinero = dinero)
            if (zona.id != ReglasJuego.RECEPCION) TarjetaAportacion(zona = zona)
        }
        BotonLima(
            texto = stringResource(R.string.panel_mejorar_por, zona.costeMejora.comoMonedas()),
            onClick = onMejorarClick,
            enabled = zona.sePuedeMejorar,
            cargando = mejorando,
            conMoneda = true,
            alto = 52.dp,
            modifier = Modifier
                .padding(top = 12.dp)
                .fillMaxWidth(),
        )
        Text(
            text = if (zona.sePuedeMejorar) {
                stringResource(R.string.panel_te_quedaran, zona.dineroTrasMejorar.comoMonedas())
            } else {
                stringResource(R.string.panel_te_faltan, zona.faltanParaMejorar.comoMonedas())
            },
            style = MaterialTheme.typography.bodyMedium,
            color = if (zona.sePuedeMejorar) MaterialTheme.colorScheme.onSurfaceVariant else MaterialTheme.colorScheme.error,
            textAlign = TextAlign.Center,
            modifier = Modifier
                .fillMaxWidth()
                .padding(vertical = 10.dp),
        )
    }
}

/** Tarjeta marino: icono lima en un círculo, "Nivel 3" en grande y qué hace la zona. */
@Composable
private fun CabeceraDetalle(zona: ZonaUi, conNombre: Boolean) {
    val nombre = stringResource(nombreDeZona(zona.id))
    Surface(shape = RoundedCornerShape(28.dp), color = Marino, modifier = Modifier.fillMaxWidth()) {
        Row(
            modifier = Modifier.padding(20.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(16.dp),
        ) {
            Box(
                modifier = Modifier
                    .size(72.dp)
                    .background(Color.White.copy(alpha = 0.1f), CircleShape),
                contentAlignment = Alignment.Center,
            ) {
                Icon(painterResource(iconoDeZona(zona.id)), contentDescription = null, tint = Lima, modifier = Modifier.size(40.dp))
            }
            Column {
                Text(
                    text = if (conNombre) {
                        stringResource(R.string.detalle_nombre_nivel, nombre, zona.nivel)
                    } else {
                        stringResource(R.string.zona_nivel, zona.nivel)
                    },
                    style = MaterialTheme.typography.displaySmall.copy(fontSize = 44.sp, lineHeight = 48.sp),
                    color = Color.White,
                )
                Text(
                    text = stringResource(descripcionDeZona(zona.id)),
                    style = MaterialTheme.typography.bodyLarge,
                    color = TextoCabeceraSuave,
                )
            }
        }
    }
}

/**
 * Ingresos ahora y tras mejorar (en recepción, horas de caja), el coste y el saldo.
 * El valor tras mejorar va en azul, como en el boceto.
 */
@Composable
private fun TarjetaDatosMejora(zona: ZonaUi, dinero: Long) {
    val esRecepcion = zona.id == ReglasJuego.RECEPCION
    TarjetaClub(relleno = PaddingValues(0.dp)) {
        if (esRecepcion) {
            FilaDetalle(R.string.detalle_tope_caja, stringResource(R.string.tiempo_horas, zona.horasDeCaja.comoMonedas()))
        } else {
            FilaDetalle(R.string.detalle_ingresos_actuales, stringResource(R.string.monedas_por_segundo, zona.ingresosPorSegundo.comoMonedas()))
        }
        HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
        FilaDetalle(
            etiqueta = R.string.detalle_con_mejora,
            argumentoEtiqueta = zona.nivel + 1,
            valor = if (esRecepcion) {
                stringResource(R.string.tiempo_horas, zona.horasDeCajaSiguienteNivel.comoMonedas())
            } else {
                stringResource(R.string.monedas_por_segundo, zona.ingresosSiguienteNivel.comoMonedas())
            },
            destacado = true,
        )
        HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
        FilaDetalle(R.string.detalle_coste, zona.costeMejora.comoMonedas(), conMoneda = true)
        HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
        FilaDetalle(R.string.detalle_tu_saldo, dinero.comoMonedas(), conMoneda = true)
    }
}

@Composable
private fun FilaDetalle(
    @StringRes etiqueta: Int,
    valor: String,
    modifier: Modifier = Modifier,
    argumentoEtiqueta: Int? = null,
    conMoneda: Boolean = false,
    destacado: Boolean = false,
) {
    val textoEtiqueta = if (argumentoEtiqueta != null) stringResource(etiqueta, argumentoEtiqueta) else stringResource(etiqueta)
    Row(
        modifier = modifier
            .fillMaxWidth()
            .heightIn(min = 50.dp)
            .padding(horizontal = 16.dp)
            // TalkBack lee la fila entera: "Coste de la mejora, 304".
            .semantics(mergeDescendants = true) { },
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        Text(
            text = textoEtiqueta,
            style = MaterialTheme.typography.bodyLarge,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            modifier = Modifier.weight(1f),
        )
        if (conMoneda) IconoMoneda()
        Text(
            text = valor,
            style = MaterialTheme.typography.titleLarge,
            color = if (destacado) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurface,
        )
    }
}

/** "Aporta el 58 % de tus ingresos · 15 de 26 /s" con su barra. */
@Composable
private fun TarjetaAportacion(zona: ZonaUi) {
    val descripcion = stringResource(R.string.detalle_aporta, zona.porcentajeIngresos)
    TarjetaClub(modifier = Modifier.semantics(mergeDescendants = true) { contentDescription = descripcion }) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Text(text = descripcion, style = MaterialTheme.typography.titleMedium, modifier = Modifier.weight(1f))
            Text(
                text = stringResource(
                    R.string.detalle_aporta_valor,
                    zona.ingresosPorSegundo.comoMonedas(),
                    zona.ingresosTotales.comoMonedas(),
                ),
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }
        BarraProgreso(progreso = zona.porcentajeIngresos / 100f, altura = 10.dp, modifier = Modifier.padding(top = 10.dp))
    }
}

@Preview(showBackground = true, backgroundColor = 0xFFF3F6F9, widthDp = 390, heightDp = 760)
@Composable
private fun DetalleZonaPreview() {
    ClubPadelTheme(oscuro = false) {
        DetalleZona(
            zona = zonasDeEjemplo.first(),
            dinero = 2_480L,
            mejorando = false,
            onMejorarClick = {},
            modifier = Modifier.padding(20.dp),
        )
    }
}
