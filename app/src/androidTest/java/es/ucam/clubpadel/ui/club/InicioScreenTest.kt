package es.ucam.clubpadel.ui.club

import androidx.annotation.StringRes
import androidx.compose.material3.SnackbarHostState
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.assertIsEnabled
import androidx.compose.ui.test.assertIsNotEnabled
import androidx.compose.ui.test.junit4.v2.createComposeRule
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollTo
import androidx.test.platform.app.InstrumentationRegistry
import es.ucam.clubpadel.R
import es.ucam.clubpadel.ui.components.comoMonedas
import es.ucam.clubpadel.ui.theme.ClubPadelTheme
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test

/**
 * Tests de interfaz de `InicioScreen` (HU-04, HU-05 y HU-07) sobre la pantalla sin estado:
 * no hace falta Hilt ni repositorios, solo un `ClubUiState` de ejemplo.
 */
class InicioScreenTest {

    @get:Rule
    val composeRule = createComposeRule()

    private val contexto = InstrumentationRegistry.getInstrumentation().targetContext

    private fun texto(@StringRes id: Int, vararg argumentos: Any): String = contexto.getString(id, *argumentos)

    private val estadoDeEjemplo = ClubUiState(
        cargando = false,
        nombreClub = "Club Ana",
        dinero = 12_345L,
        zonas = zonasDeEjemplo,
        ingresosPorSegundo = 21L,
        pendiente = 39_600L,
        topeCaja = 79_200L,
        jugadoresEnPista = 12,
        visitantes = 16,
    )

    private var recogidas = 0
    private var reintentos = 0
    private val zonasPulsadas = mutableListOf<String>()

    private fun mostrar(estado: ClubUiState) {
        composeRule.setContent {
            ClubPadelTheme {
                InicioScreen(
                    uiState = estado,
                    snackbarHostState = SnackbarHostState(),
                    onRecogerClick = { recogidas++ },
                    onReintentarClick = { reintentos++ },
                    onEntrarAlClub = {},
                    onZonaClick = { zonasPulsadas += it },
                )
            }
        }
    }

    @Test
    fun muestra_el_dinero_la_caja_los_jugadores_y_las_zonas() {
        mostrar(estadoDeEjemplo)

        composeRule.onNodeWithText("Club Ana").assertIsDisplayed()
        composeRule.onNodeWithText(texto(R.string.inicio_dinero, 12_345L.comoMonedas())).assertIsDisplayed()
        composeRule.onNodeWithText(texto(R.string.caja_cantidad, 39_600L.comoMonedas())).assertIsDisplayed()
        composeRule.onNodeWithText(texto(R.string.inicio_jugadores, 12)).performScrollTo().assertIsDisplayed()
        composeRule.onNodeWithText(texto(R.string.zona_pistas)).performScrollTo().assertIsDisplayed()
    }

    @Test
    fun recoger_avisa_al_pulsarlo() {
        mostrar(estadoDeEjemplo)

        composeRule.onNodeWithText(texto(R.string.caja_recoger)).assertIsEnabled().performClick()

        assertEquals(1, recogidas)
    }

    @Test
    fun con_la_caja_vacia_recoger_esta_desactivado() {
        mostrar(estadoDeEjemplo.copy(pendiente = 0L))

        composeRule.onNodeWithText(texto(R.string.caja_recoger)).assertIsNotEnabled()
    }

    @Test
    fun con_la_caja_llena_se_avisa() {
        mostrar(estadoDeEjemplo.copy(pendiente = 79_200L))

        composeRule.onNodeWithText(texto(R.string.caja_llena)).assertIsDisplayed()
    }

    @Test
    fun tocar_una_zona_abre_su_detalle() {
        mostrar(estadoDeEjemplo)

        composeRule.onNodeWithText(texto(R.string.zona_cafeteria)).performScrollTo().performClick()

        assertEquals(listOf("cafeteria"), zonasPulsadas)
    }

    @Test
    fun mientras_carga_se_ve_la_rueda_de_carga() {
        mostrar(ClubUiState(cargando = true))

        composeRule.onNodeWithContentDescription(texto(R.string.cargando)).assertIsDisplayed()
        composeRule.onNodeWithText(texto(R.string.caja_recoger)).assertDoesNotExist()
    }

    @Test
    fun si_falla_la_carga_se_muestra_el_error_y_se_puede_reintentar() {
        mostrar(ClubUiState(cargando = false, error = R.string.error_sin_conexion))

        composeRule.onNodeWithText(texto(R.string.error_sin_conexion)).assertIsDisplayed()
        composeRule.onNodeWithText(texto(R.string.reintentar)).performClick()

        assertEquals(1, reintentos)
        assertTrue(zonasPulsadas.isEmpty())
    }
}
