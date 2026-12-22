package es.ucam.clubpadel.ui.estadisticas

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.RoundRect
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.res.stringArrayResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.drawText
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.rememberTextMeasurer
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import es.ucam.clubpadel.R
import es.ucam.clubpadel.ui.club.nombreDeZona
import es.ucam.clubpadel.ui.components.BarraProgreso
import es.ucam.clubpadel.ui.components.ContenidoSegunEstado
import es.ucam.clubpadel.ui.components.TarjetaClub
import es.ucam.clubpadel.ui.components.TrozoDeTarjeta
import es.ucam.clubpadel.ui.components.TrozoTarjeta
import es.ucam.clubpadel.ui.components.comoMonedas
import es.ucam.clubpadel.ui.theme.ClubPadelTheme
import java.time.LocalDate

/** Estadísticas de los últimos 7 días (HU-12): recoge el estado de su ViewModel. */
@Composable
fun EstadisticasRoute(
    onVerRanking: () -> Unit,
    modifier: Modifier = Modifier,
    viewModel: EstadisticasViewModel = hiltViewModel(),
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    EstadisticasScreen(
        uiState = uiState,
        onReintentarClick = viewModel::reintentar,
        onVerRankingClick = onVerRanking,
        modifier = modifier,
    )
}

/**
 * Estadísticas sin estado: gráfico de barras, reparto por zona y lista diaria.
 *
 * Es una `LazyColumn`: solo compone los elementos que caben en pantalla. Los elementos son el
 * gráfico, el reparto por zona, la cabecera de "Lo ganado cada día" y **un elemento por día**
 * (`items` con `key`). La clave es la fecha (`toEpochDay()`, un `Long`): si mañana entra un día
 * nuevo arriba, Compose sabe que el resto son los mismos días y no los rehace. Las filas de los
 * días se dibujan con [TrozoDeTarjeta] para que juntas sigan pareciendo una sola tarjeta.
 */
