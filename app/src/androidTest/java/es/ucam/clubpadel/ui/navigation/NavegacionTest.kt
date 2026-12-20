package es.ucam.clubpadel.ui.navigation

import androidx.annotation.StringRes
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.v2.createAndroidComposeRule
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performTextInput
import androidx.navigation.NavDestination.Companion.hasRoute
import androidx.navigation.compose.ComposeNavigator
import androidx.navigation.testing.TestNavHostController
import androidx.navigation.toRoute
import androidx.test.platform.app.InstrumentationRegistry
import dagger.hilt.android.testing.HiltAndroidRule
import dagger.hilt.android.testing.HiltAndroidTest
import es.ucam.clubpadel.HiltTestActivity
import es.ucam.clubpadel.R
import es.ucam.clubpadel.ui.ClubPadelApp
import es.ucam.clubpadel.ui.theme.ClubPadelTheme
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Rule
import org.junit.Test

/**
 * Criterio de aceptación de TT-07: se navega entre las 7 pantallas y la pila se limpia
 * tras iniciar y cerrar sesión.
 *
 * Usa un `TestNavHostController` para poder preguntar en qué destino está la app.
 * Se ejecuta en el emulador con `./gradlew connectedDebugAndroidTest`.
 */
@HiltAndroidTest
class NavegacionTest {

    @get:Rule(order = 0)
    val hiltRule = HiltAndroidRule(this)

    // HiltTestActivity (solo en debug) deja que las pantallas pidan sus ViewModels a Hilt.
    // Los repositorios son los falsos de RepositoriosFalsosModule: no se toca Firebase.
    @get:Rule(order = 1)
    val composeRule = createAndroidComposeRule<HiltTestActivity>()

    private lateinit var navController: TestNavHostController

    private val contexto = InstrumentationRegistry.getInstrumentation().targetContext

    private fun texto(@StringRes id: Int): String = contexto.getString(id)

    private fun pulsar(@StringRes id: Int) {
        composeRule.onNodeWithText(texto(id)).performClick()
    }

    private fun escribir(@StringRes campo: Int, valor: String) {
        composeRule.onNodeWithText(texto(campo)).performTextInput(valor)
    }

    private fun registrarse() {
        pulsar(R.string.provisional_ir_a_registro)
        escribir(R.string.campo_nombre_club, "Club de prueba")
        escribir(R.string.campo_email, "prueba@club.es")
        escribir(R.string.campo_contrasena, "secreta")
        pulsar(R.string.registro_boton)
        composeRule.waitForIdle()
    }

    private inline fun <reified T : Any> estaEn(): Boolean =
        navController.currentDestination?.hasRoute<T>() == true

    private inline fun <reified T : Any> estaEnLaPila(): Boolean =
        navController.backStack.any { it.destination.hasRoute<T>() }

    @Before
    fun montarLaApp() {
        hiltRule.inject()
        composeRule.setContent {
            navController = TestNavHostController(LocalContext.current).apply {
                navigatorProvider.addNavigator(ComposeNavigator())
            }
            ClubPadelTheme {
                ClubPadelApp(navController = navController)
            }
        }
    }

    @Test
    fun la_app_empieza_en_login_sin_barra_de_navegacion() {
        assertTrue(estaEn<Rutas.Login>())
        composeRule.onNodeWithText(texto(R.string.nav_estadisticas)).assertDoesNotExist()
    }

    @Test
    fun login_abre_registro_y_volver_regresa_al_login() {
        pulsar(R.string.provisional_ir_a_registro)
        assertTrue(estaEn<Rutas.Registro>())

        pulsar(R.string.registro_ir_a_login)
        assertTrue(estaEn<Rutas.Login>())
    }

    @Test
    fun iniciar_sesion_lleva_a_inicio_y_saca_el_login_de_la_pila() {
        pulsar(R.string.provisional_iniciar_sesion)

        assertTrue(estaEn<Rutas.Inicio>())
        assertFalse(estaEnLaPila<Rutas.Login>())
        composeRule.onNodeWithText(texto(R.string.nav_estadisticas)).assertIsDisplayed()
    }

    @Test
    fun registrarse_lleva_a_inicio_y_saca_el_registro_de_la_pila() {
        registrarse()

        assertTrue(estaEn<Rutas.Inicio>())
        assertFalse(estaEnLaPila<Rutas.Registro>())
        assertFalse(estaEnLaPila<Rutas.Login>())
    }

    @Test
    fun el_detalle_recibe_el_identificador_de_la_zona() {
        pulsar(R.string.provisional_iniciar_sesion)
        pulsar(R.string.provisional_ver_pistas)

        assertTrue(estaEn<Rutas.Detalle>())
        val detalle: Rutas.Detalle = navController.currentBackStackEntry!!.toRoute()
        assertEquals("pistas", detalle.zonaId)
        composeRule.onNodeWithText(contexto.getString(R.string.titulo_detalle, "pistas")).assertIsDisplayed()
    }

    @Test
    fun el_club_oculta_la_barra_y_vuelve_a_inicio() {
        pulsar(R.string.provisional_iniciar_sesion)
        pulsar(R.string.provisional_entrar_al_club)

        assertTrue(estaEn<Rutas.Club>())
        composeRule.onNodeWithText(texto(R.string.nav_estadisticas)).assertDoesNotExist()

        pulsar(R.string.provisional_volver_a_inicio)
        assertTrue(estaEn<Rutas.Inicio>())
    }

    @Test
    fun la_barra_navega_a_estadisticas_y_a_perfil() {
        pulsar(R.string.provisional_iniciar_sesion)

        pulsar(R.string.nav_estadisticas)
        assertTrue(estaEn<Rutas.Estadisticas>())

        pulsar(R.string.nav_perfil)
        assertTrue(estaEn<Rutas.Perfil>())
        // Inicio se queda en la base de la pila: Atrás desde una pestaña vuelve a Inicio.
        assertTrue(estaEnLaPila<Rutas.Inicio>())
        assertFalse(estaEnLaPila<Rutas.Estadisticas>())
    }

    @Test
    fun cerrar_sesion_vuelve_al_login_y_vacia_la_pila_del_juego() {
        pulsar(R.string.provisional_iniciar_sesion)
        pulsar(R.string.nav_perfil)
        pulsar(R.string.provisional_cerrar_sesion)

        assertTrue(estaEn<Rutas.Login>())
        assertFalse(estaEnLaPila<Rutas.Inicio>())
        assertFalse(estaEnLaPila<Rutas.Perfil>())
    }
}
