package es.ucam.clubpadel.ui.club.escena

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.wrapContentSize
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clipToBounds
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import es.ucam.clubpadel.R
import es.ucam.clubpadel.data.model.ReglasJuego
import es.ucam.clubpadel.ui.club.ZonaUi
import es.ucam.clubpadel.ui.club.nombreDeZona
import es.ucam.clubpadel.ui.club.zonasDeEjemplo
import es.ucam.clubpadel.ui.theme.Azul
import es.ucam.clubpadel.ui.theme.AzulHielo
import es.ucam.clubpadel.ui.theme.ClubPadelTheme
import es.ucam.clubpadel.ui.theme.Hierba
import es.ucam.clubpadel.ui.theme.Marino
import es.ucam.clubpadel.ui.theme.SueloCafeteria
import es.ucam.clubpadel.ui.theme.SueloGris

/** Hueco de una zona en el mundo: posición y tamaño en fracciones del ancho (x, ancho) y del alto (y, alto). */
data class Hueco(val x: Float, val y: Float, val ancho: Float, val alto: Float)

/**
 * El mundo del club: proporción 9 : 19,5 y los huecos fijos de cada zona, sacados de
 * `docs/bocetos/especificacion-club.md`. El boceto mide 390 × 844, así que un alto de 216 px
 * es `216 / 844` del alto del mundo.
 */
object MundoClub {
    const val ANCHO_BOCETO = 390f
    const val ALTO_BOCETO = 844f

    /** Alto del mundo dividido entre su ancho (19,5 / 9). */
    const val PROPORCION = 19.5f / 9f

    val HUECOS: Map<String, Hueco> = mapOf(
        ReglasJuego.PISTAS to Hueco(0.026f, 0.154f, 0.482f, 216f / ALTO_BOCETO),
        ReglasJuego.CAFETERIA to Hueco(0.544f, 0.154f, 0.431f, 84f / ALTO_BOCETO),
        ReglasJuego.TIENDA to Hueco(0.544f, 0.268f, 0.431f, 84f / ALTO_BOCETO),
        ReglasJuego.ACADEMIA to Hueco(0.026f, 0.429f, 0.482f, 138f / ALTO_BOCETO),
        ReglasJuego.RECEPCION to Hueco(0.544f, 0.429f, 0.431f, 138f / ALTO_BOCETO),
    )

    /** Columnas y filas de solares de las pistas: 3 × 2 = `ReglasJuego.PISTAS_MAXIMAS`. */
    const val COLUMNAS_PISTAS = 3
}

/**
 * La escena 2D del club (HU-15): el fondo y las 5 zonas, cada una en su hueco.
 *
 * El mundo no se desplaza ni hace zoom: se escala para que quepa en el espacio disponible.
 * - Con [recortar] a `false` cabe entero (pantalla Club); lo que sobra se rellena de hierba.
 * - Con [recortar] a `true` llena el espacio aunque se corten los bordes (vista previa de Inicio).
 * [desdeY] y [hastaY] eligen qué franja del mundo se quiere ver, en fracciones de su alto.
 *
 * @param onZonaClick `null` para una escena que no se puede tocar (vista previa de Inicio).
 */
