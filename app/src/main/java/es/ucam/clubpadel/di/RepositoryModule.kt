package es.ucam.clubpadel.di

import dagger.Binds
import dagger.Module
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import es.ucam.clubpadel.data.repository.AndroidConexionRepository
import es.ucam.clubpadel.data.repository.AuthRepository
import es.ucam.clubpadel.data.repository.ClubRepository
import es.ucam.clubpadel.data.repository.ConexionRepository
import es.ucam.clubpadel.data.repository.FirebaseAuthRepository
import es.ucam.clubpadel.data.repository.FirestoreClubRepository
import es.ucam.clubpadel.data.repository.Reloj
import es.ucam.clubpadel.data.repository.RelojDelSistema
import javax.inject.Singleton

/**
 * Le dice a Hilt qué implementación usar cuando alguien pide una interfaz de repositorio
 * (o el [Reloj], que se inyecta igual para poder cambiarlo en los tests).
 *
 * `@Binds` basta porque las implementaciones tienen `@Inject constructor`: Hilt ya sabe
 * crearlas, solo falta decirle "cuando pidan `AuthRepository`, da un `FirebaseAuthRepository`".
 * En los tests instrumentados, este módulo se sustituye por otro con repositorios falsos.
 */
@Module
@InstallIn(SingletonComponent::class)
abstract class RepositoryModule {

    @Binds
    @Singleton
    abstract fun enlazarAuthRepository(impl: FirebaseAuthRepository): AuthRepository

    @Binds
    @Singleton
    abstract fun enlazarClubRepository(impl: FirestoreClubRepository): ClubRepository

    @Binds
    @Singleton
    abstract fun enlazarConexionRepository(impl: AndroidConexionRepository): ConexionRepository

    @Binds
    @Singleton
    abstract fun enlazarReloj(impl: RelojDelSistema): Reloj
}
