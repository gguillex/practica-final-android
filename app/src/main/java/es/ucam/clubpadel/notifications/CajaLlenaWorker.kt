package es.ucam.clubpadel.notifications

import android.content.Context
import androidx.work.Worker
import androidx.work.WorkerParameters

/**
 * Trabajo de WorkManager que publica el aviso de caja llena (HU-13).
 *
 * WorkManager lo ejecuta cuando pasa el retraso con el que se programó, aunque la app esté
 * cerrada o el móvil se haya reiniciado: guarda los trabajos pendientes en su propia base de
 * datos. No necesita leer Firestore: cuando se programó ya se calculó cuándo se llena la caja.
 */
class CajaLlenaWorker(
    contexto: Context,
    parametros: WorkerParameters,
) : Worker(contexto, parametros) {

    override fun doWork(): Result {
        Notificaciones.mostrarCajaLlena(applicationContext)
        return Result.success()
    }
}
