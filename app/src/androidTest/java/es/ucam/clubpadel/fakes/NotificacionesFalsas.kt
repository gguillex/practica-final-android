package es.ucam.clubpadel.fakes

import dagger.Binds
import dagger.Module
import dagger.hilt.components.SingletonComponent
import dagger.hilt.testing.TestInstallIn
import es.ucam.clubpadel.di.NotificacionesModule
import es.ucam.clubpadel.notifications.ProgramadorAvisos
import javax.inject.Inject
import javax.inject.Singleton

/** Sustituye a `NotificacionesModule` en los tests instrumentados: no se programan trabajos de verdad. */
@Module
@TestInstallIn(components = [SingletonComponent::class], replaces = [NotificacionesModule::class])
abstract class NotificacionesFalsasModule {

    @Binds
    abstract fun enlazarProgramadorAvisos(impl: ProgramadorAvisosFalso): ProgramadorAvisos
}

/** [ProgramadorAvisos] que solo apunta el último aviso pedido. */
@Singleton
class ProgramadorAvisosFalso @Inject constructor() : ProgramadorAvisos {

    var avisoPendiente: Long? = null
        private set

    override fun programarCajaLlena(segundos: Long) {
        avisoPendiente = segundos
    }

    override fun cancelarCajaLlena() {
        avisoPendiente = null
    }
}
