package es.ucam.clubpadel

import android.app.Application
import dagger.hilt.android.HiltAndroidApp

/**
 * Punto de entrada de la aplicación.
 *
 * `@HiltAndroidApp` genera el contenedor de dependencias de Hilt, que vive tanto como la app.
 * A partir de él, Hilt puede inyectar dependencias en las actividades y los ViewModels.
 */
@HiltAndroidApp
class ClubPadelApplication : Application()
