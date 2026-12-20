package es.ucam.clubpadel.di

import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

/**
 * Le dice a Hilt cómo crear las instancias de Firebase.
 *
 * Es el único sitio de la app que llama a `getInstance()`: los repositorios reciben
 * `FirebaseAuth` y `FirebaseFirestore` por constructor, y así en los tests se pueden
 * sustituir por versiones falsas.
 */
@Module
@InstallIn(SingletonComponent::class)
object FirebaseModule {

    @Provides
    @Singleton
    fun proveerFirebaseAuth(): FirebaseAuth = FirebaseAuth.getInstance()

    @Provides
    @Singleton
    fun proveerFirestore(): FirebaseFirestore = FirebaseFirestore.getInstance()
}
