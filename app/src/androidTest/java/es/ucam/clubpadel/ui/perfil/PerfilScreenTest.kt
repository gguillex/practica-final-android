package es.ucam.clubpadel.ui.perfil

import androidx.annotation.StringRes
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.v2.createComposeRule
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.test.platform.app.InstrumentationRegistry
import es.ucam.clubpadel.R
import es.ucam.clubpadel.ui.theme.ClubPadelTheme
import org.junit.Assert.assertEquals
import org.junit.Rule
import org.junit.Test

/** Criterio de aceptación de HU-10: veo el nombre del club y el botón de cerrar sesión. */
class PerfilScreenTest {

    @get:Rule
    val composeRule = createComposeRule()

    private val contexto = InstrumentationRegistry.getInstrumentation().targetContext

    private fun texto(@StringRes id: Int): String = contexto.getString(id)

    private var cierres = 0

    private fun mostrar(@StringRes error: Int? = null) {
        composeRule.setContent {
            ClubPadelTheme {
                PerfilScreen(
                    cargando = false,
                    error = error,
                    nombreClub = "Club Ana",
                    dinero = 500L,
                    onReintentarClick = {},
                    onCerrarSesionClick = { cierres++ },
                )
            }
        }
    }

    @Test
    fun muestra_el_nombre_del_club_y_cerrar_sesion_avisa() {
        mostrar()

        composeRule.onNodeWithText("Club Ana").assertIsDisplayed()
        composeRule.onNodeWithText(texto(R.string.perfil_cerrar_sesion)).performClick()

        assertEquals(1, cierres)
    }

    @Test
    fun si_el_club_no_carga_se_puede_cerrar_sesion_igualmente() {
        mostrar(error = R.string.error_club_no_encontrado)

        composeRule.onNodeWithText(texto(R.string.error_club_no_encontrado)).assertIsDisplayed()
        composeRule.onNodeWithText(texto(R.string.perfil_cerrar_sesion)).performClick()

        assertEquals(1, cierres)
    }
}
