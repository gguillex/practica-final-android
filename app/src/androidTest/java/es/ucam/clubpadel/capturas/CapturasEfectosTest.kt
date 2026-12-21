package es.ucam.clubpadel.capturas

import android.graphics.Bitmap
import androidx.compose.ui.test.junit4.v2.createAndroidComposeRule
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.test.platform.app.InstrumentationRegistry
import dagger.hilt.android.testing.HiltAndroidRule
import dagger.hilt.android.testing.HiltAndroidTest
import es.ucam.clubpadel.HiltTestActivity
import es.ucam.clubpadel.R
import es.ucam.clubpadel.data.model.Zona
import es.ucam.clubpadel.fakes.FakeAuthRepository
import es.ucam.clubpadel.fakes.FakeClubRepository
import es.ucam.clubpadel.ui.ClubPadelApp
import es.ucam.clubpadel.ui.theme.ClubPadelTheme
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Rule
import org.junit.Test
import java.io.File
import javax.inject.Inject

/**
 * Bloque 6: capturas de los efectos de juego a mitad de animación.
 *
 * Para "congelar" un fotograma se para el reloj de Compose (`mainClock.autoAdvance = false`) y
 * se adelanta a mano los milisegundos que se quieran. Se sacan con
 * `adb exec-out run-as es.ucam.clubpadel cat files/capturas/efecto_mejora_150.png > efecto.png`.
 */
@HiltAndroidTest
class CapturasEfectosTest {

    @get:Rule(order = 0)
    val hiltRule = HiltAndroidRule(this)

    @get:Rule(order = 1)
    val composeRule = createAndroidComposeRule<HiltTestActivity>()

    @Inject
    lateinit var authRepository: FakeAuthRepository

    @Inject
    lateinit var clubRepository: FakeClubRepository

    private val instrumentacion = InstrumentationRegistry.getInstrumentation()
    private val contexto = instrumentacion.targetContext

    @Before
    fun preparar() {
        hiltRule.inject()
        authRepository.usuarioActual = "uid-jugador@ejemplo.com"
        clubRepository.club.value = clubRepository.club.value.copy(
            nombreClub = "Club Los Pinos",
            dinero = 140_400L,
            // Media hora de caja.
            ultimaRecogidaMillis = System.currentTimeMillis() - 1_800_000L,
        )
        clubRepository.zonas.value = listOf(
            Zona("pistas", 4), Zona("cafeteria", 4), Zona("tienda", 2), Zona("academia", 4), Zona("recepcion", 3),
        )
    }

    private fun abrirClub() {
        composeRule.setContent {
            ClubPadelTheme(oscuro = false) { ClubPadelApp() }
        }
        composeRule.onNodeWithText(contexto.getString(R.string.inicio_entrar_al_club)).performClick()
        composeRule.waitForIdle()
    }

    private fun tocarZona(nombre: Int, nivel: Int) {
        val descripcion = contexto.getString(R.string.zona_descripcion_accesible, contexto.getString(nombre), nivel)
        composeRule.onNodeWithContentDescription(descripcion).performClick()
        composeRule.waitForIdle()
    }

    /** Deja que los flujos del ViewModel lleguen a la pantalla con el reloj de Compose parado. */
    private fun dejarLlegarElEstado() {
        repeat(FOTOGRAMAS_PARA_EL_ESTADO) {
            Thread.sleep(UN_FOTOGRAMA_REAL)
            composeRule.mainClock.advanceTimeByFrame()
        }
    }

    /** Adelanta el reloj de Compose hasta [ms] desde el inicio del efecto y hace la captura. */
    private fun capturarEn(nombre: String, ms: Long, yaAdelantado: Long = 0L) {
        composeRule.mainClock.advanceTimeBy(ms - yaAdelantado)
        // Tiempo real para que Android dibuje el fotograma antes de la captura.
        Thread.sleep(PAUSA_DIBUJO)
        val imagen: Bitmap = instrumentacion.uiAutomation.takeScreenshot()
        val carpeta = File(contexto.filesDir, "capturas").apply { mkdirs() }
        File(carpeta, "$nombre.png").outputStream().use { imagen.compress(Bitmap.CompressFormat.PNG, 100, it) }
        assertTrue(File(carpeta, "$nombre.png").exists())
    }

