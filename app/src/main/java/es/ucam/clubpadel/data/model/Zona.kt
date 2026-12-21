package es.ucam.clubpadel.data.model

/**
 * Una zona del club tal y como se guarda en `users/{uid}/zonas/{zonaId}`.
 *
 * Solo guarda lo que cambia, el nivel. Los ingresos y el coste se calculan con [ReglasJuego]
 * a partir del [id] y del [nivel], así que la misma cifra nunca está en dos sitios.
 *
 * @property id uno de [ReglasJuego.ZONAS]: `pistas`, `cafeteria`, `tienda`, `academia` o `recepcion`.
 */
data class Zona(
    val id: String,
    val nivel: Int = ReglasJuego.NIVEL_INICIAL,
)
