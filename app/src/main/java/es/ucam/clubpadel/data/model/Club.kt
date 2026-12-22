package es.ucam.clubpadel.data.model

/**
 * El club del jugador tal y como se guarda en `users/{uid}`.
 *
 * Es una clase de Kotlin sin nada de Firebase: el repositorio convierte el documento en un
 * `Club`, y así el ViewModel y los tests no dependen de Firestore.
 *
 * @property ultimaRecogidaMillis hora de la última recogida en milisegundos desde 1970. La pone
 * el servidor (D6); la caja pendiente se calcula a partir de ella. `null` si aún no se conoce:
 * entonces la caja cuenta como vacía.
 * @property escudo foto del escudo en JPEG (HU-22), o `null` si el club no tiene. Son bytes y no
 * un `Bitmap` para que el modelo no dependa de Android.
 */
data class Club(
    val nombreClub: String = "",
    val dinero: Long = 0L,
    val ultimaRecogidaMillis: Long? = null,
    val notificacionesActivas: Boolean = false,
    val escudo: ByteArray? = null,
)