    @Test
    fun efectos_al_mejorar() {
        abrirClub()
        tocarZona(R.string.zona_academia, 4)
        composeRule.mainClock.autoAdvance = false
        composeRule.onNodeWithText(contexto.getString(R.string.panel_mejorar_por, ""), substring = true).performClick()
        dejarLlegarElEstado()
        capturarEn("efecto_mejora_120", 120)
        capturarEn("efecto_mejora_450", 450, yaAdelantado = 120)
        capturarEn("efecto_mejora_900", 900, yaAdelantado = 450)
        capturarEn("efecto_mejora_fin", 2_500, yaAdelantado = 900)
        composeRule.mainClock.autoAdvance = true
    }

    @Test
    fun efectos_al_recoger() {
        abrirClub()
        composeRule.mainClock.autoAdvance = false
        composeRule.onNodeWithText(contexto.getString(R.string.caja_recoger), substring = true).performClick()
        dejarLlegarElEstado()
        capturarEn("efecto_recoger_200", 200)
        capturarEn("efecto_recoger_450", 450, yaAdelantado = 200)
        capturarEn("efecto_recoger_700", 700, yaAdelantado = 450)
        capturarEn("efecto_recoger_fin", 2_000, yaAdelantado = 700)
        composeRule.mainClock.autoAdvance = true
    }

    @Test
    fun caja_llena_y_flechas_de_mejora() {
        // Caja llena (10 h sin recoger) y 1.000 monedas: solo se pueden pagar algunas zonas.
        clubRepository.club.value = clubRepository.club.value.copy(
            dinero = 1_000L,
            ultimaRecogidaMillis = System.currentTimeMillis() - 36_000_000L,
        )
        clubRepository.zonas.value = listOf(
            Zona("pistas", 3), Zona("cafeteria", 2), Zona("tienda", 1), Zona("academia", 2), Zona("recepcion", 1),
        )
        composeRule.setContent {
            ClubPadelTheme(oscuro = false) { ClubPadelApp() }
        }
        composeRule.mainClock.autoAdvance = false
        dejarLlegarElEstado()
        capturarEn("efecto_llena_inicio", 650)
        composeRule.mainClock.autoAdvance = true
        composeRule.onNodeWithText(contexto.getString(R.string.inicio_entrar_al_club)).performClick()
        composeRule.mainClock.autoAdvance = false
        dejarLlegarElEstado()
        // El palpito va y vuelve en 650 ms: en reposo y en lo más grande.
        capturarEn("efecto_llena_0", 1_300)
        capturarEn("efecto_llena_650", 1_950, yaAdelantado = 1_300)
        composeRule.mainClock.autoAdvance = true
    }

    /**
     * Con la escala de animaciones del sistema a 0 no hay efectos: la academia pasa al nivel 5
     * sin rebote, destello, "Nv 5" ni fundido. El ajuste se cambia con una orden de shell (la
     * que daría `adb shell`) y se deja como estaba al terminar.
     */
    @Test
    fun sin_animaciones_del_sistema_no_hay_efectos() {
        val anterior = shell("settings get global animator_duration_scale").trim()
        shell("settings put global animator_duration_scale 0")
        try {
            abrirClub()
            tocarZona(R.string.zona_academia, 4)
            composeRule.mainClock.autoAdvance = false
            composeRule.onNodeWithText(contexto.getString(R.string.panel_mejorar_por, ""), substring = true).performClick()
            dejarLlegarElEstado()
            capturarEn("efecto_sin_animaciones_120", 120)
            composeRule.mainClock.autoAdvance = true
        } finally {
            if (anterior == "null" || anterior.isEmpty()) {
                shell("settings delete global animator_duration_scale")
            } else {
                shell("settings put global animator_duration_scale $anterior")
            }
        }
    }

    private fun shell(orden: String): String =
        instrumentacion.uiAutomation.executeShellCommand(orden).use { descriptor ->
            java.io.FileInputStream(descriptor.fileDescriptor).bufferedReader().readText()
        }

    private companion object {
        const val FOTOGRAMAS_PARA_EL_ESTADO = 4
        const val UN_FOTOGRAMA_REAL = 100L
        const val PAUSA_DIBUJO = 400L
    }
}
