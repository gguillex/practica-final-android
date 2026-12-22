package es.ucam.clubpadel.ui.club

import androidx.compose.ui.test.hasContentDescription
import androidx.compose.ui.test.junit4.v2.createAndroidComposeRule
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.test.platform.app.InstrumentationRegistry
import dagger.hilt.android.testing.HiltAndroidRule
import dagger.hilt.android.testing.HiltAndroidTest
import es.ucam.clubpadel.HiltTestActivity
import es.ucam.clubpadel.R
import es.ucam.clubpadel.fakes.FakeAuthRepository
import es.ucam.clubpadel.fakes.FakeClubRepository
import es.ucam.clubpadel.ui.ClubPadelApp
import es.ucam.clubpadel.ui.components.comoMonedas
import es.ucam.clubpadel.ui.theme.ClubPadelTheme
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Rule
import org.junit.Test
import java.time.LocalDate
import javax.inject.Inject

/**
 * TT-15: recoger la caja con la app entera (Hilt, navegación y `ClubViewModel` de verdad) y los
 * repositorios falsos. Comprueba HU-05 (el dinero sube y la caja se vacía), HU-11 (se apunta en el
 * historial de hoy) y HU-20 (sale la animación de la moneda).
 */
@HiltAndroidTest
class RecogerCajaTest {

    @get:Rule(order = 0)
    val hiltRule = HiltAndroidRule(this)

    @get:Rule(order = 1)
    val composeRule = createAndroidComposeRule<HiltTestActivity>()

    @Inject
    lateinit var authRepository: FakeAuthRepository

    @Inject
    lateinit var clubRepository: FakeClubRepository

    private val contexto = InstrumentationRegistry.getInstrumentation().targetContext

    @Before
    fun prepararUnaHoraDeCaja() {
        hiltRule.inject()
        authRepository.usuarioActual = "uid-prueba@club.es"
        // Una hora desde la última recogida con las 5 zonas en nivel 1 (11 monedas/s): 39.600 en la caja.
        clubRepository.club.value = clubRepository.club.value.copy(
            dinero = 100L,
            ultimaRecogidaMillis = System.currentTimeMillis() - 3_600_000L,
        )
    }

    @Test
    fun recoger_suma_la_caja_al_dinero_la_apunta_en_el_historial_y_anima_la_moneda() {
        composeRule.setContent { ClubPadelTheme(oscuro = false) { ClubPadelApp() } }

        composeRule.waitForIdle()
        // El reloj de Compose se para a mano: si no, el test adelantaría la animación entera
        // (1,1 s) antes de mirar y la moneda ya habría desaparecido.
        composeRule.mainClock.autoAdvance = false
        composeRule.onNodeWithText(contexto.getString(R.string.caja_recoger), substring = true).performClick()

        // La recogida es una corrutina del ViewModel: se espera en tiempo real a que el repositorio cobre.
        val limite = System.currentTimeMillis() + 5_000
        while (clubRepository.club.value.dinero < 100L + 39_600L && System.currentTimeMillis() < limite) {
            Thread.sleep(50)
        }
        composeRule.mainClock.advanceTimeBy(200)
        val cobrado = clubRepository.club.value.dinero - 100L
        composeRule.onNode(hasContentDescription(contexto.getString(R.string.recogida_anuncio, cobrado.comoMonedas()))).assertExists()
        composeRule.mainClock.autoAdvance = true

        val dinero = clubRepository.club.value.dinero
        assertTrue("El dinero debería subir al menos 39.600 y es $dinero", dinero >= 100L + 39_600L)
        assertEquals(dinero - 100L, clubRepository.historial.value[LocalDate.now()]?.total)
        // La caja vuelve a empezar desde 0: como mucho lleva unos segundos sumando
        composeRule.waitForIdle()
        assertTrue(clubRepository.club.value.ultimaRecogidaMillis!! > System.currentTimeMillis() - 10_000L)
    }

}
