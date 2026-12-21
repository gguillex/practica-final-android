package es.ucam.clubpadel.data

import androidx.test.ext.junit.runners.AndroidJUnit4
import androidx.test.platform.app.InstrumentationRegistry
import es.ucam.clubpadel.data.repository.AndroidConexionRepository
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.runBlocking
import kotlinx.coroutines.withTimeout
import org.junit.After
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith

/**
 * Criterio de aceptación de HU-19 en el emulador: con el modo avión de verdad, el repositorio
 * de conexión avisa de que no hay red, y al quitarlo, de que vuelve.
 */
@RunWith(AndroidJUnit4::class)
class ConexionRepositoryTest {

    private val instrumentacion = InstrumentationRegistry.getInstrumentation()
    private val repositorio = AndroidConexionRepository(instrumentacion.targetContext)

    private fun modoAvion(activado: Boolean) {
        val orden = if (activado) "enable" else "disable"
        instrumentacion.uiAutomation.executeShellCommand("cmd connectivity airplane-mode $orden").close()
    }

    @After
    fun quitarModoAvion() {
        modoAvion(false)
    }

    @Test
    fun el_modo_avion_se_detecta_y_la_vuelta_de_la_red_tambien() = runBlocking {
        modoAvion(true)
        val sinRed = withTimeout(TIEMPO_MAXIMO) { repositorio.observarConexion().first { !it } }
        assertFalse(sinRed)

        modoAvion(false)
        val conRed = withTimeout(TIEMPO_MAXIMO) { repositorio.observarConexion().first { it } }
        assertTrue(conRed)
    }

    private companion object {
        const val TIEMPO_MAXIMO = 30_000L
    }
}
