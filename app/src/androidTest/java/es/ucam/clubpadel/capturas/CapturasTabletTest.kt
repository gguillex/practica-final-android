package es.ucam.clubpadel.capturas

import android.graphics.Bitmap
import androidx.compose.ui.test.junit4.v2.createAndroidComposeRule
import androidx.compose.ui.test.onAllNodesWithContentDescription
import androidx.compose.ui.test.onFirst
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollTo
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
 * Capturas de Inicio, Detalle y Club con los datos de los bocetos, para revisar la tablet
 * (HU-17, HU-18) y el formato de los números según el idioma.
 *
 * El nombre de cada captura lleva el prefijo que se pasa con `-e prefijo tablet-vertical`
 * (por defecto "pantalla"). La orientación se fija antes con
 * `adb shell settings put system user_rotation 1`.
 */
@HiltAndroidTest
class CapturasTabletTest {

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
    private val prefijo = InstrumentationRegistry.getArguments().getString("prefijo") ?: "pantalla"

    @Before
    fun prepararClubDeLosBocetos() {
        hiltRule.inject()
        authRepository.usuarioActual = "uid-jugador@ejemplo.com"
        clubRepository.club.value = clubRepository.club.value.copy(
            nombreClub = "Club Los Pinos",
            dinero = 2_480L,
            // 75 % del tope de 2 h con 26 /s: 140.400 monedas en la caja.
            ultimaRecogidaMillis = System.currentTimeMillis() - 5_400_000L,
        )
        clubRepository.zonas.value = listOf(
            Zona("pistas", 3), Zona("cafeteria", 2), Zona("tienda", 1), Zona("academia", 2), Zona("recepcion", 1),
        )
    }

    private fun capturar(pantalla: String) {
        composeRule.waitForIdle()
        Thread.sleep(PAUSA)
        val imagen: Bitmap = instrumentacion.uiAutomation.takeScreenshot()
        val carpeta = File(contexto.filesDir, "capturas").apply { mkdirs() }
        val archivo = File(carpeta, "$prefijo-$pantalla.png")
        archivo.outputStream().use { imagen.compress(Bitmap.CompressFormat.PNG, 100, it) }
        assertTrue(archivo.exists())
    }

    @Test
    fun capturar_inicio_detalle_y_club() {
        composeRule.setContent {
            ClubPadelTheme(oscuro = false) { ClubPadelApp() }
        }
        capturar("inicio")

        // En Medium tocar una zona abre el Detalle; en Expanded lo enseña a la derecha.
        val cafeteria = contexto.getString(R.string.zona_descripcion_accesible, contexto.getString(R.string.zona_cafeteria), 2)
        composeRule.onAllNodesWithContentDescription(cafeteria).onFirst().performScrollTo().performClick()
        capturar("detalle")
        if (composeRule.onAllNodesWithContentDescription(contexto.getString(R.string.detalle_volver)).fetchSemanticsNodes().isNotEmpty()) {
            composeRule.onAllNodesWithContentDescription(contexto.getString(R.string.detalle_volver)).onFirst().performClick()
        }

        composeRule.onNodeWithText(contexto.getString(R.string.inicio_entrar_al_club)).performScrollTo().performClick()
        capturar("club")
    }

    /**
     * Club con cifras de más de mil en todo (monedas, ingresos, visitantes y Recoger), para ver el
     * separador de miles del idioma del dispositivo. La recepción en el nivel 600 da 1.224 visitantes.
     */
    @Test
    fun capturar_cifras_grandes() {
        clubRepository.club.value = clubRepository.club.value.copy(dinero = 12_345_678L)
        clubRepository.zonas.value = listOf(
            Zona("pistas", 300), Zona("cafeteria", 300), Zona("tienda", 300), Zona("academia", 300), Zona("recepcion", 600),
        )
        composeRule.setContent {
            ClubPadelTheme(oscuro = false) { ClubPadelApp() }
        }
        capturar("cifras-grandes-inicio")
        composeRule.onNodeWithText(contexto.getString(R.string.inicio_entrar_al_club)).performScrollTo().performClick()
        capturar("cifras-grandes-club")
    }

    private companion object {
        const val PAUSA = 1_500L
    }
}
