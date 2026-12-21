package es.ucam.clubpadel.fakes

import es.ucam.clubpadel.notifications.ProgramadorAvisos

/**
 * [ProgramadorAvisos] falso: no usa WorkManager, solo apunta lo que le piden.
 *
 * Igual que `ExistingWorkPolicy.REPLACE`, guarda un único aviso: programar otro sustituye al anterior.
 */
class ProgramadorAvisosFalso : ProgramadorAvisos {

    /** Segundos del aviso pendiente, o `null` si no hay ninguno. */
    var avisoPendiente: Long? = null
        private set
    var vecesProgramado = 0
        private set

    override fun programarCajaLlena(segundos: Long) {
        avisoPendiente = segundos
        vecesProgramado++
    }

    override fun cancelarCajaLlena() {
        avisoPendiente = null
    }
}
