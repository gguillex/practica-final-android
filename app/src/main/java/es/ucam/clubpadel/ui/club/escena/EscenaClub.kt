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
import androidx.compose.ui.graphics.graphicsLayer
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
import kotlin.math.ceil
import es.ucam.clubpadel.data.model.ReglasJuego
import es.ucam.clubpadel.ui.club.ZonaUi
import es.ucam.clubpadel.ui.club.efectos.CambioConFundido
import es.ucam.clubpadel.ui.club.efectos.DestelloMejora
import es.ucam.clubpadel.ui.club.efectos.FlechaMejorable
import es.ucam.clubpadel.ui.club.efectos.TAMANO_FLECHA
import es.ucam.clubpadel.ui.club.efectos.NivelFlotante
import es.ucam.clubpadel.ui.club.efectos.ReboteMejora
import es.ucam.clubpadel.ui.club.efectos.VibracionCorta
import es.ucam.clubpadel.ui.club.efectos.rememberSubidasDeNivel
import es.ucam.clubpadel.ui.club.nombreDeZona
import es.ucam.clubpadel.ui.club.zonasDeEjemplo
import es.ucam.clubpadel.ui.theme.Azul
import es.ucam.clubpadel.ui.theme.ClubPadelTheme
import es.ucam.clubpadel.ui.theme.Hierba
import es.ucam.clubpadel.ui.theme.Marino

/** Hueco de una zona en el mundo: posición y tamaño en fracciones del ancho (x, ancho) y del alto (y, alto). */
data class Hueco(val x: Float, val y: Float, val ancho: Float, val alto: Float)

/**
 * El mundo del club: proporción 9 : 19,5 y los huecos fijos de cada zona, sacados de
 * `docs/bocetos/especificacion-club.md`. El boceto mide 390 × 844, así que un alto de 216 px
 * es `216 / 844` del alto del mundo.
 *
 * La x, la y y el ancho de cada hueco son los del boceto. El alto sale de la proporción de su
 * imagen ([ImagenesClub.PROPORCIONES]), para que la imagen llene el hueco sin deformarse.
 */
object MundoClub {
    const val ANCHO_BOCETO = 390f
    const val ALTO_BOCETO = 844f

    /** Alto del mundo dividido entre su ancho (19,5 / 9). */
    const val PROPORCION = 19.5f / 9f

    /**
     * Fracción del alto del mundo hasta la que hay que ver en la pantalla Club: la última zona
     * (academia) acaba en 0,604 y por debajo solo hay árboles, que se pueden cortar.
     */
    const val FIN_ZONAS = 0.66f

    /** Columnas y filas de solares de las pistas: 3 × 2 = `ReglasJuego.PISTAS_MAXIMAS`. */
    const val COLUMNAS_PISTAS = 3

    // Rejilla de las pistas, en unidades del boceto: cada solar mide 50 de ancho y, de alto, lo
    // que pida la imagen de una pista (50 / 0,545 ≈ 92). Margen de 10 a los lados, 12 arriba y abajo.
    const val PISTA_ANCHO = 50f
    const val PISTA_MARGEN_X = 10f
    const val PISTA_PASO_X = 60f
    const val PISTA_MARGEN_Y = 12f
    const val PISTA_SEPARACION_Y = 8f
    val PISTA_ALTO: Float = PISTA_ANCHO / ImagenesClub.PROPORCIONES.getValue(ReglasJuego.PISTAS)
    val PISTA_PASO_Y: Float = PISTA_ALTO + PISTA_SEPARACION_Y

    val HUECOS: Map<String, Hueco> = mapOf(
        ReglasJuego.PISTAS to Hueco(0.026f, 0.154f, 0.482f, (2 * PISTA_MARGEN_Y + PISTA_ALTO + PISTA_PASO_Y) / ALTO_BOCETO),
        ReglasJuego.CAFETERIA to huecoConSuImagen(ReglasJuego.CAFETERIA, 0.544f, 0.154f, 0.431f),
        ReglasJuego.TIENDA to huecoConSuImagen(ReglasJuego.TIENDA, 0.544f, 0.268f, 0.431f),
        ReglasJuego.ACADEMIA to huecoConSuImagen(ReglasJuego.ACADEMIA, 0.026f, 0.429f, 0.482f),
        ReglasJuego.RECEPCION to huecoConSuImagen(ReglasJuego.RECEPCION, 0.544f, 0.429f, 0.431f),
    )

