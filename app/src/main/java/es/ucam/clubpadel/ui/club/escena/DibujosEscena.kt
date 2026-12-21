package es.ucam.clubpadel.ui.club.escena

import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import es.ucam.clubpadel.data.model.ReglasJuego
import es.ucam.clubpadel.ui.theme.ArbolBorde
import es.ucam.clubpadel.ui.theme.ArbolBrillo
import es.ucam.clubpadel.ui.theme.ArbolRelleno
import es.ucam.clubpadel.ui.theme.Azul
import es.ucam.clubpadel.ui.theme.AzulBarraSuave
import es.ucam.clubpadel.ui.theme.AzulPista
import es.ucam.clubpadel.ui.theme.Crema
import es.ucam.clubpadel.ui.theme.Hierba
import es.ucam.clubpadel.ui.theme.Lima
import es.ucam.clubpadel.ui.theme.Marino
import es.ucam.clubpadel.ui.theme.Oro
import es.ucam.clubpadel.ui.theme.OroBorde
import es.ucam.clubpadel.ui.theme.SolarBorde
import es.ucam.clubpadel.ui.theme.SolarRelleno

/*
 * Dibujos provisionales de la escena, hechos con Canvas a partir del SVG del boceto (Club.dc.html).
 * Se usan mientras no existan las imágenes finales (ver ImagenesClub).
 *
 * Todas las coordenadas están en "unidades del boceto" (el mundo mide 390 × 844). Cada función
 * calcula `u`, los píxeles que vale una unidad, y multiplica por él: así el mismo dibujo sirve
 * a pantalla completa, en la vista previa de Inicio y en tablet.
 */

private val Blanco = Color.White

private fun DrawScope.rectangulo(
    u: Float,
    x: Float,
    y: Float,
    ancho: Float,
    alto: Float,
    relleno: Color?,
    radio: Float = 0f,
    borde: Color? = null,
    grosor: Float = 0f,
    discontinuo: Boolean = false,
) {
    val origen = Offset(x * u, y * u)
    val tamano = Size(ancho * u, alto * u)
    val esquina = CornerRadius(radio * u)
    if (relleno != null) drawRoundRect(relleno, origen, tamano, esquina)
    if (borde != null) {
        val trazo = PathEffect.dashPathEffect(floatArrayOf(5f * u, 4f * u)).takeIf { discontinuo }
        drawRoundRect(borde, origen, tamano, esquina, style = Stroke(width = grosor * u, pathEffect = trazo))
    }
}

private fun DrawScope.circulo(
    u: Float,
    cx: Float,
    cy: Float,
    radio: Float,
    relleno: Color,
    borde: Color? = null,
    grosor: Float = 1f,
) {
    drawCircle(relleno, radio * u, Offset(cx * u, cy * u))
    if (borde != null) drawCircle(borde, radio * u, Offset(cx * u, cy * u), style = Stroke(grosor * u))
}

private fun DrawScope.linea(u: Float, x1: Float, y1: Float, x2: Float, y2: Float, color: Color, grosor: Float) {
    drawLine(color, Offset(x1 * u, y1 * u), Offset(x2 * u, y2 * u), strokeWidth = grosor * u, cap = StrokeCap.Round)
}

/** Fondo del mundo (390 × 844): hierba, caminos crema, árboles y monedas sueltas. */
fun DrawScope.dibujarFondo() {
    val u = size.width / MundoClub.ANCHO_BOCETO
    drawRect(Hierba)
    rectangulo(u, 198f, 120f, 14f, 390f, Crema)
    rectangulo(u, 0f, 348f, 390f, 14f, Crema)
    rectangulo(u, 186f, 500f, 30f, 344f, Crema)
    rectangulo(u, 282f, 448f, 24f, 56f, Crema)
    listOf(
        Triple(36f, 560f, 16f), Triple(78f, 610f, 13f), Triple(150f, 540f, 12f), Triple(240f, 560f, 14f),
        Triple(340f, 545f, 16f), Triple(360f, 610f, 13f), Triple(40f, 680f, 15f), Triple(120f, 700f, 13f),
        Triple(300f, 690f, 15f), Triple(350f, 740f, 14f),
    ).forEach { (cx, cy, r) ->
        circulo(u, cx, cy, r, ArbolRelleno, ArbolBorde, 1.5f)
        circulo(u, cx - 3f, cy - 3f, r * 0.35f, ArbolBrillo)
    }
    listOf(196f to 540f, 207f to 588f, 194f to 640f, 208f to 690f, 298f to 478f).forEach { (cx, cy) ->
        circulo(u, cx, cy, 4.5f, Oro, Marino, 1.2f)
    }
}

