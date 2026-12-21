package es.ucam.clubpadel.ui.club.escena

import android.annotation.SuppressLint
import android.content.Context
import androidx.annotation.DrawableRes
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.platform.LocalContext

/**
 * Único sitio donde se cargan las imágenes de la escena (HU-15, TT-13).
 *
 * Las imágenes finales (`pistas_1` … `recepcion_3` y `fondo_club`, WebP en `res/drawable-nodpi`)
 * aún no existen. Se buscan **por su nombre**: mientras no estén, [recurso] devuelve 0 y la
 * escena dibuja su versión provisional en Compose. Cuando se copien los WebP con estos nombres,
 * aparecerán solos, sin cambiar código.
 */
object ImagenesClub {

    const val FONDO = "fondo_club"

    /** Nombre de la imagen de una zona según su aspecto (1, 2 o 3): `cafeteria_2`. */
    fun nombreDeZona(zonaId: String, aspecto: Int): String = "${zonaId}_$aspecto"

    /**
     * Id del recurso con ese nombre en `drawable`, o 0 si no existe.
     *
     * `getIdentifier` está desaconsejado porque es más lento que `R.drawable.x` y el compilador
     * no comprueba el nombre; aquí es justo lo que se quiere (imágenes que llegarán después) y
     * se llama una vez por imagen gracias a `remember`. Los nombres están en `res/raw/keep.xml`.
     */
    @SuppressLint("DiscouragedApi")
    @DrawableRes
    fun recurso(contexto: Context, nombre: String): Int =
        contexto.resources.getIdentifier(nombre, "drawable", contexto.packageName)
}

/** Id de la imagen [nombre] o 0 si todavía no está en la app. Se busca una sola vez. */
@Composable
@DrawableRes
fun rememberImagenClub(nombre: String): Int {
    val contexto = LocalContext.current
    return remember(nombre) { ImagenesClub.recurso(contexto, nombre) }
}
