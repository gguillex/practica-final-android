package es.ucam.clubpadel.data.repository

import java.time.Instant
import java.time.LocalDate
import java.time.ZoneId
import javax.inject.Inject

/**
 * La hora actual, como una dependencia más.
 *
 * El ViewModel y el repositorio no llaman a `System.currentTimeMillis()` directamente: piden
 * un `Reloj`. En la app es [RelojDelSistema]; en los tests, un reloj falso que avanza cuando
 * el test quiere, y así se puede comprobar "una hora después" sin esperar una hora.
 */
interface Reloj {
    /** Milisegundos desde el 1 de enero de 1970. */
    fun ahoraMillis(): Long

    /**
     * Zona horaria con la que se decide a qué día pertenece una recogida (HU-11). Por defecto,
     * la del móvil; los tests usan una fija para que el resultado no dependa de dónde se ejecuten.
     */
    val zonaHoraria: ZoneId get() = ZoneId.systemDefault()
}

/** El día de hoy según este reloj. `java.time` existe desde la API 26, nuestro `minSdk`. */
fun Reloj.hoy(): LocalDate = Instant.ofEpochMilli(ahoraMillis()).atZone(zonaHoraria).toLocalDate()

/** [Reloj] con la hora del móvil. */
class RelojDelSistema @Inject constructor() : Reloj {
    override fun ahoraMillis(): Long = System.currentTimeMillis()
}
