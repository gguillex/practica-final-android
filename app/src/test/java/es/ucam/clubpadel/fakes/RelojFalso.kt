package es.ucam.clubpadel.fakes

import es.ucam.clubpadel.data.repository.Reloj
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.test.TestCoroutineScheduler
import java.time.ZoneId
import java.time.ZoneOffset

/**
 * [Reloj] de los tests: avanza con el reloj virtual de `runTest`.
 *
 * Si el test llama a `advanceTimeBy(1_000)`, este reloj marca un segundo más y el contador
 * del ViewModel (que espera con `delay`) avanza a la vez. Así "una hora después" tarda
 * milisegundos de verdad.
 */
@OptIn(ExperimentalCoroutinesApi::class)
class RelojFalso(
    private val planificador: TestCoroutineScheduler,
    private val inicioMillis: Long = INICIO,
) : Reloj {

    override fun ahoraMillis(): Long = inicioMillis + planificador.currentTime

    /** UTC: el día de una recogida no depende de la zona horaria del ordenador que pasa los tests. */
    override val zonaHoraria: ZoneId = ZoneOffset.UTC

    companion object {
        /** 1 de enero de 2027 a las 10:00 UTC: un instante cualquiera, fijo para que los tests se repitan igual. */
        const val INICIO = 1_798_797_600_000L
    }
}
