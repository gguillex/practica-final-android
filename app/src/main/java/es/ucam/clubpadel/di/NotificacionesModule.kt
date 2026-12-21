package es.ucam.clubpadel.di

import dagger.Binds
import dagger.Module
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import es.ucam.clubpadel.notifications.ProgramadorAvisos
import es.ucam.clubpadel.notifications.WorkManagerProgramadorAvisos
import javax.inject.Singleton

/**
 * Le dice a Hilt que, cuando alguien pida un [ProgramadorAvisos], dé el de WorkManager.
 * Va en un módulo aparte para que los tests instrumentados lo puedan sustituir por uno falso
 * sin tocar el de los repositorios.
 */
@Module
@InstallIn(SingletonComponent::class)
abstract class NotificacionesModule {

    @Binds
    @Singleton
    abstract fun enlazarProgramadorAvisos(impl: WorkManagerProgramadorAvisos): ProgramadorAvisos
}
