package es.ucam.clubpadel

import android.app.Application
import android.content.Context
import androidx.test.runner.AndroidJUnitRunner
import dagger.hilt.android.testing.HiltTestApplication

/**
 * Runner de los tests instrumentados: arranca la app con `HiltTestApplication`
 * en lugar de `ClubPadelApplication`, para que los tests puedan usar Hilt.
 *
 * Está configurado en `testInstrumentationRunner` de `app/build.gradle.kts`.
 */
class HiltTestRunner : AndroidJUnitRunner() {

    override fun newApplication(
        classLoader: ClassLoader?,
        className: String?,
        context: Context?,
    ): Application = super.newApplication(classLoader, HiltTestApplication::class.java.name, context)
}
