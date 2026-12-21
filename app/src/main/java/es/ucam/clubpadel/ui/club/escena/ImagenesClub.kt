package es.ucam.clubpadel.ui.club.escena

import androidx.annotation.DrawableRes
import es.ucam.clubpadel.R
import es.ucam.clubpadel.data.model.ReglasJuego

/**
 * Único sitio donde se eligen las imágenes de la escena (HU-15, TT-13).
 *
 * Las imágenes son WebP en `res/drawable-nodpi` (sin versiones por densidad: se escalan al
 * hueco de su zona). Cada una se busca **por su nombre** (`cafeteria_2`) en [IMAGENES]; el
 * mapa usa `R.drawable`, así que el compilador comprueba que todas existen y el lint sabe
 * que se usan.
 *
 * Cada zona tiene tres aspectos (1, 2 y 3, según el nivel: `ReglasJuego.aspectoDe`). Los tres
 * comparten el mismo lienzo con bordes transparentes, así que el edificio del nivel 3 se ve
 * más grande que el del nivel 1 aunque las tres imágenes ocupen el mismo hueco.
 */
object ImagenesClub {

    const val FONDO = "fondo_club"

    /** Aspectos de cada zona: imágenes `_1`, `_2` y `_3`. */
    const val ASPECTOS = 3

    private val IMAGENES: Map<String, Int> = mapOf(
        FONDO to R.drawable.fondo_club,
        "pistas_1" to R.drawable.pistas_1,
        "pistas_2" to R.drawable.pistas_2,
        "pistas_3" to R.drawable.pistas_3,
        "cafeteria_1" to R.drawable.cafeteria_1,
        "cafeteria_2" to R.drawable.cafeteria_2,
        "cafeteria_3" to R.drawable.cafeteria_3,
        "tienda_1" to R.drawable.tienda_1,
        "tienda_2" to R.drawable.tienda_2,
        "tienda_3" to R.drawable.tienda_3,
        "academia_1" to R.drawable.academia_1,
        "academia_2" to R.drawable.academia_2,
        "academia_3" to R.drawable.academia_3,
        "recepcion_1" to R.drawable.recepcion_1,
        "recepcion_2" to R.drawable.recepcion_2,
        "recepcion_3" to R.drawable.recepcion_3,
    )

    /**
     * Ancho entre alto de las imágenes de cada zona (el lienzo completo, con su transparencia).
     * El hueco de la zona en la escena tiene esta misma proporción, para que la imagen lo
     * llene sin deformarse. En las pistas es la de una sola pista, que se repite.
     */
    val PROPORCIONES: Map<String, Float> = mapOf(
        ReglasJuego.PISTAS to 240f / 440f,
        ReglasJuego.CAFETERIA to 600f / 320f,
        ReglasJuego.TIENDA to 600f / 320f,
        ReglasJuego.ACADEMIA to 600f / 472f,
        ReglasJuego.RECEPCION to 600f / 456f,
    )

    /** Nombre de la imagen de una zona según su aspecto (1, 2 o 3): `cafeteria_2`. */
    fun nombreDeZona(zonaId: String, aspecto: Int): String = "${zonaId}_$aspecto"

    /** Id del recurso con ese nombre. Falla si el nombre no existe: sería un error de programación. */
    @DrawableRes
    fun recurso(nombre: String): Int = IMAGENES.getValue(nombre)

    /** Imagen de una zona con su aspecto: `imagenDeZona("cafeteria", 2)` es `R.drawable.cafeteria_2`. */
    @DrawableRes
    fun imagenDeZona(zonaId: String, aspecto: Int): Int = recurso(nombreDeZona(zonaId, aspecto))
}
