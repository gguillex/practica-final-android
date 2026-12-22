package es.ucam.clubpadel.ui.club

import androidx.annotation.StringRes
import androidx.compose.material3.SnackbarHostState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.test.SemanticsNodeInteraction
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.assertIsNotEnabled
import androidx.compose.ui.test.junit4.v2.createComposeRule
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.test.ext.junit.runners.AndroidJUnit4
import androidx.test.platform.app.InstrumentationRegistry
import es.ucam.clubpadel.R
import es.ucam.clubpadel.ui.components.comoMonedas
import es.ucam.clubpadel.ui.theme.ClubPadelTheme
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith

/**
 * Criterios de aceptación de HU-15 y HU-16 sobre la pantalla Club sin estado: las zonas de la
 * escena se pueden tocar, abren el panel y "Mejorar por…" llama a `mejorarZona` con su id.
 */
@RunWith(AndroidJUnit4::class)
class ClubScreenTest {

    @get:Rule
    val composeRule = createComposeRule()

    private val contexto = InstrumentationRegistry.getInstrumentation().targetContext

    private fun texto(@StringRes id: Int, vararg argumentos: Any): String = contexto.getString(id, *argumentos)

    private val mejoras = mutableListOf<String>()
    private val detalles = mutableListOf<String>()
    private var volver = 0

    private fun mostrar(estado: ClubUiState = estadoDeEjemplo) {
        composeRule.setContent {
            var seleccionada by remember { mutableStateOf<String?>(null) }
            ClubPadelTheme {
                ClubScreen(
                    uiState = estado,
                    zonaSeleccionada = seleccionada,
                    snackbarHostState = remember { SnackbarHostState() },
                    onZonaClick = { seleccionada = it },
                    onCerrarPanel = { seleccionada = null },
                    onRecogerClick = {},
                    onMejorarClick = { mejoras += it },
                    onVolverAInicio = { volver++ },
                    onVerDetalle = { detalles += it },
                    onReintentarClick = {},
                )
            }
        }
    }

    private fun tocarZona(@StringRes nombre: Int, nivel: Int) {
        composeRule.onNodeWithContentDescription(texto(R.string.zona_descripcion_accesible, texto(nombre), nivel)).performClick()
        composeRule.waitForIdle()
    }

    @Test
    fun la_escena_muestra_las_cinco_zonas_con_su_nivel() {
        mostrar()

        tocarZonaVisible(R.string.zona_pistas, 3)
        tocarZonaVisible(R.string.zona_cafeteria, 2)
        tocarZonaVisible(R.string.zona_tienda, 1)
        tocarZonaVisible(R.string.zona_academia, 2)
        tocarZonaVisible(R.string.zona_recepcion, 1)
    }

    private fun tocarZonaVisible(@StringRes nombre: Int, nivel: Int) {
        composeRule.onNodeWithContentDescription(texto(R.string.zona_descripcion_accesible, texto(nombre), nivel)).assertIsDisplayed()
    }

    @Test
    fun tocar_una_zona_abre_su_panel_y_mejorar_llama_a_mejorarZona() {
        mostrar()

        tocarZona(R.string.zona_pistas, 3)

        composeRule.onNodeWithText(texto(R.string.panel_subtitulo, 3, 4)).assertIsDisplayed()
        composeRule.onNodeWithText(texto(R.string.panel_te_quedaran, 2_176L.comoMonedas())).assertIsDisplayed()
        composeRule.onNodeWithText(texto(R.string.panel_mejorar_por, 304L.comoMonedas())).performClick()

        assertEquals(listOf("pistas"), mejoras)
    }

    @Test
    fun sin_saldo_el_boton_del_panel_esta_desactivado_y_dice_cuanto_falta() {
        mostrar(
            estadoDeEjemplo.copy(
                zonas = zonasDeEjemplo.map { it.copy(sePuedeMejorar = false, faltanParaMejorar = 82L) },
            ),
        )

        tocarZona(R.string.zona_academia, 2)

        composeRule.onNodeWithText(texto(R.string.panel_mejorar_por, 198L.comoMonedas())).assertIsNotEnabled()
        composeRule.onNodeWithText(texto(R.string.panel_te_faltan, 82L.comoMonedas())).assertIsDisplayed()
    }

    @Test
    fun ver_detalle_abre_el_detalle_de_la_zona_y_cerrar_quita_el_panel() {
        mostrar()

        tocarZona(R.string.zona_cafeteria, 2)
        composeRule.onNodeWithText(texto(R.string.panel_ver_detalle)).performClick()
        composeRule.waitForIdle()
        assertEquals(listOf("cafeteria"), detalles)

        tocarZona(R.string.zona_tienda, 1)
        composeRule.onNodeWithContentDescription(texto(R.string.panel_cerrar)).performClick()
        composeRule.waitForIdle()
        composeRule.onNodeWithText(texto(R.string.panel_subtitulo, 1, 2)).assertDoesNotExist()
    }

    @Test
    fun el_boton_inicio_vuelve() {
        mostrar()

        composeRule.onNodeWithContentDescription(texto(R.string.club_volver_descripcion)).performClick()

        assertEquals(1, volver)
    }

    // --- Accesibilidad: zonas táctiles de al menos 48 dp ---

    @Test
    fun los_botones_pequenos_tienen_una_zona_tactil_de_48_dp() {
        mostrar()

        // Las píldoras miden 44 dp como en el boceto, pero Material amplía la zona táctil a 48 dp.
        composeRule.onNodeWithContentDescription(texto(R.string.club_volver_descripcion))
            .assertTouchHeightIsAtLeast(48.dp)
        composeRule.onNodeWithText(texto(R.string.caja_recoger_cantidad, estadoDeEjemplo.pendiente.comoMonedas()))
            .assertTouchHeightIsAtLeast(48.dp)

        tocarZona(R.string.zona_pistas, 3)
        composeRule.onNodeWithContentDescription(texto(R.string.panel_cerrar)).assertTouchHeightIsAtLeast(48.dp)
        composeRule.onNodeWithText(texto(R.string.panel_ver_detalle)).assertTouchHeightIsAtLeast(48.dp)
    }

    private fun SemanticsNodeInteraction.assertTouchHeightIsAtLeast(minimo: Dp): SemanticsNodeInteraction {
        val alto = with(composeRule.density) { fetchSemanticsNode().touchBoundsInRoot.height.toDp() }
        assertTrue("Zona táctil de $alto, menor que $minimo", alto >= minimo)
        return this
    }
}
