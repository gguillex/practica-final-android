package es.ucam.clubpadel.ui.club

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowRight
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.layout
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.pluralStringResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.Constraints
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import es.ucam.clubpadel.R
import es.ucam.clubpadel.data.model.ReglasJuego
import es.ucam.clubpadel.ui.club.escena.EscenaClub
import es.ucam.clubpadel.ui.components.IconoMoneda
import es.ucam.clubpadel.ui.components.ImagenEscudo
import es.ucam.clubpadel.ui.components.comoMonedas
import es.ucam.clubpadel.ui.components.conMiles
import es.ucam.clubpadel.ui.components.rememberImagenEscudo
import es.ucam.clubpadel.ui.theme.BordeVistaPrevia
import es.ucam.clubpadel.ui.theme.ClubPadelTheme
import es.ucam.clubpadel.ui.theme.Lima
import es.ucam.clubpadel.ui.theme.Marino
import es.ucam.clubpadel.ui.theme.TextoNocheSuave

/**
 * Sube este elemento [cantidad] por encima del anterior y le resta esa altura, para que lo que
 * va detrás no deje un hueco. Es lo que hace la tarjeta de la caja al solaparse con la cabecera.
 */
fun Modifier.solaparArriba(cantidad: Dp): Modifier = layout { medible, restricciones ->
    val colocable = medible.measure(restricciones)
    val desplazamiento = cantidad.roundToPx()
    layout(colocable.width, (colocable.height - desplazamiento).coerceAtLeast(0)) {
        colocable.place(0, -desplazamiento)
    }
}

/**
 * Cabecera de Inicio (HU-07): nombre del club, jugadores en pista, monedas e ingresos.
 *
 * @param oscura marino con esquinas inferiores redondeadas (móvil, boceto 03) o clara con
 * tarjetas blancas (tablet, boceto 08).
 * @param escudo foto del escudo en JPEG (HU-22). Sin escudo, la cabecera queda como en el boceto.
 */
@Composable
fun CabeceraInicio(
    nombreClub: String,
    jugadoresEnPista: Int,
    dinero: Long,
    ingresosPorSegundo: Long,
    modifier: Modifier = Modifier,
    oscura: Boolean = true,
    escudo: ByteArray? = null,
) {
    val imagenEscudo = rememberImagenEscudo(escudo)
    val fondo = if (oscura) {
        Modifier.background(Marino, RoundedCornerShape(bottomStart = 28.dp, bottomEnd = 28.dp))
    } else {
        Modifier
    }
    Column(
        modifier = modifier
            .fillMaxWidth()
            .then(fondo)
            .padding(start = 20.dp, end = 20.dp, top = 16.dp, bottom = if (oscura) 48.dp else 0.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        // FlowRow: con un nombre largo o el texto grande, los jugadores bajan a otra línea.
        FlowRow(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalArrangement = Arrangement.spacedBy(8.dp),
            itemVerticalAlignment = Alignment.CenterVertically,
        ) {
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                if (imagenEscudo != null) ImagenEscudo(imagen = imagenEscudo, tamano = 44.dp)
                Column {
                    if (oscura) {
                        Text(stringResource(R.string.inicio_tu_club), style = MaterialTheme.typography.bodySmall, color = TextoNocheSuave)
                    }
                    Text(
                        text = nombreClub,
                        style = if (oscura) MaterialTheme.typography.headlineMedium else MaterialTheme.typography.headlineLarge,
                        color = if (oscura) Color.White else MaterialTheme.colorScheme.onSurface,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                }
            }
            ChipJugadores(jugadoresEnPista)
        }
        Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
            TarjetaCifra(
                titulo = stringResource(R.string.inicio_monedas),
                cifra = dinero.comoMonedas(),
                descripcion = stringResource(R.string.caja_cantidad, dinero.comoMonedas()),
                oscura = oscura,
                modifier = Modifier.weight(1f),
            ) { IconoMoneda() }
            TarjetaCifra(
                titulo = stringResource(R.string.inicio_ingresos_titulo),
                cifra = stringResource(R.string.ingresos_por_segundo, ingresosPorSegundo.comoMonedas()),
                descripcion = stringResource(R.string.ingresos_descripcion, ingresosPorSegundo.comoMonedas()),
                oscura = oscura,
                modifier = Modifier.weight(1f),
            ) {
                Icon(
                    painterResource(R.drawable.ic_ingresos),
                    contentDescription = null,
                    tint = if (oscura) Lima else MaterialTheme.colorScheme.primary,
                    modifier = Modifier.size(20.dp),
                )
            }
        }
    }
}

