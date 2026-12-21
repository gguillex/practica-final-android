package es.ucam.clubpadel

import android.app.Application
import dagger.hilt.android.HiltAndroidApp
import es.ucam.clubpadel.notifications.Notificaciones

/**
 * Punto de entrada de la aplicación.
 *
 * `@HiltAndroidApp` genera el contenedor de dependencias de Hilt, que vive tanto como la app.
 * A partir de él, Hilt puede inyectar dependencias en las actividades y los ViewModels.
 */
@HiltAndroidApp
class ClubPadelApplication : Application() {

    override fun onCreate() {
        super.onCreate()
        // Desde Android 8 (nuestro minSdk 26) toda notificación va en un canal, que se crea al arrancar.
        Notificaciones.crearCanal(this)
    }
}
