package es.ucam.clubpadel.ui.components

import androidx.annotation.StringRes
import androidx.compose.material3.Text
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.v2.createComposeRule
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.test.platform.app.InstrumentationRegistry
import es.ucam.clubpadel.R
import es.ucam.clubpadel.ui.theme.ClubPadelTheme
import org.junit.Assert.assertEquals
import org.junit.Rule
import org.junit.Test

/** Criterio de aceptación de HU-09: indicador al cargar, mensaje y Reintentar si falla. */
class EstadosPantallaTest {

    @get:Rule
    val composeRule = createComposeRule()

    private val contexto = InstrumentationRegistry.getInstrumentation().targetContext

    private fun texto(@StringRes id: Int): String = contexto.getString(id)

    private var reintentos = 0

    private fun mostrar(cargando: Boolean, @StringRes error: Int?) {
        composeRule.setContent {
            ClubPadelTheme {
                ContenidoSegunEstado(cargando = cargando, error = error, onReintentar = { reintentos++ }) {
                    Text(CONTENIDO)
                }
            }
        }
    }

    @Test
    fun mientras_carga_se_ve_el_indicador_y_no_el_contenido() {
        mostrar(cargando = true, error = null)

        composeRule.onNodeWithContentDescription(texto(R.string.cargando)).assertIsDisplayed()
        composeRule.onNodeWithText(CONTENIDO).assertDoesNotExist()
    }

    @Test
    fun si_falla_se_ve_el_mensaje_y_reintentar_avisa() {
        mostrar(cargando = false, error = R.string.error_sin_conexion)

        composeRule.onNodeWithText(texto(R.string.error_sin_conexion)).assertIsDisplayed()
        composeRule.onNodeWithText(texto(R.string.reintentar)).performClick()

        assertEquals(1, reintentos)
        composeRule.onNodeWithText(CONTENIDO).assertDoesNotExist()
    }

    @Test
    fun con_los_datos_cargados_se_ve_el_contenido() {
        mostrar(cargando = false, error = null)

        composeRule.onNodeWithText(CONTENIDO).assertIsDisplayed()
    }

    private companion object {
        const val CONTENIDO = "contenido de prueba"
    }
}
