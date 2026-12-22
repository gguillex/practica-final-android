package es.ucam.clubpadel.ui.club

import androidx.annotation.StringRes
import androidx.compose.material3.SnackbarHostState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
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
import es.ucam.clubpadel.fakes.fotoDePrueba
import es.ucam.clubpadel.ui.components.comoMonedas
import es.ucam.clubpadel.ui.perfil.comoEscudoJpeg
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
        horasTope = 2L,
        segundosHastaLlenar = 3_600L,
        jugadoresEnPista = 12,
        visitantes = 16,
    )

    private var recogidas = 0
    private var entradasAlClub = 0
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
                    onEntrarAlClub = { entradasAlClub++ },
                    onZonaClick = { zonasPulsadas += it },
                )
            }
        }
    }

    @Test
    fun muestra_el_dinero_la_caja_los_jugadores_y_las_zonas() {
        mostrar(estadoDeEjemplo)

        composeRule.onNodeWithText("Club Ana").assertIsDisplayed()
        composeRule.onNodeWithText(12_345L.comoMonedas()).assertIsDisplayed()
        composeRule.onNodeWithText(39_600L.comoMonedas()).assertIsDisplayed()
        composeRule.onNodeWithText(texto(R.string.caja_se_llena_en, texto(R.string.tiempo_horas, 1))).assertIsDisplayed()
        composeRule.onNodeWithText(contexto.resources.getQuantityString(R.plurals.jugadores_en_pista, 12, 12)).assertIsDisplayed()
        composeRule.onNodeWithText(texto(R.string.inicio_tus_zonas)).performScrollTo()
        composeRule.onNodeWithText(texto(R.string.zona_pistas)).performScrollTo().assertIsDisplayed()
    }

    // --- HU-22: escudo en la cabecera ---

    @Test
    fun con_escudo_se_ve_en_la_cabecera_junto_al_nombre() {
        mostrar(estadoDeEjemplo.copy(escudo = fotoDePrueba().comoEscudoJpeg()))

        composeRule.onNodeWithContentDescription(texto(R.string.escudo_descripcion)).assertIsDisplayed()
        composeRule.onNodeWithText("Club Ana").assertIsDisplayed()
    }

    @Test
    fun sin_escudo_la_cabecera_queda_como_siempre() {
        mostrar(estadoDeEjemplo)

        composeRule.onNodeWithContentDescription(texto(R.string.escudo_descripcion)).assertDoesNotExist()
        composeRule.onNodeWithText("Club Ana").assertIsDisplayed()
    }

    @Test
    fun recoger_avisa_al_pulsarlo() {
        mostrar(estadoDeEjemplo)

        composeRule.onNodeWithText(texto(R.string.caja_recoger_cantidad, 39_600L.comoMonedas())).assertIsEnabled().performClick()

        assertEquals(1, recogidas)
    }

    @Test
    fun con_la_caja_vacia_recoger_esta_desactivado() {
        mostrar(estadoDeEjemplo.copy(pendiente = 0L))

        composeRule.onNodeWithText(texto(R.string.caja_recoger_cantidad, 0L.comoMonedas())).assertIsNotEnabled()
    }

    @Test
    fun con_la_caja_llena_se_avisa() {
        mostrar(estadoDeEjemplo.copy(pendiente = 79_200L))

        composeRule.onNodeWithText(texto(R.string.caja_llena_corto)).assertIsDisplayed()
    }

    @Test
    fun tocar_una_zona_abre_su_detalle() {
        mostrar(estadoDeEjemplo)

        composeRule.onNodeWithText(texto(R.string.inicio_tus_zonas)).performScrollTo()
        composeRule.onNodeWithText(texto(R.string.zona_cafeteria)).performScrollTo().performClick()

        assertEquals(listOf("cafeteria"), zonasPulsadas)
    }

    @Test
    fun la_vista_previa_del_club_no_deja_tocar_las_zonas_y_entra_al_club() {
        mostrar(estadoDeEjemplo)

        // Las etiquetas de la escena no son botones: en la vista previa no se puede tocar una zona (HU-15)
        composeRule.onNodeWithText(texto(R.string.escena_etiqueta_zona, texto(R.string.zona_pistas), 3)).assertDoesNotExist()
        composeRule.onNodeWithText(texto(R.string.inicio_entrar_al_club)).performScrollTo().performClick()

        assertEquals(1, entradasAlClub)
        assertTrue(zonasPulsadas.isEmpty())
    }

    @Test
    fun mientras_carga_se_ve_la_rueda_de_carga() {
        mostrar(ClubUiState(cargando = true))

        composeRule.onNodeWithContentDescription(texto(R.string.cargando)).assertIsDisplayed()
        composeRule.onNodeWithText(texto(R.string.caja_pendiente)).assertDoesNotExist()
    }

    @Test
    fun si_falla_la_carga_se_muestra_el_error_y_se_puede_reintentar() {
        mostrar(ClubUiState(cargando = false, error = R.string.error_sin_conexion))

        composeRule.onNodeWithText(texto(R.string.error_sin_conexion)).assertIsDisplayed()
        composeRule.onNodeWithText(texto(R.string.reintentar)).performClick()

        assertEquals(1, reintentos)
        assertTrue(zonasPulsadas.isEmpty())
    }

    // --- HU-18: lista y detalle a la vez en Expanded ---

    @Test
    fun en_expanded_tocar_una_zona_muestra_su_detalle_a_la_derecha_sin_navegar() {
        val mejoras = mutableListOf<String>()
        composeRule.setContent {
            var seleccionada by remember { mutableStateOf("pistas") }
            ClubPadelTheme {
                InicioScreen(
                    uiState = estadoDeEjemplo,
                    snackbarHostState = SnackbarHostState(),
                    onRecogerClick = {},
                    onReintentarClick = {},
                    onEntrarAlClub = {},
                    onZonaClick = { seleccionada = it },
                    listaYDetalle = true,
                    zonaSeleccionada = seleccionada,
                    onMejorarClick = { mejoras += it },
                )
            }
        }
        composeRule.onNodeWithText(texto(R.string.detalle_nombre_nivel, texto(R.string.zona_pistas), 3)).assertIsDisplayed()

        composeRule.onNodeWithText(texto(R.string.inicio_tus_zonas)).performScrollTo()
        composeRule.onNodeWithText(texto(R.string.zona_cafeteria)).performScrollTo().performClick()

        composeRule.onNodeWithText(texto(R.string.detalle_nombre_nivel, texto(R.string.zona_cafeteria), 2)).assertIsDisplayed()
        composeRule.onNodeWithText(texto(R.string.panel_mejorar_por, 105L.comoMonedas())).performClick()
        assertEquals(listOf("cafeteria"), mejoras)
    }
}