/**
 * Una pista (50 × 92). En el aspecto 2 lleva focos en las esquinas y en el 3, además, un techo
 * translúcido, para que se note que la zona ha subido de aspecto.
 */
fun DrawScope.dibujarPista(aspecto: Int) {
    val u = size.width / 50f
    rectangulo(u, 0f, 0f, 50f, 92f, AzulPista, 3f, Marino, 2f)
    linea(u, 0f, 16f, 50f, 16f, Blanco, 1.5f)
    linea(u, 0f, 76f, 50f, 76f, Blanco, 1.5f)
    linea(u, 25f, 16f, 25f, 76f, Blanco, 1.5f)
    linea(u, 0f, 46f, 50f, 46f, Blanco, 3f)
    circulo(u, 14f, 28f, 3.5f, Lima, Marino)
    circulo(u, 36f, 64f, 3.5f, Lima, Marino)
    if (aspecto >= 2) {
        listOf(4f to 4f, 46f to 4f, 4f to 88f, 46f to 88f).forEach { (cx, cy) -> circulo(u, cx, cy, 2.8f, Oro, Marino, 0.8f) }
    }
    if (aspecto >= 3) {
        rectangulo(u, 0f, 0f, 50f, 92f, Blanco.copy(alpha = 0.28f), 3f)
        linea(u, 0f, 0f, 50f, 92f, Blanco.copy(alpha = 0.5f), 1f)
        linea(u, 50f, 0f, 0f, 92f, Blanco.copy(alpha = 0.5f), 1f)
    }
}

/** Un solar libre (50 × 92): borde discontinuo y un candado. La píldora "Nv 4" se pone encima en Compose. */
fun DrawScope.dibujarSolar() {
    val u = size.width / 50f
    rectangulo(u, 0f, 0f, 50f, 92f, SolarRelleno, 6f, SolarBorde, 1.6f, discontinuo = true)
    rectangulo(u, 18f, 44f, 14f, 11f, SolarBorde, 2f)
    val arco = Path().apply {
        moveTo(21f * u, 44f * u)
        lineTo(21f * u, 41f * u)
        arcTo(Rect(21f * u, 37f * u, 29f * u, 45f * u), 180f, 180f, false)
        lineTo(29f * u, 44f * u)
    }
    drawPath(arco, SolarBorde, style = Stroke(2f * u))
}

/** Estrellas doradas en la esquina: una en el aspecto 2 y dos en el 3. */
private fun DrawScope.insigniasDeAspecto(u: Float, ancho: Float, aspecto: Int) {
    repeat(aspecto - 1) { indice ->
        circulo(u, ancho - 12f - indice * 14f, 12f, 5f, Oro, OroBorde, 1.2f)
    }
}

/** Dibujo provisional de un edificio (todas las zonas menos las pistas). */
fun DrawScope.dibujarEdificio(zonaId: String, aspecto: Int) {
    when (zonaId) {
        ReglasJuego.CAFETERIA -> dibujarCafeteria(aspecto)
        ReglasJuego.TIENDA -> dibujarTienda(aspecto)
        ReglasJuego.ACADEMIA -> dibujarAcademia(aspecto)
        else -> dibujarRecepcion(aspecto)
    }
}

