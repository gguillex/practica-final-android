package es.ucam.clubpadel.capturas

import android.graphics.Bitmap
import androidx.compose.ui.test.junit4.v2.createAndroidComposeRule
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.test.platform.app.InstrumentationRegistry
import dagger.hilt.android.testing.HiltAndroidRule
import dagger.hilt.android.testing.HiltAndroidTest
import es.ucam.clubpadel.HiltTestActivity
import es.ucam.clubpadel.R
import es.ucam.clubpadel.data.model.ReglasJuego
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
 * TT-13: capturas de la escena del Club con todas las zonas en el nivel 1, 5 y 10, para
 * comprobar que las imágenes no se solapan y que cada zona cambia de aspecto.
 * Se sacan con `adb exec-out run-as es.ucam.clubpadel cat files/capturas/escena_nv5.png > escena_nv5.png`.
 */
@HiltAndroidTest
class CapturasEscenaTest {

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
            dinero = 2_480L,
            ultimaRecogidaMillis = System.currentTimeMillis() - 600_000L,
        )
    }

    private fun todasEnNivel(nivel: Int) {
        clubRepository.zonas.value = ReglasJuego.ZONAS.map { Zona(it, nivel) }
    }

    private fun capturar(nombre: String) {
        composeRule.waitForIdle()
        Thread.sleep(PAUSA)
        val imagen: Bitmap = instrumentacion.uiAutomation.takeScreenshot()
        val carpeta = File(contexto.filesDir, "capturas").apply { mkdirs() }
        File(carpeta, "$nombre.png").outputStream().use { imagen.compress(Bitmap.CompressFormat.PNG, 100, it) }
        assertTrue(File(carpeta, "$nombre.png").exists())
    }

    @Test
    fun capturar_la_escena_en_los_niveles_1_5_y_10() {
        todasEnNivel(1)
        composeRule.setContent {
            ClubPadelTheme(oscuro = false) { ClubPadelApp() }
        }
        // La vista previa de Inicio usa la misma escena, recortada.
        capturar("escena_inicio")
        composeRule.onNodeWithText(contexto.getString(R.string.inicio_entrar_al_club)).performClick()
        capturar("escena_nv1")
        todasEnNivel(5)
        capturar("escena_nv5")
        todasEnNivel(10)
        capturar("escena_nv10")
    }

    private companion object {
        const val PAUSA = 1_500L
    }
}