    /**
     * Hueco con el alto justo para la imagen de la zona. El ancho en unidades del boceto es
     * `ancho * 390`; dividido entre la proporción de la imagen da el alto, y entre 844 la fracción.
     */
    private fun huecoConSuImagen(zonaId: String, x: Float, y: Float, ancho: Float): Hueco {
        val alto = ancho * ANCHO_BOCETO / ImagenesClub.PROPORCIONES.getValue(zonaId)
        return Hueco(x, y, ancho, alto / ALTO_BOCETO)
    }
}

/**
 * La escena 2D del club (HU-15): el fondo y las 5 zonas, cada una en su hueco.
 *
 * El mundo no se desplaza ni hace zoom: se escala según el espacio disponible. [desdeY] y
 * [hastaY] marcan la franja del mundo que tiene que verse, en fracciones de su alto, y la franja
 * empieza siempre arriba, para que las etiquetas de las zonas de arriba se lean.
 * - Con [recortar] a `false` (pantalla Club) la franja cabe entera: el mundo ocupa todo el ancho
 *   si puede y, si sobra alto, se ve más mundo por debajo. Si sobra ancho (tablet en horizontal),
 *   los lados se rellenan con el fondo en espejo ([FondoALosLados]).
 * - Con [recortar] a `true` (vista previa de Inicio) la franja llena el espacio aunque se corten bordes.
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
        // Centrado a lo ancho. A lo alto, la franja [desdeY] empieza arriba; lo que no cabe por
        // abajo se corta (clipToBounds).
        val origenX = (maxWidth - anchoMundo) / 2
        val origenY = -altoMundo * desdeY
        // Dp que vale una unidad del boceto: el boceto mide 390 de ancho.
        val unidad = anchoMundo / MundoClub.ANCHO_BOCETO

        if (origenX > 0.dp) {
            FondoALosLados(origenX = origenX, origenY = origenY, anchoMundo = anchoMundo, altoMundo = altoMundo)
        }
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
                    // Los efectos de juego solo en la escena con la que se juega, no en la vista previa.
                    conEfectos = onZonaClick != null,
                )
            }
        }
    }
}

/**
 * El fondo `fondo_club` (800 × 1728). Su proporción (2,16) es casi la del mundo (2,167), así que
 * estirarlo al mundo (`FillBounds`) no se nota y los caminos quedan siempre en el mismo sitio.
 */
@Composable
private fun FondoClub(modifier: Modifier = Modifier) {
    Image(
        painter = painterResource(ImagenesClub.recurso(ImagenesClub.FONDO)),
        contentDescription = null,
        modifier = modifier,
        contentScale = ContentScale.FillBounds,
    )
}

/**
 * Relleno de los lados cuando la pantalla es más ancha que el mundo (tablet en horizontal):
 * copias del fondo a la izquierda y a la derecha, del mismo tamaño y volteadas en espejo
 * (`scaleX = -1`). El borde de una copia en espejo es igual que el borde que toca, así que el
 * césped, los árboles y el camino de abajo siguen sin cortes. Solo es fondo: sin zonas.
 */