@Composable
fun EscenaClub(
    zonas: List<ZonaUi>,
    modifier: Modifier = Modifier,
    desdeY: Float = 0f,
    hastaY: Float = 1f,
    recortar: Boolean = false,
    zonaSeleccionada: String? = null,
    onZonaClick: ((zonaId: String) -> Unit)? = null,
) {
    BoxWithConstraints(modifier = modifier.clipToBounds().background(Hierba)) {
        // Alto de la franja visible medido en "anchos de mundo".
        val altoVisible = (hastaY - desdeY) * MundoClub.PROPORCION
        val anchoSiCabeAlAncho = maxWidth
        val anchoSiCabeAlAlto = maxHeight / altoVisible
        val anchoMundo = if (recortar) {
            maxOf(anchoSiCabeAlAncho, anchoSiCabeAlAlto)
        } else {
            minOf(anchoSiCabeAlAncho, anchoSiCabeAlAlto)
        }
        val altoMundo = anchoMundo * MundoClub.PROPORCION
        // Centrado a lo ancho. A lo alto, la franja [desdeY] empieza arriba: si sobra franja (recortar)
        // se corta por abajo, para que las etiquetas de las zonas de arriba se lean siempre.
        val origenX = (maxWidth - anchoMundo) / 2
        val sobranArriba = if (recortar) 0.dp else (maxHeight - anchoMundo * altoVisible) / 2
        val origenY = sobranArriba - altoMundo * desdeY
        // Dp que vale una unidad del boceto: el boceto mide 390 de ancho.
        val unidad = anchoMundo / MundoClub.ANCHO_BOCETO

        Box(
            modifier = Modifier
                // unbounded: el mundo puede ser más grande que el hueco (recortar) sin que Compose lo encoja.
                .wrapContentSize(Alignment.TopStart, unbounded = true)
                .offset(origenX, origenY)
                .size(anchoMundo, altoMundo),
        ) {
            FondoClub(Modifier.fillMaxSize())
            zonas.forEach { zona ->
                val hueco = MundoClub.HUECOS[zona.id] ?: return@forEach
                ZonaEnEscena(
                    zona = zona,
                    hueco = hueco,
                    anchoMundo = anchoMundo,
                    altoMundo = altoMundo,
                    unidad = unidad,
                    seleccionada = zona.id == zonaSeleccionada,
                    onClick = onZonaClick?.let { alPulsar -> { alPulsar(zona.id) } },
                )
            }
        }
    }
}

/** El fondo: la imagen `fondo_club` si ya existe y, si no, el dibujo provisional. */
@Composable
private fun FondoClub(modifier: Modifier = Modifier) {
    val imagen = rememberImagenClub(ImagenesClub.FONDO)
    if (imagen != 0) {
        Image(painterResource(imagen), contentDescription = null, modifier = modifier, contentScale = ContentScale.FillBounds)
    } else {
        Canvas(modifier = modifier) { dibujarFondo() }
    }
}

/**
 * Una zona en su hueco, con su etiqueta "Pistas · Nv 3" y, si está seleccionada, el contorno azul.
 * Si se puede tocar, es un botón para TalkBack que lee "Pistas, nivel 3".
 */
@Composable
private fun ZonaEnEscena(
    zona: ZonaUi,
    hueco: Hueco,
    anchoMundo: Dp,
    altoMundo: Dp,
    unidad: Dp,
    seleccionada: Boolean,
    onClick: (() -> Unit)?,
) {
    val x = anchoMundo * hueco.x
    val y = altoMundo * hueco.y
    val ancho = anchoMundo * hueco.ancho
    val alto = altoMundo * hueco.alto
    val nombre = stringResource(nombreDeZona(zona.id))
    val descripcion = stringResource(R.string.zona_descripcion_accesible, nombre, zona.nivel)

    if (seleccionada) {
        Box(
            modifier = Modifier
                .offset(x - unidad * 5, y - unidad * 5)
                .size(ancho + unidad * 10, alto + unidad * 10)
                .border(3.5.dp, Azul, RoundedCornerShape(unidad * 17)),
        )
    }
    val pulsable = if (onClick != null) {
        Modifier
            .clickable(role = Role.Button, onClick = onClick)
            .clearAndSetSemantics { contentDescription = descripcion }
    } else {
        Modifier.clearAndSetSemantics { }
    }
    Box(
        modifier = Modifier
            .offset(x, y)
            .size(ancho, alto)
            .then(pulsable),
    ) {
        if (zona.id == ReglasJuego.PISTAS) {
            ZonaPistas(zona = zona, unidad = unidad)
        } else {
            ZonaEdificio(zona = zona, unidad = unidad)
        }
    }
    EtiquetaZona(
        texto = stringResource(R.string.escena_etiqueta_zona, nombre, zona.nivel),
        modifier = Modifier.offset(x + unidad * 8, y - unidad * 10),
    )
}