@Composable
fun EstadisticasScreen(
    uiState: EstadisticasUiState,
    onReintentarClick: () -> Unit,
    onVerRankingClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Column(modifier = modifier.fillMaxSize()) {
        CabeceraEstadisticas(onVerRankingClick = onVerRankingClick)
        ContenidoSegunEstado(cargando = uiState.cargando, error = uiState.error, onReintentar = onReintentarClick) {
            val dias = uiState.diasConIngresos
            LazyColumn(
                modifier = Modifier.fillMaxSize(),
                contentPadding = PaddingValues(start = 20.dp, end = 20.dp, bottom = 20.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
            ) {
                // Sin verticalArrangement.spacedBy: separaría también los días de la misma tarjeta.
                // Los 12 dp van solo debajo de las dos primeras tarjetas.
                item(key = CLAVE_GRAFICO) {
                    TarjetaGrafico(dias = uiState.dias, maximo = uiState.maximo, modifier = ANCHO_TARJETA.padding(bottom = 12.dp))
                }
                item(key = CLAVE_POR_ZONA) {
                    TarjetaPorZona(reparto = uiState.repartoPorZona, modifier = ANCHO_TARJETA.padding(bottom = 12.dp))
                }
                item(key = CLAVE_CADA_DIA) {
                    CabeceraCadaDia(hayDias = dias.isNotEmpty(), modifier = ANCHO_TARJETA)
                }
                itemsIndexed(dias, key = { _, dia -> dia.fecha.toEpochDay() }, contentType = { _, _ -> TIPO_DIA }) { indice, dia ->
                    FilaDia(dia = dia, primera = indice == 0, ultima = indice == dias.lastIndex, modifier = ANCHO_TARJETA)
                }
            }
        }
    }
}

/**
 * Título y botón del ranking (HU-23). Está fuera de la lista para que se pueda abrir aunque las
 * estadísticas no carguen. Con `FlowRow`, si el texto es grande el botón baja a otra línea.
 */
@Composable
private fun CabeceraEstadisticas(onVerRankingClick: () -> Unit, modifier: Modifier = Modifier) {
    FlowRow(
        modifier = modifier
            .fillMaxWidth()
            .padding(horizontal = 20.dp, vertical = 8.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        itemVerticalAlignment = Alignment.CenterVertically,
    ) {
        Text(
            text = stringResource(R.string.titulo_estadisticas),
            style = MaterialTheme.typography.headlineLarge,
            modifier = Modifier.semantics { heading() },
        )
        OutlinedButton(
            onClick = onVerRankingClick,
            colors = ButtonDefaults.outlinedButtonColors(contentColor = MaterialTheme.colorScheme.primary),
            modifier = Modifier.heightIn(min = 48.dp),
        ) {
            Text(stringResource(R.string.estadisticas_ver_ranking))
        }
    }
}

@Composable
private fun TituloTarjeta(texto: String, modifier: Modifier = Modifier) {
    Text(
        text = texto,
        style = MaterialTheme.typography.titleLarge,
        modifier = modifier.semantics { heading() },
    )
}

@Composable
private fun TarjetaGrafico(dias: List<DiaUi>, maximo: Long, modifier: Modifier = Modifier) {
    TarjetaClub(modifier = modifier) {
        TituloTarjeta(stringResource(R.string.estadisticas_grafico_titulo))
        Text(
            text = stringResource(R.string.estadisticas_grafico_subtitulo),
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
        GraficoBarras(
            dias = dias,
            maximo = maximo,
            modifier = Modifier
                .padding(top = 12.dp)
                .fillMaxWidth()
                .height(188.dp),
        )
    }
}

/**
 * Gráfico de barras de los 7 días dibujado a mano con `Canvas` (funcionalidad avanzada, D4).
 *
 * `Canvas` da un `DrawScope` con el tamaño en píxeles: cada barra se calcula con una regla de
 * tres (`total / maximo · alto disponible`) y se dibuja como un `Path` con solo las esquinas de
 * arriba redondeadas. Las etiquetas se miden con `TextMeasurer` para centrarlas bajo su barra.
 *
 * Un `Canvas` es una imagen para TalkBack: por eso lleva una descripción con los 7 valores.
 */
@Composable
fun GraficoBarras(dias: List<DiaUi>, maximo: Long, modifier: Modifier = Modifier) {
    val medidorTexto = rememberTextMeasurer()
    val etiquetas = dias.map { etiquetaCorta(it) }
    val descripcion = stringResource(
        R.string.estadisticas_descripcion_grafico,
        dias.zip(etiquetas).joinToString { (dia, etiqueta) -> "$etiqueta ${dia.total.comoMonedas()}" },
    )
    val colorHoy = MaterialTheme.colorScheme.primary
    // El azul al 30 % sobre blanco da el azul claro de los bocetos y también funciona en modo oscuro.
    val colorBarra = colorHoy.copy(alpha = 0.3f)
    val colorEje = MaterialTheme.colorScheme.outlineVariant
    val estiloEtiqueta = MaterialTheme.typography.labelMedium.copy(color = MaterialTheme.colorScheme.onSurfaceVariant)
    val estiloHoy = estiloEtiqueta.copy(color = colorHoy, fontWeight = FontWeight.SemiBold)

    Canvas(modifier = modifier.semantics { contentDescription = descripcion }) {
        if (dias.isEmpty()) return@Canvas
        val hueco = 10.dp.toPx()
        val anchoBarra = (size.width - hueco * (dias.size - 1)) / dias.size
        val altoEtiqueta = medidorTexto.measure("Hoy", estiloEtiqueta).size.height
        val separacion = 6.dp.toPx()
        val baseBarras = size.height - altoEtiqueta - separacion * 2
        val radio = 8.dp.toPx()

        dias.forEachIndexed { indice, dia ->
            val izquierda = indice * (anchoBarra + hueco)
            if (dia.total > 0 && maximo > 0) {
                val alto = baseBarras * dia.total / maximo
                val esquina = CornerRadius(radio.coerceAtMost(alto))
                val barra = Path().apply {
                    addRoundRect(
                        RoundRect(
                            left = izquierda,
                            top = baseBarras - alto,
                            right = izquierda + anchoBarra,
                            bottom = baseBarras,
                            topLeftCornerRadius = esquina,
                            topRightCornerRadius = esquina,
                        ),
                    )
                }
                drawPath(barra, color = if (dia.esHoy) colorHoy else colorBarra)
            }
            val texto = medidorTexto.measure(etiquetas[indice], if (dia.esHoy) estiloHoy else estiloEtiqueta)
            drawText(
                textLayoutResult = texto,
                topLeft = Offset(izquierda + (anchoBarra - texto.size.width) / 2, baseBarras + separacion),
            )
        }
        // Línea base bajo las etiquetas, como en el boceto.
        drawRect(color = colorEje, topLeft = Offset(0f, size.height - 1.dp.toPx()), size = Size(size.width, 1.dp.toPx()))
    }
}

@Composable
private fun TarjetaPorZona(reparto: List<PorcentajeZona>, modifier: Modifier = Modifier) {
    TarjetaClub(modifier = modifier) {
        TituloTarjeta(stringResource(R.string.estadisticas_por_zona))
        if (reparto.isEmpty()) {
            TextoSinIngresos()
        }
        reparto.forEach { zona ->
            val nombre = stringResource(nombreDeZona(zona.zonaId))
            val porcentaje = stringResource(R.string.estadisticas_porcentaje, zona.porcentaje)
            Column(modifier = Modifier.padding(top = 12.dp)) {
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                    Text(text = nombre, style = MaterialTheme.typography.bodyLarge)
                    Text(text = porcentaje, style = MaterialTheme.typography.titleMedium)
                }
                BarraProgreso(progreso = zona.porcentaje / 100f, modifier = Modifier.padding(top = 6.dp))
            }
        }
    }
}

/**
 * Cabecera de "Lo ganado cada día": la parte de arriba de la tarjeta. Si no hay días con
 * ingresos, es la tarjeta entera con el texto "sin ingresos".
 */
@Composable
private fun CabeceraCadaDia(hayDias: Boolean, modifier: Modifier = Modifier) {
    TrozoDeTarjeta(
        trozo = if (hayDias) TrozoTarjeta.ARRIBA else TrozoTarjeta.ENTERA,
        relleno = PaddingValues(start = 16.dp, end = 16.dp, top = 16.dp, bottom = if (hayDias) 0.dp else 16.dp),
        modifier = modifier,
    ) {
        TituloTarjeta(stringResource(R.string.estadisticas_cada_dia))
        if (!hayDias) {
            TextoSinIngresos()
        }
    }
}

/** Un día de "Lo ganado cada día": un trozo del medio de la tarjeta, o el de abajo si es el último. */
@Composable
private fun FilaDia(dia: DiaUi, primera: Boolean, ultima: Boolean, modifier: Modifier = Modifier) {
    TrozoDeTarjeta(
        trozo = if (ultima) TrozoTarjeta.ABAJO else TrozoTarjeta.MEDIO,
        relleno = PaddingValues(start = 16.dp, end = 16.dp, bottom = if (ultima) 16.dp else 0.dp),
        modifier = modifier,
    ) {
        if (!primera) HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .heightIn(min = 44.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Text(text = etiquetaLarga(dia), style = MaterialTheme.typography.bodyLarge)
            Text(
                text = stringResource(R.string.estadisticas_ganado, dia.total.comoMonedas()),
                style = MaterialTheme.typography.titleMedium,
                color = if (dia.esHoy) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurface,
            )
        }
    }
}

// En tablet las tarjetas no se estiran más de 600 dp.
private val ANCHO_TARJETA = Modifier.widthIn(max = 600.dp)
private const val CLAVE_GRAFICO = "grafico"
private const val CLAVE_POR_ZONA = "por_zona"
private const val CLAVE_CADA_DIA = "cada_dia"
private const val TIPO_DIA = "dia"

@Composable
private fun TextoSinIngresos() {
    Text(
        text = stringResource(R.string.estadisticas_sin_ingresos),
        style = MaterialTheme.typography.bodyMedium,
        color = MaterialTheme.colorScheme.onSurfaceVariant,
        modifier = Modifier.padding(top = 8.dp),
    )
}

/** "Hoy" o el día de la semana abreviado ("Lun"), desde `strings.xml` para no depender del idioma del móvil. */
@Composable
private fun etiquetaCorta(dia: DiaUi): String =
    if (dia.esHoy) stringResource(R.string.estadisticas_hoy) else nombreCortoDelDia(dia.fecha)

@Composable
private fun nombreCortoDelDia(fecha: LocalDate): String =
    stringArrayResource(R.array.dias_semana_cortos)[fecha.dayOfWeek.value - 1]

/** "Hoy, 17 oct", "Ayer, 16 oct" o "Lun, 15 oct". */
@Composable
private fun etiquetaLarga(dia: DiaUi): String {
    val nombre = when {
        dia.esHoy -> stringResource(R.string.estadisticas_hoy)
        dia.esAyer -> stringResource(R.string.estadisticas_ayer)
        else -> nombreCortoDelDia(dia.fecha)
    }
    val mes = stringArrayResource(R.array.meses_cortos)[dia.fecha.monthValue - 1]
    return stringResource(R.string.estadisticas_fecha, nombre, dia.fecha.dayOfMonth, mes)
}

/** Datos de ejemplo de la vista previa: una semana que acaba hoy. */
private fun semanaDeEjemplo(): EstadisticasUiState {
    val hoy = LocalDate.of(2026, 10, 17)
    val totales = listOf(60L, 70L, 85L, 44L, 105L, 120L, 160L).map { it * 880 }
    return EstadisticasUiState(
        cargando = false,
        dias = totales.mapIndexed { i, total -> DiaUi(hoy.minusDays(6L - i), total, esHoy = i == 6, esAyer = i == 5) },
        repartoPorZona = listOf(
            PorcentajeZona("pistas", 580L, 58),
            PorcentajeZona("academia", 230L, 23),
            PorcentajeZona("cafeteria", 150L, 15),
            PorcentajeZona("tienda", 40L, 4),
        ),
    )
}

@Preview(showBackground = true, heightDp = 900)
@Composable
private fun EstadisticasScreenPreview() {
    ClubPadelTheme(oscuro = false) {
        EstadisticasScreen(uiState = semanaDeEjemplo(), onReintentarClick = {}, onVerRankingClick = {})
    }
}

@Preview(showBackground = true)
@Composable
private fun EstadisticasVaciasPreview() {
    ClubPadelTheme(oscuro = true) {
        val hoy = LocalDate.of(2026, 10, 17)
        EstadisticasScreen(
            uiState = EstadisticasUiState(cargando = false, dias = (6L downTo 0L).map { DiaUi(hoy.minusDays(it), 0L, it == 0L) }),
            onReintentarClick = {},
            onVerRankingClick = {},
        )
    }
}
