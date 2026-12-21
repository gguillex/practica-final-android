package es.ucam.clubpadel.ui.club

import androidx.annotation.DrawableRes
import androidx.annotation.StringRes
import es.ucam.clubpadel.R
import es.ucam.clubpadel.data.model.ReglasJuego

/*
 * Nombre e icono de cada zona. Los ids (`pistas`, `cafeteria`…) son datos; cómo se llaman en
 * pantalla y qué dibujo llevan es cosa de la interfaz, así que vive aquí y no en `ReglasJuego`.
 */

/** Nombre visible de la zona, desde `strings.xml`. */
@StringRes
fun nombreDeZona(zonaId: String): Int = when (zonaId) {
    ReglasJuego.PISTAS -> R.string.zona_pistas
    ReglasJuego.CAFETERIA -> R.string.zona_cafeteria
    ReglasJuego.TIENDA -> R.string.zona_tienda
    ReglasJuego.ACADEMIA -> R.string.zona_academia
    ReglasJuego.RECEPCION -> R.string.zona_recepcion
    else -> R.string.zona_desconocida
}

/** Icono de la zona. */
@DrawableRes
fun iconoDeZona(zonaId: String): Int = when (zonaId) {
    ReglasJuego.PISTAS -> R.drawable.ic_zona_pistas
    ReglasJuego.CAFETERIA -> R.drawable.ic_zona_cafeteria
    ReglasJuego.TIENDA -> R.drawable.ic_zona_tienda
    ReglasJuego.ACADEMIA -> R.drawable.ic_zona_academia
    else -> R.drawable.ic_zona_recepcion
}

/** Qué aporta cada zona, para el Detalle. */
@StringRes
fun descripcionDeZona(zonaId: String): Int = when (zonaId) {
    ReglasJuego.PISTAS -> R.string.zona_pistas_descripcion
    ReglasJuego.CAFETERIA -> R.string.zona_cafeteria_descripcion
    ReglasJuego.TIENDA -> R.string.zona_tienda_descripcion
    ReglasJuego.ACADEMIA -> R.string.zona_academia_descripcion
    ReglasJuego.RECEPCION -> R.string.zona_recepcion_descripcion
    else -> R.string.zona_desconocida
}
