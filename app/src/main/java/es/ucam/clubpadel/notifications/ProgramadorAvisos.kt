package es.ucam.clubpadel.notifications

import android.content.Context
import androidx.work.ExistingWorkPolicy
import androidx.work.OneTimeWorkRequestBuilder
import androidx.work.WorkManager
import dagger.hilt.android.qualifiers.ApplicationContext
import java.util.concurrent.TimeUnit
import javax.inject.Inject

/**
 * Programa y cancela el aviso de caja llena (HU-13).
 *
 * Es una interfaz por lo mismo que los repositorios: el `ClubViewModel` la recibe por Hilt sin
 * saber nada de WorkManager ni de `Context`, y en los tests se usa una versión falsa que solo
 * apunta lo que le piden.
 */
interface ProgramadorAvisos {

    /** Programa el aviso para dentro de [segundos] segundos reales. Sustituye al que hubiera. */
    fun programarCajaLlena(segundos: Long)

    /** Cancela el aviso pendiente, por ejemplo al desactivar las notificaciones. */
    fun cancelarCajaLlena()
}

/**
 * [ProgramadorAvisos] con WorkManager.
 *
 * `enqueueUniqueWork` con un nombre fijo y `ExistingWorkPolicy.REPLACE` garantiza que solo
 * hay **un** aviso pendiente: cada recogida programa uno nuevo que sustituye al anterior, así
 * que nunca llegan avisos viejos de una caja que ya se recogió.
 */
class WorkManagerProgramadorAvisos @Inject constructor(
    @param:ApplicationContext private val contexto: Context,
) : ProgramadorAvisos {

    override fun programarCajaLlena(segundos: Long) {
        val trabajo = OneTimeWorkRequestBuilder<CajaLlenaWorker>()
            .setInitialDelay(segundos, TimeUnit.SECONDS)
            .build()
        WorkManager.getInstance(contexto).enqueueUniqueWork(NOMBRE_TRABAJO, ExistingWorkPolicy.REPLACE, trabajo)
    }

    override fun cancelarCajaLlena() {
        WorkManager.getInstance(contexto).cancelUniqueWork(NOMBRE_TRABAJO)
    }

    internal companion object {
        /** Nombre único del trabajo: con él, `REPLACE` sabe qué aviso sustituir. */
        const val NOMBRE_TRABAJO = "aviso_caja_llena"
    }
}