/** Cafetería (168 × 84): mostrador y mesas. En el aspecto 3, toldo a rayas. */
private fun DrawScope.dibujarCafeteria(aspecto: Int) {
    val u = size.width / 168f
    rectangulo(u, 12f, 28f, 86f, 44f, Oro, 4f, OroBorde, 1.5f)
    linea(u, 12f, 50f, 98f, 50f, OroBorde.copy(alpha = 0.5f), 1.5f)
    circulo(u, 122f, 46f, 11f, Blanco, OroBorde, 1.5f)
    circulo(u, 148f, 46f, 11f, Blanco, OroBorde, 1.5f)
    circulo(u, 122f, 46f, 3f, Lima, Marino, 0.8f)
    if (aspecto >= 2) circulo(u, 148f, 46f, 3f, Lima, Marino, 0.8f)
    if (aspecto >= 3) {
        repeat(5) { i -> rectangulo(u, 12f + i * 17.2f, 28f, 8.6f, 10f, Crema) }
    }
    insigniasDeAspecto(u, 168f, aspecto)
}

/** Tienda (168 × 84): escaparate y pelotas. */
private fun DrawScope.dibujarTienda(aspecto: Int) {
    val u = size.width / 168f
    rectangulo(u, 12f, 28f, 96f, 46f, AzulBarraSuave, 4f, Azul, 1.5f)
    rectangulo(u, 24f, 36f, 18f, 11f, Blanco, 0f, Azul, 1f)
    rectangulo(u, 72f, 36f, 18f, 11f, Blanco, 0f, Azul, 1f)
    rectangulo(u, 34f, 57f, 44f, 7f, Lima, 2f, Marino, 0.8f)
    circulo(u, 136f, 42f, 9f, Lima, Marino)
    circulo(u, 136f, 64f, 9f, Lima, Marino)
    if (aspecto >= 2) circulo(u, 156f, 53f, 7f, Lima, Marino)
    insigniasDeAspecto(u, 168f, aspecto)
}

/** Academia (188 × 138): pista de clases y aula. */
private fun DrawScope.dibujarAcademia(aspecto: Int) {
    val u = size.width / 188f
    rectangulo(u, 12f, 28f, 84f, 98f, AzulPista, 3f, Marino, 2f)
    linea(u, 12f, 44f, 96f, 44f, Blanco, 1.5f)
    linea(u, 12f, 110f, 96f, 110f, Blanco, 1.5f)
    linea(u, 54f, 44f, 54f, 110f, Blanco, 1.5f)
    linea(u, 12f, 77f, 96f, 77f, Blanco, 3f)
    listOf(28f to 60f, 80f to 60f, 28f to 94f, 80f to 94f).forEach { (cx, cy) -> circulo(u, cx, cy, 4f, Lima, Marino) }
    rectangulo(u, 110f, 36f, 66f, 62f, Blanco, 4f, Azul, 1.5f)
    linea(u, 110f, 67f, 176f, 67f, Azul.copy(alpha = 0.5f), 1.5f)
    rectangulo(u, 135f, 84f, 16f, 14f, Marino)
    insigniasDeAspecto(u, 188f, aspecto)
}

/** Recepción (168 × 138): edificio con letrero y dos arbustos. */
private fun DrawScope.dibujarRecepcion(aspecto: Int) {
    val u = size.width / 168f
    rectangulo(u, 18f, 30f, 132f, 56f, Blanco, 5f, Marino, 1.8f)
    linea(u, 18f, 58f, 150f, 58f, Marino.copy(alpha = 0.35f), 1.5f)
    rectangulo(u, 52f, 38f, 64f, 11f, Lima, 3f, Marino, 0.8f)
    rectangulo(u, 72f, 78f, 22f, 8f, Marino)
    circulo(u, 34f, 112f, 9f, ArbolRelleno, ArbolBorde, 1.2f)
    circulo(u, 134f, 112f, 9f, ArbolRelleno, ArbolBorde, 1.2f)
    circulo(u, 86f, 116f, 4.5f, Oro, Marino, 1.2f)
    insigniasDeAspecto(u, 168f, aspecto)
}