@Composable
private fun FondoALosLados(origenX: Dp, origenY: Dp, anchoMundo: Dp, altoMundo: Dp) {
    val copias = ceil(origenX / anchoMundo).toInt()
    for (i in -copias..copias) {
        if (i == 0) continue
        FondoClub(
            Modifier
                .wrapContentSize(Alignment.TopStart, unbounded = true)
                .offset(origenX + anchoMundo * i, origenY)
                .size(anchoMundo, altoMundo)
                // Las copias impares van en espejo para que cada unión sea continua.
                .graphicsLayer { if (i % 2 != 0) scaleX = -1f },
        )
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
    conEfectos: Boolean,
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
    // Bloque 6: cuántas veces ha subido de nivel con la pantalla abierta; dispara los efectos.
    val subidas = if (conEfectos) rememberSubidasDeNivel(zona.nivel) else 0
    Box(
        modifier = Modifier
            .offset(x, y)
            .size(ancho, alto)
            .then(pulsable),
    ) {
        ReboteMejora(subidas = subidas, modifier = Modifier.fillMaxSize()) {
            if (zona.id == ReglasJuego.PISTAS) {
                ZonaPistas(zona = zona, unidad = unidad)
            } else {
                ZonaEdificio(zona = zona)
            }
            DestelloMejora(subidas = subidas)
        }
    }
    EtiquetaZona(
        texto = stringResource(R.string.escena_etiqueta_zona, nombre, zona.nivel),
        modifier = Modifier.offset(x + unidad * 8, y - unidad * 10),
    )
    if (conEfectos) {
        // Encima de la zona y sin clickable: los toques siguen llegando a la zona.
        Box(modifier = Modifier.offset(x, y).size(ancho, alto), contentAlignment = Alignment.Center) {
            NivelFlotante(subidas = subidas, nivel = zona.nivel)
        }
        VibracionCorta(disparo = subidas)
        // Flecha verde arriba a la derecha si ya hay dinero para mejorarla.
        if (zona.sePuedeMejorar) {
            FlechaMejorable(modifier = Modifier.offset(x + ancho - unidad * 6 - TAMANO_FLECHA, y + unidad * 6))
        }
    }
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
 * Sin panel de fondo: las pistas y los solares quedan directamente sobre el césped.
 */
@Composable
private fun ZonaPistas(zona: ZonaUi, unidad: Dp) {
    Box(modifier = Modifier.fillMaxSize()) {
        val imagenPista = ImagenesClub.imagenDeZona(zona.id, zona.aspecto)
        repeat(ReglasJuego.PISTAS_MAXIMAS) { indice ->
            val columna = indice % MundoClub.COLUMNAS_PISTAS
            val fila = indice / MundoClub.COLUMNAS_PISTAS
            Box(
                modifier = Modifier
                    .offset(
                        unidad * (MundoClub.PISTA_MARGEN_X + MundoClub.PISTA_PASO_X * columna),
                        unidad * (MundoClub.PISTA_MARGEN_Y + MundoClub.PISTA_PASO_Y * fila),
                    )
                    .size(unidad * MundoClub.PISTA_ANCHO, unidad * MundoClub.PISTA_ALTO),
            ) {
                // Bloque 6: fundido cuando el solar pasa a tener pista o la pista cambia de aspecto.
                // null es el solar; si no, la imagen de la pista.
                val pista = imagenPista.takeIf { indice < zona.pistasConstruidas }
                CambioConFundido(estado = pista, modifier = Modifier.fillMaxSize()) { imagen ->
                    if (imagen != null) {
                        Image(painterResource(imagen), contentDescription = null, modifier = Modifier.fillMaxSize())
                    } else {
                        Solar(nivelQueLoAbre = zona.nivel + 1, mostrarNivel = indice == zona.pistasConstruidas)
                    }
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

/**
 * El resto de zonas: solo la imagen `zona_N`, que llena el hueco (tiene su misma proporción).
 * Sin suelo ni esquinas: cada imagen trae su propia base y se ve directamente sobre el césped
 * del fondo; sus partes transparentes dejan ver la hierba.
 */
@Composable
private fun ZonaEdificio(zona: ZonaUi) {
    // Bloque 6: fundido de una imagen a otra cuando la zona cambia de aspecto (niveles 5 y 10).
    CambioConFundido(estado = ImagenesClub.imagenDeZona(zona.id, zona.aspecto), modifier = Modifier.fillMaxSize()) { imagen ->
        Image(painter = painterResource(imagen), contentDescription = null, modifier = Modifier.fillMaxSize())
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
