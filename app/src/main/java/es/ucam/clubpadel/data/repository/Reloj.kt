package es.ucam.clubpadel.data.repository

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
}

/** [Reloj] con la hora del móvil. */
class RelojDelSistema @Inject constructor() : Reloj {
    override fun ahoraMillis(): Long = System.currentTimeMillis()
}