/** Píldora marino con el nombre y el nivel de la zona. */
@Composable
private fun EtiquetaZona(texto: String, modifier: Modifier = Modifier) {
    Text(
        text = texto,
        color = Color.White,
        style = MaterialTheme.typography.titleSmall.copy(fontSize = 12.sp, lineHeight = 16.sp),
        maxLines = 1,
        overflow = TextOverflow.Ellipsis,
        modifier = modifier
            .clearAndSetSemantics { }
            .background(Marino, RoundedCornerShape(10.dp))
            .padding(horizontal = 9.dp, vertical = 2.dp),
    )
}

/**
 * Las pistas: 6 solares en 3 columnas y 2 filas. Los `min(nivel, 6)` primeros tienen pista
 * (imagen `pistas_N`, según el aspecto) y el resto son solares con candado. El primer solar
 * libre lleva una píldora con el nivel en el que se construye ("Nv 4").
 */
@Composable
private fun ZonaPistas(zona: ZonaUi, unidad: Dp) {
    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(SueloGris, RoundedCornerShape(unidad * 14)),
    ) {
        val imagenPista = rememberImagenClub(ImagenesClub.nombreDeZona(zona.id, zona.aspecto))
        repeat(ReglasJuego.PISTAS_MAXIMAS) { indice ->
            val columna = indice % MundoClub.COLUMNAS_PISTAS
            val fila = indice / MundoClub.COLUMNAS_PISTAS
            Box(
                modifier = Modifier
                    .offset(unidad * (10 + 60 * columna), unidad * (12 + 100 * fila))
                    .size(unidad * 50, unidad * 92),
            ) {
                when {
                    indice < zona.pistasConstruidas && imagenPista != 0 ->
                        Image(painterResource(imagenPista), contentDescription = null, modifier = Modifier.fillMaxSize())
                    indice < zona.pistasConstruidas ->
                        Canvas(Modifier.fillMaxSize()) { dibujarPista(zona.aspecto) }
                    else -> Solar(nivelQueLoAbre = zona.nivel + 1, mostrarNivel = indice == zona.pistasConstruidas)
                }
            }
        }
    }
}

@Composable
private fun Solar(nivelQueLoAbre: Int, mostrarNivel: Boolean) {
    Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.BottomCenter) {
        Canvas(Modifier.fillMaxSize()) { dibujarSolar() }
        if (mostrarNivel) {
            Text(
                text = stringResource(R.string.escena_nivel_corto, nivelQueLoAbre),
                color = Color.White,
                style = MaterialTheme.typography.titleSmall.copy(fontSize = 11.sp, lineHeight = 14.sp),
                maxLines = 1,
                modifier = Modifier
                    .padding(bottom = 12.dp)
                    .background(Azul, RoundedCornerShape(9.dp))
                    .padding(horizontal = 7.dp, vertical = 2.dp),
            )
        }
    }
}

/** El resto de zonas: suelo, y encima la imagen `zona_N` o el dibujo provisional. */
@Composable
private fun ZonaEdificio(zona: ZonaUi, unidad: Dp) {
    val (suelo, radio) = when (zona.id) {
        ReglasJuego.CAFETERIA -> SueloCafeteria to 12
        ReglasJuego.TIENDA -> AzulHielo to 12
        else -> SueloGris to 14
    }
    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(suelo, RoundedCornerShape(unidad * radio)),
    ) {
        val imagen = rememberImagenClub(ImagenesClub.nombreDeZona(zona.id, zona.aspecto))
        if (imagen != 0) {
            Image(painterResource(imagen), contentDescription = null, modifier = Modifier.fillMaxSize())
        } else {
            Canvas(Modifier.fillMaxSize()) { dibujarEdificio(zona.id, zona.aspecto) }
        }
    }
}

@Preview(widthDp = 390, heightDp = 844)
@Composable
private fun EscenaClubPreview() {
    ClubPadelTheme {
        EscenaClub(zonas = zonasDeEjemplo, zonaSeleccionada = ReglasJuego.PISTAS, onZonaClick = {})
    }
}

@Preview(widthDp = 350, heightDp = 200)
@Composable
private fun EscenaClubVistaPreviaPreview() {
    ClubPadelTheme {
        EscenaClub(zonas = zonasDeEjemplo, desdeY = 124f / 844f, hastaY = 347f / 844f, recortar = true)
    }
}
