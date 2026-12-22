package es.ucam.clubpadel.ui.perfil

import androidx.annotation.StringRes
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.assertIsEnabled
import androidx.compose.ui.test.assertIsNotEnabled
import androidx.compose.ui.test.assertIsOff
import androidx.compose.ui.test.isToggleable
import androidx.compose.ui.test.junit4.v2.createComposeRule
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollTo
import androidx.test.platform.app.InstrumentationRegistry
import es.ucam.clubpadel.R
import es.ucam.clubpadel.fakes.fotoDePrueba
import es.ucam.clubpadel.ui.theme.ClubPadelTheme
import org.junit.Assert.assertEquals
import org.junit.Rule
import org.junit.Test

/**
 * Criterios de aceptación del Perfil: el nombre del club y cerrar sesión (HU-10), el interruptor de
 * notificaciones (HU-14) y el escudo del club (HU-22).
 */
class PerfilScreenTest {

    @get:Rule
    val composeRule = createComposeRule()

    private val contexto = InstrumentationRegistry.getInstrumentation().targetContext

    private fun texto(@StringRes id: Int): String = contexto.getString(id)

    private var cierres = 0
    private val cambios = mutableListOf<Boolean>()
    private var ajustesAbiertos = 0
    private var fotosPedidas = 0
    private var escudosQuitados = 0
    private var ajustesDeLaAppAbiertos = 0

    private fun mostrar(
        @StringRes error: Int? = null,
        notificacionesActivas: Boolean = false,
        permisoDenegado: Boolean = false,
        escudo: ByteArray? = null,
        guardandoEscudo: Boolean = false,
        avisoCamara: AvisoCamara? = null,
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
                    escudo = escudo,
                    guardandoEscudo = guardandoEscudo,
                    avisoCamara = avisoCamara,
                    onAbrirAjustesClick = { ajustesAbiertos++ },
                    onHacerFotoClick = { fotosPedidas++ },
                    onQuitarEscudoClick = { escudosQuitados++ },
                    onAbrirAjustesAppClick = { ajustesDeLaAppAbiertos++ },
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
        composeRule.onNodeWithText(texto(R.string.perfil_cerrar_sesion)).performScrollTo().performClick()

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
        composeRule.onNodeWithText(texto(R.string.perfil_abrir_ajustes)).performScrollTo().performClick()

        assertEquals(1, ajustesAbiertos)
        assertEquals(emptyList<Boolean>(), cambios)
    }

    // --- HU-22: escudo del club ---

    @Test
    fun sin_escudo_se_ven_las_iniciales_y_solo_se_puede_hacer_la_foto() {
        mostrar(escudo = null)

        composeRule.onNodeWithContentDescription(texto(R.string.escudo_descripcion)).assertDoesNotExist()
        composeRule.onNodeWithText(texto(R.string.escudo_quitar)).assertDoesNotExist()
        composeRule.onNodeWithText(texto(R.string.escudo_hacer_foto)).performScrollTo().performClick()

        assertEquals(1, fotosPedidas)
    }

    @Test
    fun con_escudo_se_ve_la_foto_y_se_puede_cambiar_o_quitar() {
        mostrar(escudo = fotoDePrueba().comoEscudoJpeg())

        composeRule.onNodeWithContentDescription(texto(R.string.escudo_descripcion)).assertIsDisplayed()
        composeRule.onNodeWithText(texto(R.string.escudo_cambiar_foto)).performScrollTo().performClick()
        composeRule.onNodeWithText(texto(R.string.escudo_quitar)).performScrollTo().performClick()

        assertEquals(1, fotosPedidas)
        assertEquals(1, escudosQuitados)
    }

    @Test
    fun un_escudo_estropeado_se_ve_como_un_club_sin_foto() {
        mostrar(escudo = byteArrayOf(1, 2, 3))

        composeRule.onNodeWithContentDescription(texto(R.string.escudo_descripcion)).assertDoesNotExist()
        composeRule.onNodeWithText("Club Ana").assertIsDisplayed()
    }

    @Test
    fun mientras_se_guarda_el_escudo_no_se_puede_hacer_otra_foto() {
        mostrar(guardandoEscudo = true)

        composeRule.onNodeWithText(texto(R.string.escudo_hacer_foto)).performScrollTo().assertIsNotEnabled()
        composeRule.onNodeWithContentDescription(texto(R.string.cargando)).assertExists()
    }

    @Test
    fun si_se_cancela_la_foto_se_explica_y_se_puede_repetir() {
        mostrar(avisoCamara = AvisoCamara.FOTO_CANCELADA)

        composeRule.onNodeWithText(texto(R.string.escudo_foto_cancelada)).performScrollTo().assertIsDisplayed()
        composeRule.onNodeWithText(texto(R.string.perfil_abrir_ajustes)).assertDoesNotExist()
        composeRule.onNodeWithText(texto(R.string.escudo_hacer_foto)).performScrollTo().assertIsEnabled()
    }

    @Test
    fun con_el_permiso_de_camara_bloqueado_se_ofrece_abrir_los_ajustes() {
        mostrar(avisoCamara = AvisoCamara.PERMISO_BLOQUEADO)

        composeRule.onNodeWithText(texto(R.string.escudo_permiso_bloqueado)).performScrollTo().assertIsDisplayed()
        composeRule.onNodeWithText(texto(R.string.perfil_abrir_ajustes)).performScrollTo().performClick()

        assertEquals(1, ajustesDeLaAppAbiertos)
    }
}
