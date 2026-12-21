package es.ucam.clubpadel.ui.perfil

import androidx.annotation.StringRes
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.assertIsNotEnabled
import androidx.compose.ui.test.assertIsOff
import androidx.compose.ui.test.isToggleable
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
    private val cambios = mutableListOf<Boolean>()
    private var ajustesAbiertos = 0

    private fun mostrar(
        @StringRes error: Int? = null,
        notificacionesActivas: Boolean = false,
        permisoDenegado: Boolean = false,
    ) {
        composeRule.setContent {
            ClubPadelTheme {
                PerfilScreen(
                    cargando = false,
                    error = error,
                    nombreClub = "Club Ana",
                    email = "ana@club.es",
                    notificacionesActivas = notificacionesActivas,
                    permisoDenegado = permisoDenegado,
                    onNotificacionesChange = { cambios += it },
                    onAbrirAjustesClick = { ajustesAbiertos++ },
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

    // --- HU-14: interruptor de notificaciones ---

    @Test
    fun pulsar_el_interruptor_pide_activar_las_notificaciones() {
        mostrar(notificacionesActivas = false)

        composeRule.onNodeWithText(texto(R.string.perfil_notificaciones)).performClick()

        assertEquals(listOf(true), cambios)
        composeRule.onNodeWithText(texto(R.string.perfil_permiso_explicacion)).assertIsDisplayed()
    }

    @Test
    fun con_el_permiso_denegado_el_interruptor_queda_desactivado_y_se_explica() {
        mostrar(permisoDenegado = true)

        composeRule.onNode(isToggleable()).assertIsNotEnabled().assertIsOff()
        composeRule.onNodeWithText(texto(R.string.perfil_permiso_denegado)).assertIsDisplayed()
        composeRule.onNodeWithText(texto(R.string.perfil_abrir_ajustes)).performClick()

        assertEquals(1, ajustesAbiertos)
        assertEquals(emptyList<Boolean>(), cambios)
    }
}