/** "● 12 jugadores en pista" en una píldora lima. */
@Composable
private fun ChipJugadores(jugadores: Int, modifier: Modifier = Modifier) {
    Row(
        modifier = modifier
            .background(Lima, CircleShape)
            .padding(horizontal = 10.dp, vertical = 6.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(6.dp),
    ) {
        Box(modifier = Modifier.size(8.dp).background(Marino, CircleShape))
        Text(
            text = pluralStringResource(R.plurals.jugadores_en_pista, jugadores, jugadores.conMiles()),
            style = MaterialTheme.typography.titleSmall.copy(fontSize = 13.sp),
            color = Marino,
            maxLines = 1,
        )
    }
}

/** Tarjeta "Monedas 2.480" o "Ingresos 26 /s" de la cabecera. TalkBack la lee entera. */
@Composable
private fun TarjetaCifra(
    titulo: String,
    cifra: String,
    descripcion: String,
    oscura: Boolean,
    modifier: Modifier = Modifier,
    icono: @Composable () -> Unit,
) {
    val forma = RoundedCornerShape(if (oscura) 14.dp else 20.dp)
    val estilo = if (oscura) {
        Modifier.background(Color.White.copy(alpha = 0.08f), forma)
    } else {
        Modifier
            .background(MaterialTheme.colorScheme.surfaceContainerLowest, forma)
            .border(1.dp, MaterialTheme.colorScheme.outlineVariant, forma)
    }
    Column(
        modifier = modifier
            .then(estilo)
            .semantics(mergeDescendants = true) { contentDescription = descripcion }
            .padding(horizontal = 12.dp, vertical = 10.dp),
    ) {
        Text(
            titulo,
            style = MaterialTheme.typography.bodySmall,
            color = if (oscura) TextoNocheSuave else MaterialTheme.colorScheme.onSurfaceVariant,
        )
        Row(
            modifier = Modifier.padding(top = 2.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(6.dp),
        ) {
            icono()
            Text(
                cifra,
                style = MaterialTheme.typography.headlineSmall.copy(fontSize = 26.sp),
                color = if (oscura) Color.White else MaterialTheme.colorScheme.onSurface,
                maxLines = 1,
            )
        }
    }
}

/**
 * Vista previa del club en Inicio (HU-15): la misma escena, recortada a la franja de las pistas,
 * la cafetería y la tienda, **sin** poder tocar las zonas. Toda la tarjeta es un único botón
 * "Entrar al club" que abre la escena a pantalla completa.
 */
@Composable
fun VistaPreviaClub(
    zonas: List<ZonaUi>,
    visitantes: Int,
    onEntrarAlClub: () -> Unit,
    modifier: Modifier = Modifier,
    zonaSeleccionada: String? = null,
) {
    val forma = RoundedCornerShape(24.dp)
    Box(
        modifier = modifier
            .fillMaxWidth()
            .proporcionConAltoMaximo(PROPORCION_VISTA_PREVIA, ALTO_MAXIMO_VISTA_PREVIA)
            .clip(forma)
            .border(1.dp, BordeVistaPrevia, forma)
            .clickable(role = Role.Button, onClick = onEntrarAlClub)
            .semantics(mergeDescendants = true) { },
    ) {
        EscenaClub(
            zonas = zonas,
            desdeY = DESDE_Y_VISTA_PREVIA,
            hastaY = HASTA_Y_VISTA_PREVIA,
            recortar = true,
            zonaSeleccionada = zonaSeleccionada,
            modifier = Modifier.matchParentSize(),
        )
        ChipVisitantes(
            visitantes = visitantes,
            alto = 32.dp,
            modifier = Modifier
                .align(Alignment.BottomStart)
                .padding(10.dp),
        )
        Surface(
            color = Lima,
            contentColor = Marino,
            shape = RoundedCornerShape(22.dp),
            shadowElevation = 3.dp,
            modifier = Modifier
                .align(Alignment.BottomEnd)
                .padding(10.dp),
        ) {
            Row(
                modifier = Modifier
                    .heightIn(min = 44.dp)
                    .padding(start = 18.dp, end = 12.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(4.dp),
            ) {
                Text(stringResource(R.string.inicio_entrar_al_club), style = MaterialTheme.typography.labelLarge)
                Icon(Icons.AutoMirrored.Filled.KeyboardArrowRight, contentDescription = null)
            }
        }
    }
}

/**
 * Franja del mundo que enseña la vista previa: pistas, cafetería y tienda. El boceto usa de
 * y = 124 a y = 347; se empieza un poco antes para que las etiquetas de las zonas se lean enteras.
 */
/** Proporción del boceto (350 × 200) y un alto máximo para que en pantallas anchas no ocupe toda la altura. */
private const val PROPORCION_VISTA_PREVIA = 1.75f
private val ALTO_MAXIMO_VISTA_PREVIA = 320.dp

/**
 * Ocupa todo el ancho y un alto de `ancho / proporcion`, sin pasar de [altoMaximo]. `aspectRatio`
 * no sirve aquí: al topar con el alto máximo encogería también el ancho.
 */
private fun Modifier.proporcionConAltoMaximo(proporcion: Float, altoMaximo: Dp): Modifier =
    layout { medible, restricciones ->
        val ancho = restricciones.maxWidth
        val alto = minOf((ancho / proporcion).toInt(), altoMaximo.roundToPx())
        val colocable = medible.measure(Constraints.fixed(ancho, alto))
        layout(ancho, alto) { colocable.place(0, 0) }
    }

private const val DESDE_Y_VISTA_PREVIA = 114f / 844f
private const val HASTA_Y_VISTA_PREVIA = 337f / 844f

/**
 * Las 5 zonas en una fila con scroll horizontal (`LazyRow`, requisito del enunciado).
 * `key = { it.id }` ayuda a Compose a saber qué tarjeta es cuál si la lista cambia.
 *
 * @param zonaSeleccionada en tablet, la zona cuyo detalle se ve a la derecha (HU-18).
 */
@Composable
fun FilaDeZonas(
    zonas: List<ZonaUi>,
    onZonaClick: (zonaId: String) -> Unit,
    modifier: Modifier = Modifier,
    zonaSeleccionada: String? = null,
    relleno: PaddingValues = PaddingValues(horizontal = 20.dp),
) {
    LazyRow(
        modifier = modifier.fillMaxWidth(),
        contentPadding = relleno,
        horizontalArrangement = Arrangement.spacedBy(10.dp),
    ) {
        items(zonas, key = { it.id }) { zona ->
            ZonaCard(zona = zona, seleccionada = zona.id == zonaSeleccionada, onClick = { onZonaClick(zona.id) })
        }
    }
}

/** Tarjeta de una zona: icono en un círculo, nombre y "Nv 3 · +15 /s". Al tocarla se abre su detalle. */
@Composable
fun ZonaCard(
    zona: ZonaUi,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    seleccionada: Boolean = false,
) {
    val nombre = stringResource(nombreDeZona(zona.id))
    val descripcion = stringResource(R.string.zona_descripcion_accesible, nombre, zona.nivel)
    val resumen = if (zona.id == ReglasJuego.RECEPCION) {
        stringResource(R.string.zona_resumen_recepcion, zona.nivel, zona.horasDeCaja.comoMonedas())
    } else {
        stringResource(R.string.zona_resumen, zona.nivel, zona.ingresosPorSegundo.comoMonedas())
    }
    Card(
        onClick = onClick,
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainerLowest),
        border = BorderStroke(
            if (seleccionada) 2.dp else 1.dp,
            if (seleccionada) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.outlineVariant,
        ),
        // TalkBack lee "Pistas, nivel 3" en lugar de los textos sueltos.
        modifier = modifier.semantics { contentDescription = descripcion },
    ) {
        Row(
            modifier = Modifier
                .heightIn(min = 56.dp)
                .padding(start = 10.dp, end = 16.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            Box(
                modifier = Modifier
                    .size(36.dp)
                    .background(MaterialTheme.colorScheme.surfaceVariant, CircleShape),
                contentAlignment = Alignment.Center,
            ) {
                Icon(
                    painter = painterResource(iconoDeZona(zona.id)),
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.size(20.dp),
                )
            }
            Column {
                Text(text = nombre, style = MaterialTheme.typography.titleMedium, maxLines = 1)
                Text(
                    text = resumen,
                    style = MaterialTheme.typography.bodySmall.copy(fontSize = 12.5.sp),
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 1,
                )
            }
        }
    }
}

@Preview(showBackground = true, backgroundColor = 0xFFF3F6F9)
@Composable
private fun ComponentesInicioPreview() {
    ClubPadelTheme(oscuro = false) {
        Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
            CabeceraInicio(nombreClub = "Club Los Pinos", jugadoresEnPista = 12, dinero = 2_480L, ingresosPorSegundo = 26L)
            VistaPreviaClub(zonas = zonasDeEjemplo, visitantes = 14, onEntrarAlClub = {}, modifier = Modifier.padding(horizontal = 20.dp))
            FilaDeZonas(zonas = zonasDeEjemplo, onZonaClick = {})
        }
    }
}

/** Zonas para las vistas previas: las del boceto (pistas 3, cafetería 2, tienda 1, academia 2, recepción 1). */
internal val zonasDeEjemplo = listOf(
    ZonaUi("pistas", 3, 15L, 20L, 304L, true, pistasConstruidas = 3, pistasSiguienteNivel = 4, porcentajeIngresos = 58, ingresosTotales = 26L, dineroTrasMejorar = 2_176L),
    ZonaUi("cafeteria", 2, 4L, 6L, 105L, true, porcentajeIngresos = 15, ingresosTotales = 26L, dineroTrasMejorar = 2_375L),
    ZonaUi("tienda", 1, 1L, 2L, 57L, true, porcentajeIngresos = 4, ingresosTotales = 26L, dineroTrasMejorar = 2_423L),
    ZonaUi("academia", 2, 6L, 9L, 198L, true, porcentajeIngresos = 23, ingresosTotales = 26L, dineroTrasMejorar = 2_282L),
    ZonaUi("recepcion", 1, 0L, 0L, 115L, true, horasDeCaja = 2L, horasDeCajaSiguienteNivel = 4L, ingresosTotales = 26L, dineroTrasMejorar = 2_365L),
)
