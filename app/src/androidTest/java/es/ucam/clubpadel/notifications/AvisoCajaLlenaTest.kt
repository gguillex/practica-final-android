package es.ucam.clubpadel.notifications

import android.Manifest
import android.app.NotificationManager
import android.os.Build
import androidx.test.ext.junit.runners.AndroidJUnit4
import androidx.test.platform.app.InstrumentationRegistry
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith

/**
 * Criterio de aceptación de HU-13 en el emulador: con WorkManager de verdad, el aviso
 * programado llega cuando toca, y programar otro sustituye al anterior (`REPLACE`).
 */
@RunWith(AndroidJUnit4::class)
class AvisoCajaLlenaTest {

    private val instrumentacion = InstrumentationRegistry.getInstrumentation()
    private val contexto = instrumentacion.targetContext
    private val gestor = contexto.getSystemService(NotificationManager::class.java)
    private val programador = WorkManagerProgramadorAvisos(contexto)

    @Before
    fun prepararPermisoYCanal() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            instrumentacion.uiAutomation.grantRuntimePermission(contexto.packageName, Manifest.permission.POST_NOTIFICATIONS)
        }
        Notificaciones.crearCanal(contexto)
        gestor.cancelAll()
    }

    private fun hayAvisoDeCajaLlena(): Boolean =
        gestor.activeNotifications.any { it.notification.channelId == Notificaciones.CANAL_CAJA_LLENA }

    /** Espera hasta [maximoMillis] a que aparezca el aviso. */
    private fun esperarAviso(maximoMillis: Long): Boolean {
        val limite = System.currentTimeMillis() + maximoMillis
        while (System.currentTimeMillis() < limite) {
            if (hayAvisoDeCajaLlena()) return true
            Thread.sleep(250)
        }
        return hayAvisoDeCajaLlena()
    }

    @Test
    fun el_aviso_llega_cuando_se_llena_la_caja() {
        programador.programarCajaLlena(segundos = 2)

        assertFalse(hayAvisoDeCajaLlena())
        assertTrue(esperarAviso(maximoMillis = 15_000))
    }

    @Test
    fun programar_otra_vez_sustituye_al_aviso_anterior() {
        programador.programarCajaLlena(segundos = 2)
        // Una recogida nueva: la caja vuelve a estar vacía y tarda mucho más en llenarse.
        programador.programarCajaLlena(segundos = 3_600)

        assertFalse(esperarAviso(maximoMillis = 6_000))
        programador.cancelarCajaLlena()
    }
}
